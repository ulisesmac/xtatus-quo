package com.xquo.effect

import android.content.res.Configuration
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Paint
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.graphics.Matrix
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Trace
import android.view.View
import androidx.annotation.RequiresApi
import com.facebook.react.uimanager.BackgroundStyleApplicator
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.views.view.ReactViewGroup
import kotlin.math.ceil
import kotlin.math.floor

internal class EffectView(context: ThemedReactContext) : ReactViewGroup(context) {
  // A backdrop-only view cannot overflow. Removed children can still draw
  // during transitions, so childCount alone is insufficient.
  var hasHostedChildren = false
    private set

  override fun onViewAdded(child: View) {
    hasHostedChildren = true
    super.onViewAdded(child)
  }

  var hasBoxShadow = false
  var strength = 100
    set(value) { field = value.coerceIn(0, 100); changed() }
  var blurAmount = -1f
    set(value) { field = value; changed() }
  var blurEdgeMode = "clamp"
    set(value) { field = value; changed() }
  var sheetScope = false
    set(value) {
      if (value == field) return
      field = value
      if (Build.VERSION.SDK_INT >= 31 && isAttachedToWindow) {
        coordinator?.detach(this)
        gpu?.clear()
        attachBackdrop()
      }
    }
  var material = "regular"
    set(value) { field = value; changed() }
  var theme = "system"
    set(value) { field = value; changed() }
  var effectEnabled = true
    set(value) { field = value; changed() }
  var tint = Color.TRANSPARENT
    set(value) { field = value; changed() }
  var fallback: Int? = null
    set(value) { field = value; changed() }

  private var coordinator: BlurCoordinator? = null
  private val gpu = if (Build.VERSION.SDK_INT >= 31) GpuBackdrop() else null
  var configurationVersion = 0L
    private set
  var backdropVersion = 0L
    private set
  private var backdropNeeded = true
  private val backdropDrawable = BackdropDrawable()

  fun setBackdropNeeded(needed: Boolean) {
    if (backdropNeeded == needed) return
    backdropNeeded = needed
    // Update the native display list too, so covered views do not keep drawing
    // a RenderEffect whose source may animate independently on RenderThread.
    backdropDrawable.invalidateSelf()
    invalidate()
  }

  private val radiusPx: Float get() {
    val dp = when (material) {
      "clear" -> 10f
      "ultra-thin" -> 12f
      "thin" -> 18f
      "thick" -> 36f
      "chrome" -> 44f
      else -> 28f
    }
    return dp * resources.displayMetrics.density * strength / 100f
  }
  private val sigmaPx: Float get() = if (blurAmount >= 0f)
    BlurMath.sigmaPixels(blurAmount, resources.displayMetrics.density) else -1f
  private val zeroBlur: Boolean get() = if (blurAmount >= 0f) blurAmount == 0f else strength == 0
  // Bounded surfaces reflect pixels at their boundary. Floating surfaces sample
  // the surrounding scene. Neither repeats a single entering row indefinitely.
  // drawBackdrop still clips the filtered output to the view's rounded bounds.
  val capturePadding: Float get() = when {
    blurAmount < 0f -> ceil(radiusPx * 2f)
    blurEdgeMode == "extend" -> ceil(sigmaPx * 3f + 8f)
    else -> 0f
  }

  val needsCapture: Boolean get() = effectEnabled && !zeroBlur && Color.alpha(tint) < 255

  init {
    // The visible effect is a real native background, including for hit testing
    // and React Native's background styling/recycling lifecycle.
    background = backdropDrawable
    setWillNotDraw(false)
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    if (Build.VERSION.SDK_INT >= 31) attachBackdrop()
  }

  @RequiresApi(31)
  private fun attachBackdrop() {
    // An opaque sheet's header and footer only sample the sheet itself.
    // Use their common native container so both see the scrolling content.
    var scene: View? = if (sheetScope) parent as? View else null
    while (scene != null && scene.javaClass.name != "com.lodev09.truesheet.TrueSheetContainerView") {
      scene = scene.parent as? View
    }
    coordinator = BlurCoordinator.attach(scene ?: rootView.findViewById<View>(android.R.id.content) ?: rootView, this)
  }

