package com.xquo.effect

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.RenderNode
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import com.facebook.react.uimanager.BackgroundStyleApplicator
import com.facebook.react.views.view.ReactViewGroup

@RequiresApi(31)
internal class SceneCapture(
  private val frame: SceneFrame,
  private val rasterCache: SourceRasterCache,
  private val retainSources: Boolean,
) {
  private val sources = HashMap<View, RenderNode>()
  // A disappearing native screen still draws its retained backdrop. Do not
  // evict/change pixel layers referenced by that snapshot during its exit;
  // any live capture in the meantime uses the original fresh-node path.
  private val rasterSources = if (retainSources) emptyMap()
    else frame.rasterSources().also { rasterCache.retain(it.keys) }

  // A lower blur can reference an entire scrolling tree. Even when clipped
  // away, RenderThread walks every linked node. Keep its recording available
  // for retained transitions, linking it only once the sample reaches it.
  class LowerEffect(private val bounds: RectF, private val source: RenderNode) {
    val node = RenderNode("BlurView.lowerEffect").apply {
      setPosition(0, 0, source.width, source.height)
      setClipToBounds(false)
      beginRecording()
      endRecording()
    }

    fun includeIfNeeded(sample: RectF): Boolean {
      if (!RectF.intersects(sample, bounds)) return false
      val canvas = node.beginRecording()
      try {
        canvas.drawRenderNode(source)
      } finally {
        node.endRecording()
      }
      return true
    }
  }

  fun recordBehind(root: View, plan: SceneFrame.Plan, canvas: Canvas, pending: MutableList<LowerEffect>) {
    val path = ArrayList<View>()
    var view: View? = plan.effect
    while (view != null) {
      path.add(view)
      if (view === root) break
      view = view.parent as? View
    }
    if (path.lastOrNull() !== root) return
    path.reverse()
    val effectAncestors = if (retainSources || plan.dependencies.isEmpty()) emptySet() else HashSet<ViewGroup>().apply {
      for (lower in plan.dependencies) {
        var parent = lower.parent as? ViewGroup
        while (parent != null && parent !== root) {
          if (!add(parent)) break
          parent = parent.parent as? ViewGroup
        }
      }
    }
    val save = canvas.save()
    try {
      root.clipBounds?.let(canvas::clipRect)
      drawPath(path, 0, canvas, plan.layers, effectAncestors, pending)
    } finally {
      canvas.restoreToCount(save)
    }
  }

  private fun drawPath(path: List<View>, index: Int, canvas: Canvas, paint: Set<View>,
                       effectAncestors: Set<ViewGroup>, pending: MutableList<LowerEffect>) {
    val view = path[index]
    if (index == path.lastIndex || !isDrawable(view)) return
    val parent = view as? ViewGroup ?: return

    // Partial ancestors contribute their background, not custom onDraw/foreground content.
    if (view in paint) view.background?.let {
      // Pre-draw capture can run before View.draw has assigned the first background bounds.
      it.setBounds(0, 0, view.width, view.height)
      it.draw(canvas)
    }
    clipChildrenScene(parent, canvas)

    val root = path.first()
    val next = path[index + 1]
    for (child in frame.orderedChildren(parent)) {
      if (child === next) {
        drawChild(parent, child, canvas) { drawPath(path, index + 1, canvas, paint, effectAncestors, pending) }
        break
      }
      if (child in paint) drawSourceOrWrapper(parent, child, root, effectAncestors, canvas, pending)
    }
  }

  private fun drawSourceOrWrapper(
    parent: ViewGroup,
    child: View,
    root: View,
    effectAncestors: Set<ViewGroup>,
    canvas: Canvas,
    pending: MutableList<LowerEffect>,
  ) {
    drawChild(parent, child, canvas) {
      if (child is ViewGroup && child in effectAncestors && canDecomposeWrapper(child)) {
        child.background?.let {
          it.setBounds(0, 0, child.width, child.height)
          it.draw(canvas)
        }
        clipChildrenScene(child, canvas)
        for (grandchild in frame.orderedChildren(child)) {
          drawSourceOrWrapper(child, grandchild, root, effectAncestors, canvas, pending)
        }
      } else {
        val source = sourceFor(child)
        val bounds = if (child is EffectView) clippedBounds(child, root) else null
        if (bounds == null) {
          canvas.drawRenderNode(source)
        } else {
          val layer = LowerEffect(bounds, source)
          pending.add(layer)
          canvas.drawRenderNode(layer.node)
        }
      }
    }
  }

  private fun canDecomposeWrapper(group: ViewGroup): Boolean {
    if (!isSafeWrapperClass(group.javaClass)) return false
    if (group.alpha < 1f || group.clipToOutline || group.foreground != null ||
      group.layerType != View.LAYER_TYPE_NONE || group.scrollX != 0 || group.scrollY != 0 ||
      group.z != 0f || group.elevation != 0f || group.rotationX != 0f || group.rotationY != 0f ||
      group.layoutTransition != null || group.animation?.hasEnded() == false ||
      group.getTag(com.facebook.react.R.id.filter) != null ||
      group.getTag(com.facebook.react.R.id.mix_blend_mode) != null) return false
    for (index in 0 until group.childCount) {
      val child = group.getChildAt(index) ?: continue
      if (child.getTag(com.facebook.react.R.id.mix_blend_mode) != null) return false
      if (!isDrawable(child)) continue
      if (child.clipToOutline || child.layerType != View.LAYER_TYPE_NONE ||
        child.z != 0f || child.elevation != 0f || child.rotationX != 0f || child.rotationY != 0f ||
        child.animation?.hasEnded() == false ||
        child.getTag(com.facebook.react.R.id.filter) != null) return false
    }
    return true
  }

  private fun isSafeWrapperClass(type: Class<*>): Boolean =
    type == ReactViewGroup::class.java ||
      type == FrameLayout::class.java ||
      type.name.let { name ->
        name == "com.lodev09.truesheet.TrueSheetHeaderView" ||
          name == "com.swmansion.rnscreens.ScreenContainer" ||
          name == "com.swmansion.rnscreens.Screen" ||
          name == "com.swmansion.rnscreens.ScreenContentWrapper"
      }

  private fun clippedBounds(view: EffectView, root: View): RectF? {
    if ((view.hasHostedChildren && view.overflow != "hidden") || view.z != 0f || view.foreground != null ||
      view.hasBoxShadow || (BackgroundStyleApplicator.getOutlineWidth(view) ?: 0f) > 0f ||
      view.getTag(com.facebook.react.R.id.filter) != null || SceneGeometry.hasAnimation(view, root)) return null
    val transform = Matrix()
    if (!SceneGeometry.toRoot(view, root, transform, includeAnimation = false) ||
      !transform.rectStaysRect()) return null
    val bounds = RectF(0f, 0f, view.width.toFloat(), view.height.toFloat())
    transform.mapRect(bounds)
    bounds.inset(-1f, -1f)
    return bounds
  }

  private fun drawChild(
    parent: ViewGroup,
    child: View,
    canvas: Canvas,
    draw: () -> Unit,
  ) {
    if (!isDrawable(child)) return
    val save = canvas.save()
    try {
      canvas.translate(
        (child.left - parent.scrollX).toFloat(),
        (child.top - parent.scrollY).toFloat(),
      )
      // matrix already includes translationX/Y, pivot, scale and rotation.
      canvas.concat(child.matrix)
      if (parent.clipChildren) {
        canvas.clipRect(0, 0, child.width, child.height)
        if (canvas.quickReject(0f, 0f, child.width.toFloat(), child.height.toFloat())) return
      }
      child.clipBounds?.let(canvas::clipRect)
      if (child.alpha < 1f) {
        // Keep overlapping children in one opacity group; the capture clip bounds the layer.
        canvas.saveLayerAlpha(null, (child.alpha * 255f).toInt().coerceIn(0, 255))
      }
      draw()
    } finally {
      canvas.restoreToCount(save)
    }
  }

  private fun sourceFor(view: View): RenderNode = sources.getOrPut(view) {
    val signature = rasterSources[view]
    if (signature != null) rasterCache.get(view, signature) { recordSource(view) }
    else recordSource(view)
  }

  private fun recordSource(view: View): RenderNode {
    // EdgeEffect mutates the node behind its RecordingCanvas. Give each source its
    // own viewport, and a fresh node each capture pass so stretch cannot persist.
    return RenderNode("BlurView.source").apply {
      setPosition(0, 0, view.width, view.height)
      setClipToBounds(false)
      val recording = beginRecording(view.width, view.height)
      try {
        recording.translate(-view.scrollX.toFloat(), -view.scrollY.toFloat())
        view.draw(recording)
      } finally {
        endRecording()
      }
    }
  }

  private fun clipChildrenScene(parent: ViewGroup, canvas: Canvas) {
    if (parent is ReactViewGroup && parent.overflow?.let { it != "visible" } == true) {
      BackgroundStyleApplicator.clipToPaddingBox(parent, canvas)
    }
    if (parent.clipToPadding &&
      (parent.paddingLeft != 0 || parent.paddingTop != 0 ||
        parent.paddingRight != 0 || parent.paddingBottom != 0)
    ) {
      canvas.clipRect(
        parent.paddingLeft,
        parent.paddingTop,
        parent.width - parent.paddingRight,
        parent.height - parent.paddingBottom,
      )
    }
  }

  private fun isDrawable(view: View): Boolean =
    view.visibility == View.VISIBLE && view.alpha > 0f &&
      view.width > 0 && view.height > 0 && view.scaleX != 0f && view.scaleY != 0f
}
