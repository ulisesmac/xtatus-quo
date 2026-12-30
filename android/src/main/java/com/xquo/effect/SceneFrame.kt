package com.xquo.effect

import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Region
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.ShapeDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import androidx.annotation.RequiresApi
import com.facebook.react.uimanager.BackgroundStyleApplicator
import com.facebook.react.uimanager.style.BorderRadiusProp
import com.facebook.react.uimanager.style.LogicalEdge
import com.facebook.react.views.view.ReactViewGroup
import java.util.WeakHashMap

/** A frame-local description of visible effects and the content each one samples. */
@RequiresApi(31)
internal class SceneFrame(
  private val root: View,
) {
  class ScrollOffset(val x: Int, val y: Int, val moved: Boolean)

  class Plan(
    val effect: EffectView,
    val layers: Set<View>,
    private val content: Long?,
    val dependencies: Set<EffectView>,
    val scrollSource: View?,
  ) {
    fun signature(): Long? {
      var result = content ?: return null
      for (effect in dependencies) result = result * 31 + effect.backdropVersion
      return result
    }
  }

  private data class Layer(val view: View, val backgroundOnly: Boolean)
  private class CoverageBudget(var remaining: Int = 64)
  private class Content {
    var signature = 0L
    var recording = 0L
    val effects = LinkedHashSet<EffectView>()
    val scrollSources = LinkedHashSet<View>()
    var requiresFreshSource = false
    var scrollChanged = false
  }
  private lateinit var revisions: WeakHashMap<View, Long>
  private var epoch = 0L
  private lateinit var previousScrollOffsets: Map<View, ScrollOffset>
  lateinit var scrollOffsets: HashMap<View, ScrollOffset>
    private set
  private val children = HashMap<ViewGroup, List<View>>()
  private val contents = HashMap<View, Content>()
  private val backgrounds = HashMap<View, Long>()
  private val ancestorGeometries = HashMap<View, Long>()
  private val intersection = Region()
  private val clipBounds = Rect()
  private val opaqueRegions = HashMap<View, Region?>()
  private val opaquePaths = HashMap<View, Boolean>()
  private val visibleRects = HashMap<View, Rect>()
  private val visibleRegions = HashMap<View, Region>()
  private val sampleRects = HashMap<EffectView, Rect>()
  private val values = FloatArray(9)
  private val scratchMatrix = Matrix()
  private val window = Rect()

  fun clear() {
    children.clear()
    contents.clear()
    backgrounds.clear()
    ancestorGeometries.clear()
    opaqueRegions.clear()
    opaquePaths.clear()
    visibleRects.clear()
    visibleRegions.clear()
    sampleRects.clear()
  }

  fun reset(
    revisions: WeakHashMap<View, Long>,
    epoch: Long,
    previousScrollOffsets: Map<View, ScrollOffset>,
    scrollOffsets: HashMap<View, ScrollOffset>,
  ) {
    this.revisions = revisions
    this.epoch = epoch
    this.previousScrollOffsets = previousScrollOffsets
    this.scrollOffsets = scrollOffsets
    clear()
    window.setEmpty()
    root.getGlobalVisibleRect(window)
  }

  fun orderedChildren(parent: ViewGroup): List<View> = children.getOrPut(parent) {
    val count = parent.childCount
    if (count == 0) return@getOrPut emptyList()
    if (count == 1) {
      val single = parent.getChildAt(0)
      return@getOrPut if (single != null) listOf(single) else emptyList()
    }
    ArrayList<View>(count).apply {
      var needsSort = false
      var previousZ = Float.NEGATIVE_INFINITY
      for (index in 0 until count) {
        parent.getChildAt(parent.getChildDrawingOrder(index))?.let { child ->
          val z = child.z
          if (java.lang.Float.compare(z, previousZ) < 0) needsSort = true
          previousZ = z
          add(child)
        }
      }
      if (needsSort) sortBy { it.z }
    }
  }

  fun plans(attached: Collection<EffectView>): List<Plan> {
    val needed = Region()
    val remaining = HashSet<EffectView>()
    for (effect in attached) {
      if (effect.needsCapture && drawable(effect) && !visibleRect(effect).isEmpty) {
        needed.op(visibleRegion(effect), Region.Op.UNION)
        remaining.add(effect)
      }
    }
    val effects = ArrayList<EffectView>()
    fun visit(view: View) {
      if (needed.isEmpty || remaining.isEmpty() || !drawable(view)) return
      // A leaf cannot contain a blur. Its only visibility contribution is a
      // proven opaque background; ordinary text/images need no global-rect walk.
      if (view !is ViewGroup) {
        if (view.background != null) opaqueRegion(view)?.let { needed.op(it, Region.Op.DIFFERENCE) }
        return
      }
      val visible = visibleRect(view)
      val onScreen = !visible.isEmpty
      // Overflow can put a child outside its parent's bounds, so only prune clipped groups.
      if ((!onScreen || !intersects(needed, visible)) &&
        (view.clipChildren ||
          (view is ReactViewGroup && view.overflow?.let { it != "visible" } == true))) return
      val count = view.childCount
      if (count == 1) {
        view.getChildAt(0)?.let(::visit)
      } else if (count > 1) {
        val ordered = orderedChildren(view)
        for (i in ordered.lastIndex downTo 0) visit(ordered[i])
      }
      // Nested sheet effects have their own capture root and coordinator.
      if (view is EffectView && remaining.remove(view) && onScreen &&
        intersects(needed, visibleRegion(view))) {
        effects.add(view)
        // A visible upper blur can need a lower effect that is otherwise covered.
        needed.op(sampleBounds(view), Region.Op.UNION)
      }
      if (view.background != null) opaqueRegion(view)?.let { needed.op(it, Region.Op.DIFFERENCE) }
    }
    visit(root)
    // Build every content signature before recording: View.draw can clear dirty flags.
    return effects.asReversed().map(::plan)
  }

  private fun plan(effect: EffectView): Plan {
    val path = ArrayList<View>()
    var current: View? = effect
    while (current != null) {
      path.add(current)
      if (current === root) break
      current = current.parent as? View
    }
    path.reverse()
    // Retain a complete scene display list so a departing view can sample new
    // positions without revisiting children that native navigation has removed.
    // Fully opaque screens still eliminate everything behind them.
    val region = window
    val layers = ArrayList<Layer>()
    for (index in 0 until path.lastIndex) {
      val parent = path[index] as ViewGroup
      layers.add(Layer(parent, true))
      for (child in orderedChildren(parent)) {
        if (child === path[index + 1]) break
        if (drawable(child)) layers.add(Layer(child, false))
      }
    }
    // Anything behind a proven opaque cover cannot contribute to this backdrop.
    val coverageBudget = CoverageBudget()
    // Descending into the first source can only eliminate ordinary ancestor
    // backgrounds. Keep those cheap draws instead of scanning a whole list.
    val firstSource = layers.indexOfFirst { !it.backgroundOnly || it.view is EffectView }
    val start = (layers.lastIndex downTo 0).firstOrNull { index ->
      val layer = layers[index]
      if (layer.backgroundOnly || index == firstSource) coversBackground(layer.view, region)
      else covers(layer.view, region, coverageBudget)
    } ?: 0
    // The target changes sampling/output, not the scene drawn before it.
    var signature = 0L
    for (index in 0 until path.lastIndex) {
      val view = path[index]
      signature = signature * 31 + ancestorGeometries.getOrPut(view) {
        geometry(view, recordingGeometry(view))
      }
    }
    val paint = LinkedHashSet<View>()
    val dependencies = LinkedHashSet<EffectView>()
    val scrollSources = LinkedHashSet<View>()
    var scrollChanged = false
    for (layer in layers.subList(start, layers.size)) {
      paint.add(layer.view)
      signature = signature * 31 + System.identityHashCode(layer.view)
      if (layer.backgroundOnly) {
        signature = signature * 31 + background(layer.view)
        if (layer.view is EffectView) dependencies.add(layer.view)
      } else {
        val source = content(layer.view)
        signature = signature * 31 + source.signature
        dependencies.addAll(source.effects)
        scrollSources.addAll(source.scrollSources)
        scrollChanged = scrollChanged || source.scrollChanged
      }
    }
    return Plan(effect, paint, if (scrollChanged) null else signature, dependencies, scrollSources.singleOrNull())
  }

  private fun covers(view: View, area: Rect, budget: CoverageBudget): Boolean {
    // This is only an optimization proof. When a large subtree cannot prove
    // coverage cheaply, keep the earlier layers instead of scanning every row.
    if (!drawable(view)) return false
    if (coversBackground(view, area)) return true
    if (view !is ViewGroup || budget.remaining <= 0) return false
    // Android also applies this parent clip to descendants' global visible rects.
    // A group with no such clip can have children extending beyond its own rect.
    if ((view.parent as? ViewGroup)?.clipChildren == true && !visibleRect(view).contains(area)) {
      countClippedChildren(view, budget)
      return false
    }
    for (child in orderedChildren(view).asReversed()) {
      if (budget.remaining-- <= 0) break
      if (covers(child, area, budget)) return true
    }
    return false
  }

  // Keep the same search limit for the next layer: finding a different opaque
  // cover could change which scroll view anchors the blur. No opacity tests
  // or drawing-order sort are needed to count a subtree that cannot cover.
  private fun countClippedChildren(parent: ViewGroup, budget: CoverageBudget) {
    budget.remaining -= parent.childCount
    for (index in 0 until parent.childCount) {
      if (budget.remaining <= 0) break
      val group = parent.getChildAt(index) as? ViewGroup ?: continue
      if (drawable(group)) countClippedChildren(group, budget)
    }
  }

  private fun content(view: View): Content = contents.getOrPut(view) {
    // Plans share complete source layers. Descendants contribute to their
    // layer's fingerprint without needing individual cache entries.
    Content().also { source ->
      val local = recordingGeometry(view)
      source.recording = recording(view, local, source)
      source.signature = geometry(view, local) * 31 + source.recording
    }
  }

  private fun scrollNeedsCapture(view: View, source: Content): Boolean {
    source.scrollSources.add(view)
    val previous = previousScrollOffsets[view]
    val offset = scrollOffsets.getOrPut(view) {
      val x = view.scrollX
      val y = view.scrollY
      ScrollOffset(x, y, previous != null && (previous.x != x || previous.y != y))
    }
    // Record the settled position too. Only fingerprint if another stationary
    // frame is requested; a scroll can end without requesting any more draws.
    return offset.moved || previous?.moved == true
  }

  private fun recording(view: View, local: Long, source: Content): Long {
    val scrolling = view is ScrollView || view is HorizontalScrollView
    if (scrolling || view.hasTransientState() || view.animation?.hasEnded() == false) {
      source.requiresFreshSource = true
    }
    if (!drawable(view)) return local
    if (view.isDirty) revisions[view] = epoch
    if (scrolling && scrollNeedsCapture(view, source)) {
      // Preserve dependencies and dirty revisions while recording fresh content.
      source.scrollChanged = true
      inspectDescendants(view, source)
      return 0L
    }
    var hash = local * 31 + (revisions[view] ?: 0L)
    if (view is EffectView) {
      hash = hash * 31 + view.configurationVersion
      source.effects.add(view)
    }
    // Fingerprint the drawing order and each child's Z. Only actual painting
    // needs a Z-sorted list; either change already invalidates this signature.
    if (view is ViewGroup) for (index in 0 until view.childCount) {
      val child = view.getChildAt(view.getChildDrawingOrder(index)) ?: continue
      hash = hash * 31 + childSignature(child, source)
    }
    return hash
  }

  private fun inspectDescendants(parent: ViewGroup, source: Content) {
    for (index in 0 until parent.childCount) {
      val child = parent.getChildAt(index) ?: continue
      val dirty = child.isDirty
      if (!dirty && child !is ViewGroup) continue
      if (!drawable(child)) continue
      if (dirty) revisions[child] = epoch
      if (child is EffectView) source.effects.add(child)
      if (child is ScrollView || child is HorizontalScrollView) {
        scrollNeedsCapture(child, source)
      }
      if (child is ViewGroup) inspectDescendants(child, source)
    }
  }

  private fun childSignature(child: View, source: Content): Long {
    // A nested panel may already have fingerprinted this entire source layer.
    val cached = contents[child]
    if (cached != null) {
      source.effects.addAll(cached.effects)
      source.scrollSources.addAll(cached.scrollSources)
      if (cached.requiresFreshSource) source.requiresFreshSource = true
      if (cached.scrollChanged) source.scrollChanged = true
      return cached.signature
    }
    val local = recordingGeometry(child)
    return geometry(child, local) * 31 + recording(child, local, source)
  }

  fun rasterSources(): Map<View, Long> {
    val result = HashMap<View, Long>()
    for ((view, source) in contents) {
      // Bound the raster without cropping overflow; native transitions and
      // scroll viewports retain fresh source nodes.
      if (view !is ReactViewGroup || view.overflow != "hidden" || view is EffectView ||
        SceneGeometry.hasAnimation(view, root)) continue
      if (source.effects.isEmpty() && !source.requiresFreshSource) result[view] = source.recording
    }
    return result
  }

  private fun background(view: View): Long = backgrounds.getOrPut(view) {
    val drawable = view.background
    var hash = System.identityHashCode(drawable).toLong()
    if (drawable != null) {
      hash = hash * 31 + drawable.alpha
      hash = hash * 31 + drawable.level
      hash = hash * 31 + drawable.state.contentHashCode()
      if (drawable is ColorDrawable) hash = hash * 31 + drawable.color
      // Unknown/stateful native backgrounds remain conservative. Ancestor dirtiness
      // caused solely by children must not invalidate ordinary RN container backgrounds.
      if (view.isDirty && (drawable.isStateful ||
          (view !is ReactViewGroup && drawable !is ColorDrawable))) hash = hash * 31 + epoch
    }
    if (drawable != null && view is ReactViewGroup) {
      hash = hash * 31 + (BackgroundStyleApplicator.getBackgroundColor(view) ?: 0)
      for (corner in BORDER_RADII) {
        hash = hash * 31 + (BackgroundStyleApplicator.getBorderRadius(view, corner)?.hashCode() ?: 0)
      }
      for (edge in LOGICAL_EDGES) {
        hash = hash * 31 + (BackgroundStyleApplicator.getBorderWidth(view, edge)?.toBits() ?: 0)
        hash = hash * 31 + (BackgroundStyleApplicator.getBorderColor(view, edge) ?: 0)
      }
      hash = hash * 31 + (BackgroundStyleApplicator.getBorderStyle(view)?.hashCode() ?: 0)
    }
    if (view is EffectView) hash = hash * 31 + view.configurationVersion
    hash
  }

  private fun recordingGeometry(view: View): Long {
    var hash = System.identityHashCode(view).toLong()
    hash = hash * 31 + view.width; hash = hash * 31 + view.height
    hash = hash * 31 + view.scrollX; hash = hash * 31 + view.scrollY
    hash = hash * 31 + view.visibility
    hash = hash * 31 + view.layoutDirection
    hash = hash * 31 + if (view.getClipBounds(clipBounds)) clipBounds.hashCode() else 0
    hash = hash * 31 + view.paddingLeft; hash = hash * 31 + view.paddingTop
    hash = hash * 31 + view.paddingRight; hash = hash * 31 + view.paddingBottom
    if (view is ViewGroup) {
      hash = hash * 31 + if (view.clipChildren) 1 else 0
      hash = hash * 31 + if (view.clipToPadding) 1 else 0
    }
    if (view is ReactViewGroup) hash = hash * 31 + (view.overflow?.hashCode() ?: 0)
    return hash
  }

  private fun geometry(view: View, recording: Long): Long {
    var hash = recording
    hash = hash * 31 + view.left; hash = hash * 31 + view.top
    hash = hash * 31 + view.alpha.toBits(); hash = hash * 31 + view.z.toBits()
    val matrix = view.matrix
    if (!matrix.isIdentity) {
      matrix.getValues(values)
      for (value in values) hash = hash * 31 + value.toBits()
    }
    return hash
  }

  private fun sampleBounds(effect: EffectView): Rect = sampleRects.getOrPut(effect) {
    val padding = effect.capturePadding
    val rect = RectF(-padding, -padding, effect.width + padding, effect.height + padding)
    val matrix = Matrix()
    effect.transformMatrixToGlobal(matrix)
    matrix.mapRect(rect)
    Rect().also { rect.roundOut(it); if (!it.intersect(window)) it.setEmpty() }
  }

  private fun visibleRect(view: View): Rect = visibleRects.getOrPut(view) {
    Rect().also { if (!view.getGlobalVisibleRect(it)) it.setEmpty() }
  }

  private fun visibleRegion(view: View): Region = visibleRegions.getOrPut(view) {
    Region(visibleRect(view)).apply {
      var ancestor: View? = view
      while (ancestor != null) {
        if (ancestor.clipToOutline) OpaqueShape.clipPath(ancestor)?.let { path ->
          val matrix = Matrix()
          ancestor.transformMatrixToGlobal(matrix)
          path.transform(matrix)
          op(Region().apply { setPath(path, Region(window)) }, Region.Op.INTERSECT)
        }
        if (ancestor === root) break
        ancestor = ancestor.parent as? View
      }
    }
  }

  private fun coversBackground(view: View, area: Rect): Boolean {
    // Every opaque region below is bounded by this view's visible rectangle.
    // A child may still overflow, so this rejects only the background proof.
    if (view.background == null || !visibleRect(view).contains(area)) return false
    val coverage = opaqueRegion(view) ?: return false
    if (coverage.quickContains(area)) return true
    intersection.set(area)
    return !intersection.op(coverage, Region.Op.DIFFERENCE)
  }

  private fun opaqueRegion(view: View): Region? {
    val bg = view.background ?: return null
    if (opaqueRegions.containsKey(view)) return opaqueRegions[view]
    val color = if (view is ReactViewGroup) BackgroundStyleApplicator.getBackgroundColor(view)
      else (bg as? ColorDrawable)?.color
    val coverage = when {
      color != null && Color.alpha(color) == 255 &&
        bg.alpha == 255 && opaquePath(view) -> Region(visibleRect(view))

      bg is ShapeDrawable && view.alpha == 1f && view.matrix.rectStaysRect() &&
        view.animation?.hasEnded() != false &&
        (view === root || (view.parent as? View)?.let(::opaquePath) == true) -> {
        OpaqueShape.path(view, bg)?.let { path ->
          scratchMatrix.reset()
          view.transformMatrixToGlobal(scratchMatrix)
          path.transform(scratchMatrix)
          Region().apply { setPath(path, Region(visibleRect(view))) }
        }
      }

      else -> null
    }
    opaqueRegions[view] = coverage
    return coverage
  }

  private fun opaquePath(view: View): Boolean = opaquePaths.getOrPut(view) {
    if (view.alpha < 1f || view.clipToOutline || !view.matrix.rectStaysRect() ||
      view.animation?.hasEnded() == false) return@getOrPut false
    if (view is ReactViewGroup && view.background != null) {
      for (corner in BORDER_RADII) {
        if ((BackgroundStyleApplicator.getBorderRadius(view, corner)?.resolve(1f) ?: 0f) != 0f) {
          return@getOrPut false
        }
      }
    }
    view === root || (view.parent as? View)?.let(::opaquePath) != false
  }

  private fun intersects(region: Region, bounds: Rect): Boolean {
    if (region.quickReject(bounds)) return false
    if (region.quickContains(bounds)) return true
    intersection.set(region)
    return intersection.op(bounds, Region.Op.INTERSECT)
  }

  private fun intersects(region: Region, visible: Region): Boolean {
    if (region.quickReject(visible)) return false
    intersection.set(region)
    return intersection.op(visible, Region.Op.INTERSECT)
  }

  private fun drawable(view: View): Boolean =
    view.visibility == View.VISIBLE && view.alpha > 0f && view.width > 0 &&
      view.height > 0 && view.scaleX != 0f && view.scaleY != 0f

  companion object {
    private val BORDER_RADII = BorderRadiusProp.entries.toTypedArray()
    private val LOGICAL_EDGES = LogicalEdge.entries.toTypedArray()
  }
}