  override fun onDetachedFromWindow() {
    coordinator?.detach(this)
    coordinator = null
    if (Build.VERSION.SDK_INT >= 31) gpu?.clear()
    super.onDetachedFromWindow()
  }

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    if (Build.VERSION.SDK_INT >= 31) gpu?.invalidateSample()
    changed()
  }

  override fun onConfigurationChanged(newConfig: Configuration) {
    super.onConfigurationChanged(newConfig)
    changed()
  }

  private fun drawBackdrop(canvas: Canvas) {
    val saved = canvas.save()
    BackgroundStyleApplicator.clipToPaddingBox(this, canvas)
    val dark = theme == "dark" || (theme == "system" &&
      resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
    if (effectEnabled && zeroBlur) {
      // Zero bypasses the effect on every Android version; explicit tint still applies.
      canvas.drawColor(tint)
    } else if (!effectEnabled || gpu == null || !canvas.isHardwareAccelerated()) {
      canvas.drawColor(fallback ?: if (dark) 0xFF232838.toInt() else 0xFFF1F2F5.toInt())
    } else {
      val materialTint = when (material) {
        "clear" -> 16
        "ultra-thin" -> 24
        "thin" -> 36
        "thick" -> 92
        "chrome" -> 120
        else -> 56
      }
      val color = when {
        blurAmount >= 0f -> tint
        tint != Color.TRANSPARENT -> tint
        zeroBlur -> Color.TRANSPARENT
        dark -> Color.argb(materialTint, 18, 22, 32)
        else -> Color.argb(materialTint, 245, 246, 250)
      }
      if (Build.VERSION.SDK_INT >= 31 && backdropNeeded && Color.alpha(color) < 255) {
        gpu.draw(canvas, width, height, color)
      } else {
        canvas.drawColor(color)
      }
    }
    canvas.restoreToCount(saved)
  }

  @RequiresApi(31)
  fun beginBackdropFrame() { gpu?.beginFrame() }

  @RequiresApi(31)
  fun recordBackdrop(root: View, capture: SceneCapture, plan: SceneFrame.Plan) {
    if (needsCapture) gpu?.recordSource(root, capture, plan)
  }

  @RequiresApi(31)
  fun prepareBackdrop(root: View) {
    if (needsCapture && gpu?.prepare(root, this, radiusPx, sigmaPx) == true) backdropVersion++
  }

  @get:RequiresApi(31)
  val hasBackdropSource: Boolean get() = gpu?.hasContent == true

  @RequiresApi(31)
  fun retainBackdrop(root: View): Boolean =
    hasBackdropSource && SceneGeometry.isDisappearing(this, root)

  @RequiresApi(31)
  fun positionBackdrop(root: View) {
    if (backdropNeeded) gpu?.position(root, this)
  }

  private fun changed() {
    configurationVersion++
    backdropDrawable.invalidateSelf()
    invalidate()
  }

  private inner class BackdropDrawable : Drawable() {
    private val paint = Paint()

    override fun draw(canvas: Canvas) {
      if (paint.alpha == 255 && paint.colorFilter == null) {
        drawBackdrop(canvas)
      } else {
        val save = canvas.saveLayer(null, paint)
        try { drawBackdrop(canvas) } finally { canvas.restoreToCount(save) }
      }
    }

    override fun setAlpha(alpha: Int) {
      if (paint.alpha == alpha) return
      paint.alpha = alpha
      changed()
    }

    override fun getAlpha(): Int = paint.alpha

    override fun setColorFilter(colorFilter: ColorFilter?) {
      if (paint.colorFilter == colorFilter) return
      paint.colorFilter = colorFilter
      changed()
    }

    override fun getColorFilter(): ColorFilter? = paint.colorFilter

    @Deprecated("Drawable opacity is unused")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
  }

  @RequiresApi(31)
  private class GpuBackdrop {
    // Retain drawing commands for the scene, not a full-resolution bitmap.
    // Only the visible sampling rectangle is rasterized for the blur.
    private val source = RenderNode("BlurView.scene")
    private val pendingEffects = ArrayList<SceneCapture.LowerEffect>()
    // Rasterize glyphs/paths at native resolution before reducing them. Replaying
    // vector commands directly at quarter size changes their coverage on scroll.
    private val rasterized = RenderNode("BlurView.rasterized")
    private val reductions = ArrayList<RenderNode>()
    private var scrollSampling: ScrollSampling? = null
    private val scrollTransform = Matrix()
    private val scrollOffset = FloatArray(2)
    private var hasScrollSource = false
    private var reduction = BlurMath.BASE_REDUCTION.toFloat()
    private val blurred = RenderNode("BlurView.backdrop")
    // Cache the filtered pixels as well as the sampling commands. A moving
    // parent's clip must not rerun the filter on an otherwise unchanged scene.
    private val filtered = RenderNode("BlurView.filtered").apply {
      setUseCompositingLayer(true, null)
    }
    private val placement = RenderNode("BlurView.placement").apply { setClipToBounds(false) }
    private val tintPaint = Paint()
    private var filterTint: Int? = null
    private val viewToRoot = Matrix()
    private val rootToView = Matrix()
    private val previousTransform = Matrix()
    private val bounds = RectF()
    private val previousBounds = RectF()
    private val sampledBounds = RectF()
    private val restingBounds = RectF()
    private val restingTransform = Matrix()
    private var radius = 0f
    private var sigma = -1f
    private var padding = 0f
    private var filterX = -1f
    private var filterY = -1f
    private var filterMode: Shader.TileMode? = null
    private var sourceChanged = true
    private var recordedThisFrame = false
    private var sampleScaleX = 1f
    private var sampleScaleY = 1f
    private var sampleOriginX = 0f
    private var sampleOriginY = 0f

    val hasContent: Boolean get() = source.hasDisplayList()

    fun beginFrame() { recordedThisFrame = false }

    fun invalidateSample() {
      sampledBounds.setEmpty()
      sourceChanged = true
    }

    fun recordSource(root: View, capture: SceneCapture, plan: SceneFrame.Plan) {
      val view = plan.effect
      if (root.width <= 0 || root.height <= 0 || view.width <= 0 || view.height <= 0) return
      if (source.width != root.width || source.height != root.height) sampledBounds.setEmpty()
      source.setPosition(0, 0, root.width, root.height)
      val canvas = source.beginRecording(root.width, root.height)
      try {
        pendingEffects.clear()
        capture.recordBehind(root, plan, canvas, pendingEffects)
      } finally {
        source.endRecording()
      }
      // Capture may advance native scrolling. Read its offset afterwards so the
      // sample grid belongs to the same scene that was just recorded.
      val scrollSource = plan.scrollSource
      hasScrollSource = false
      if (Build.VERSION.SDK_INT >= 33 && scrollSource != null &&
        SceneGeometry.toRoot(scrollSource, root, scrollTransform)) {
        hasScrollSource = true
        scrollOffset[0] = scrollSource.scrollX.toFloat()
        scrollOffset[1] = scrollSource.scrollY.toFloat()
        scrollTransform.mapVectors(scrollOffset)
      }
      sourceChanged = true
      recordedThisFrame = true
    }

    fun prepare(root: View, view: EffectView, nextRadius: Float, nextSigma: Float): Boolean {
      val nextPadding = view.capturePadding
      val nextReduction = BlurMath.reduction(nextSigma, shaderAvailable = Build.VERSION.SDK_INT >= 33)
      if (radius != nextRadius || sigma != nextSigma || padding != nextPadding || reduction != nextReduction) {
        radius = nextRadius
        sigma = nextSigma
        padding = nextPadding
        reduction = nextReduction
        invalidateSample()
      }
      val changed = sourceChanged
      return position(root, view) || changed
    }

    fun position(root: View, view: EffectView): Boolean {
      if (!hasContent || !SceneGeometry.toRoot(view, root, viewToRoot) ||
        !viewToRoot.invert(rootToView)) return false

      bounds.set(0f, 0f, view.width.toFloat(), view.height.toFloat())
      viewToRoot.mapRect(bounds)
      bounds.inset(-padding, -padding)
      if (padding > 0f) {
        // Keep the extended capture on an integer reduction grid. Output
        // placement retains the exact transform.
        alignCapture(bounds)
      }
      // Clamp at the real scene edge. Transparent space outside the window must
      // never become input pixels, or sharp content leaks through the blurred alpha.
      if (!bounds.intersect(0f, 0f, source.width.toFloat(), source.height.toFloat())) {
        val hadPlacement = placement.hasDisplayList()
        placement.discardDisplayList()
        return hadPlacement
      }
      if (!sourceChanged && bounds == previousBounds && rootToView == previousTransform &&
        blurred.hasDisplayList() && filtered.hasDisplayList() && placement.hasDisplayList()) return false

      // Bounded inputs must follow the current rectangle even during native
      // movement. A larger cached region would reintroduce off-view pixels.
      val followBounds = (recordedThisFrame || padding == 0f) && sampledBounds != bounds
      if (sourceChanged || !blurred.hasDisplayList() || !filtered.hasDisplayList() ||
        followBounds || !sampledBounds.contains(bounds) || !placement.hasDisplayList()) {
        if (followBounds || !sampledBounds.contains(bounds)) {
          sampledBounds.set(bounds)
          // Extended inputs can reserve the resting region during a native slide
          // and update only placement while the window-coordinate source is stable.
          if (padding > 0f && !recordedThisFrame && SceneGeometry.hasAnimation(view, root) &&
            SceneGeometry.toRoot(view, root, restingTransform, includeAnimation = false)) {
            restingBounds.set(0f, 0f, view.width.toFloat(), view.height.toFloat())
            restingTransform.mapRect(restingBounds)
            restingBounds.inset(-padding, -padding)
            sampledBounds.union(restingBounds)
            alignCapture(sampledBounds)
            sampledBounds.intersect(0f, 0f, source.width.toFloat(), source.height.toFloat())
          }
        }
        pendingEffects.removeAll { it.includeIfNeeded(sampledBounds) }
        // For wide kernels, fold the first 2x reduction into the source draw.
        // Keep the same final sample grid and Gaussian radius in screen pixels.
        val sourceStep = if (reduction >= 16f) 2f else 1f
        val rasterReduction = reduction / sourceStep
        val rasterWidth = ceil(sampledBounds.width() / sourceStep).toInt().coerceAtLeast(1)
        val rasterHeight = ceil(sampledBounds.height() / sourceStep).toInt().coerceAtLeast(1)
        val rasterScaleX = rasterWidth / sampledBounds.width()
        val rasterScaleY = rasterHeight / sampledBounds.height()
        // Fixed backdrops can also avoid Skia's extra resampling at large radii.
        // Only a scroller moves the sampling grid.
        val trackScroll = hasScrollSource && sigma >= 0f
        val aligned = trackScroll || reduction > BlurMath.BASE_REDUCTION
        val guard = if (aligned) BlurMath.sampleGuard(sigma / sourceStep, rasterReduction) else 0
        val phaseX = if (trackScroll) BlurMath.scrollPhase((scrollOffset[0] + sampledBounds.left) * rasterScaleX, rasterReduction) else 0f
        val phaseY = if (trackScroll) BlurMath.scrollPhase((scrollOffset[1] + sampledBounds.top) * rasterScaleY, rasterReduction) else 0f
        // Snap the bilinear ScrollSampling offset to integer texels so stride-2 taps
        // always average full 2x2 quads instead of landing on pixel centers at frac=0.5.
        val sampleOffsetX = if (aligned) floor(guard + phaseX) else 0f
        val sampleOffsetY = if (aligned) floor(guard + phaseY) else 0f
        val inputWidth = if (aligned) BlurMath.alignedExtent(rasterWidth, guard, rasterReduction) else rasterWidth
        val inputHeight = if (aligned) BlurMath.alignedExtent(rasterHeight, guard, rasterReduction) else rasterHeight
        val width = ceil(inputWidth / rasterReduction).toInt().coerceAtLeast(1)
        val height = ceil(inputHeight / rasterReduction).toInt().coerceAtLeast(1)
        val scaleX = width.toFloat() / inputWidth * rasterScaleX
        val scaleY = height.toFloat() / inputHeight * rasterScaleY
        sampleScaleX = scaleX
        sampleScaleY = scaleY
        sampleOriginX = sampledBounds.left - sampleOffsetX / rasterScaleX
        sampleOriginY = sampledBounds.top - sampleOffsetY / rasterScaleY
        val filterSigma = BlurMath.filterSigma(sigma, reduction)
        val blurX = if (sigma >= 0f) BlurMath.renderEffectRadius(filterSigma * scaleX)
          else (radius * scaleX).coerceAtLeast(0.01f)
        val blurY = if (sigma >= 0f) BlurMath.renderEffectRadius(filterSigma * scaleY)
          else (radius * scaleY).coerceAtLeast(0.01f)
        // The shader already mirrors or clamps the full kernel's guard pixels.
        // DECAL avoids a second edge pass for that padded input.
        val tileMode = when {
          aligned -> Shader.TileMode.DECAL
          padding == 0f -> Shader.TileMode.MIRROR
          else -> Shader.TileMode.CLAMP
        }
        if (blurX != filterX || blurY != filterY || tileMode != filterMode) {
          blurred.setRenderEffect(RenderEffect.createBlurEffect(blurX, blurY, tileMode))
          filterX = blurX
          filterY = blurY
          filterMode = tileMode
        }
        Trace.beginSection("BlurView.filter")
        try {
          // The scroll shader already rasterizes its input at native resolution.
          // Only the direct reduction path needs a dedicated full-size layer.
          rasterized.setUseCompositingLayer(!aligned, null)
          rasterized.setPosition(0, 0, rasterWidth, rasterHeight)
          val raster = rasterized.beginRecording(rasterWidth, rasterHeight)
          try {
            raster.scale(rasterScaleX, rasterScaleY)
            raster.translate(-sampledBounds.left, -sampledBounds.top)
            raster.drawRenderNode(source)
          } finally {
            rasterized.endRecording()
          }
          var input = rasterized
          var currentWidth = inputWidth
          var currentHeight = inputHeight
          var scale = 2f
          if (aligned && Build.VERSION.SDK_INT >= 33) {
            val sampling = scrollSampling ?: ScrollSampling().also { scrollSampling = it }
            // Aligned inputs are multiples of the final reduction (at least 4x).
            // Use 8x directly when reduction >= 8 to eliminate an intermediate reduction FBO pass.
            val factor = if (rasterReduction >= 8f) 8 else BlurMath.BASE_REDUCTION
            currentWidth = inputWidth / factor
            currentHeight = inputHeight / factor
            sampling.record(
              rasterized, currentWidth, currentHeight, factor, sampleOffsetX, sampleOffsetY, padding == 0f,
            )
            input = sampling.node
            scale = factor * 2f
          }
          var level = 0
          while (scale < rasterReduction) {
            if (level == reductions.size) {
              reductions.add(RenderNode("BlurView.reduction/$level").apply {
                setUseCompositingLayer(true, null)
              })
            }
            val target = reductions[level++]
            val nextWidth = ceil(inputWidth / scale).toInt().coerceAtLeast(1)
            val nextHeight = ceil(inputHeight / scale).toInt().coerceAtLeast(1)
            recordReduced(target, input, currentWidth, currentHeight, nextWidth, nextHeight)
            input = target
            currentWidth = nextWidth
            currentHeight = nextHeight
            scale *= 2f
          }
          for (index in level until reductions.size) reductions[index].discardDisplayList()
          recordReduced(blurred, input, currentWidth, currentHeight, width, height)
          filtered.setPosition(0, 0, width, height)
          val result = filtered.beginRecording(width, height)
          try {
            result.drawRenderNode(blurred)
          } finally {
            filtered.endRecording()
          }
        } finally { Trace.endSection() }
      }
      // Placement is cheap to record and uses public APIs. Keep the filtered
      // display list unchanged when only the native animation matrix moves.
      placement.setPosition(0, 0, view.width, view.height)
      val output = placement.beginRecording(view.width, view.height)
      try {
        output.concat(rootToView)
        output.translate(sampleOriginX, sampleOriginY)
        output.scale(1f / sampleScaleX, 1f / sampleScaleY)
        output.drawRenderNode(filtered)
      } finally {
        placement.endRecording()
      }
      previousBounds.set(bounds)
      previousTransform.set(rootToView)
      sourceChanged = false
      return true
    }

    fun draw(canvas: Canvas, width: Int, height: Int, tint: Int) {
      // The layer paint is applied when compositing, after sampling the cached pixels.
      if (filterTint != tint) {
        tintPaint.colorFilter = BlendModeColorFilter(tint, BlendMode.SRC_OVER)
        filtered.setUseCompositingLayer(true, tintPaint)
        filterTint = tint
      }
      // Keep the node reference in the View's display list even while its content
      // is empty. A hidden rerender can precede recapture after reattachment;
      // skipping the reference would require another press/invalidation to show it.
      placement.setPosition(0, 0, width, height)
      canvas.drawRenderNode(placement)
    }

    private fun alignCapture(rect: RectF) {
      rect.set(
        floor(rect.left / reduction) * reduction,
        floor(rect.top / reduction) * reduction,
        ceil(rect.right / reduction) * reduction,
        ceil(rect.bottom / reduction) * reduction,
      )
    }

    private fun recordReduced(
      target: RenderNode,
      input: RenderNode,
      sourceWidth: Int,
      sourceHeight: Int,
      width: Int,
      height: Int,
    ) {
      target.setPosition(0, 0, width, height)
      val canvas = target.beginRecording(width, height)
      try {
        if (width != sourceWidth || height != sourceHeight) {
          canvas.scale(width.toFloat() / sourceWidth, height.toFloat() / sourceHeight)
        }
        canvas.drawRenderNode(input)
      } finally {
        target.endRecording()
      }
    }

    fun clear() {
      pendingEffects.clear()
      source.discardDisplayList()
      rasterized.discardDisplayList()
      for (node in reductions) node.discardDisplayList()
      reductions.clear()
      if (Build.VERSION.SDK_INT >= 33) scrollSampling?.clear()
      scrollSampling = null
      hasScrollSource = false
      blurred.discardDisplayList()
      filtered.discardDisplayList()
      placement.discardDisplayList()
      invalidateSample()
    }
  }
}
