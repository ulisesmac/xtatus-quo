package com.xquo.effect

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.RectShape
import android.graphics.drawable.shapes.RoundRectShape
import android.view.View

/** Geometry only: never rasterizes a drawable or changes its bounds. */
internal object OpaqueShape {
  fun path(view: View, drawable: ShapeDrawable): Path? {
    val paint = drawable.paint
    val bounds = drawable.bounds
    if (bounds.isEmpty || drawable.alpha != 255 || Color.alpha(paint.color) != 255 ||
      paint.style != Paint.Style.FILL || paint.shader != null || paint.colorFilter != null ||
      paint.xfermode != null) return null

    val shape = drawable.shape ?: return null
    val path = Path()
    when (shape.javaClass) {
      RectShape::class.java -> path.addRect(0f, 0f, shape.width, shape.height, Path.Direction.CW)
      RoundRectShape::class.java -> shape.draw(object : Canvas() {
        override fun drawPath(source: Path, paint: Paint) { path.set(source) }
      }, paint)
      else -> return null
    }
    path.offset(bounds.left.toFloat(), bounds.top.toFloat())

    if (view.clipToOutline) {
      val clip = clipPath(view) ?: return null
      if (!path.op(clip, Path.Op.INTERSECT)) return null
    }
    return path
  }

  fun clipPath(view: View): Path? {
    val outline = Outline()
    view.outlineProvider?.getOutline(view, outline) ?: return null
    val rect = Rect()
    if (!outline.getRect(rect)) return null
    return Path().apply {
      addRoundRect(RectF(rect), outline.radius, outline.radius, Path.Direction.CW)
    }
  }
}
