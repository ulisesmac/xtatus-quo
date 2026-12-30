package com.xquo.emoji

import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp

// One display list for a small group of rows. Keep each Unicode sequence intact so Android
// shapes flags, skin tones and joined emoji as one glyph where supported.
internal class EmojiRow(context: ThemedReactContext) : View(context) {
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val density = resources.displayMetrics.density
  private var baselineShift = 0f
  var emojis: List<String> = emptyList()
    set(value) { field = value; invalidate() }
  var columns = 1
    set(value) { field = value.coerceAtLeast(1); invalidate() }
  var cellGap = 0f
    set(value) { field = value; invalidate() }
  var cellSize = 0f
    set(value) {
      field = value
      paint.textSize = minOf(50f, value * 0.8f) * density
      baselineShift = -(paint.ascent() + paint.descent()) / 2f
      invalidate()
    }

  override fun onDraw(canvas: Canvas) {
    if (emojis.isEmpty()) return
    val rows = (emojis.size + columns - 1) / columns
    val rowHeight = height.toFloat() / rows
    val step = (cellSize + cellGap) * density
    val start = cellSize * density / 2f
    for (i in emojis.indices) {
      val x = start + (i % columns) * step
      val baseline = (i / columns + 0.5f) * rowHeight + baselineShift
      canvas.drawText(emojis[i], if (layoutDirection == LAYOUT_DIRECTION_RTL) width - x else x, baseline, paint)
    }
  }
}

@ReactModule(name = EmojiRowManager.REACT_CLASS)
internal class EmojiRowManager : SimpleViewManager<EmojiRow>() {
  override fun getName() = REACT_CLASS
  override fun createViewInstance(context: ThemedReactContext) = EmojiRow(context)

  @ReactProp(name = "columns")
  fun setColumns(view: EmojiRow, value: Int) { view.columns = value }

  @ReactProp(name = "emojis")
  fun setEmojis(view: EmojiRow, values: ReadableArray?) {
    view.emojis = if (values == null) emptyList() else List(values.size()) { values.getString(it).orEmpty() }
  }

  @ReactProp(name = "cellSize")
  fun setCellSize(view: EmojiRow, value: Float) { view.cellSize = value }

  @ReactProp(name = "cellGap")
  fun setCellGap(view: EmojiRow, value: Float) { view.cellGap = value }

  companion object { const val REACT_CLASS = "MTRXquoEmojiRow" }
}
