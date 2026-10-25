package com.xquo.effect

import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi

/** Extend the fixed input boundary before shifting its sampling grid. */
@RequiresApi(33)
internal class ScrollSampling {
  val node = RenderNode("BlurView.scrollSampling")
  private val shader = RuntimeShader("""
    uniform shader content;
    uniform float2 size;
    uniform float2 offset;
    uniform float mirrorEdges;
    half4 main(float2 position) {
      float2 p = position - offset;
      if (mirrorEdges > 0.5) {
        p = size - abs(mod(p, 2.0 * size) - size);
      }
      return content.eval(clamp(p, float2(0.5), size - 0.5));
    }
  """.trimIndent())

  fun record(input: RenderNode, width: Int, height: Int, offsetX: Float, offsetY: Float, mirror: Boolean) {
    shader.setFloatUniform("size", input.width.toFloat(), input.height.toFloat())
    shader.setFloatUniform("offset", offsetX, offsetY)
    shader.setFloatUniform("mirrorEdges", if (mirror) 1f else 0f)
    node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    node.setPosition(0, 0, width, height)
    val canvas = node.beginRecording(width, height)
    try {
      canvas.drawRenderNode(input)
    } finally {
      node.endRecording()
    }
  }

  fun clear() { node.discardDisplayList() }
}
