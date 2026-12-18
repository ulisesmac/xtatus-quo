package com.xquo.effect

import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi

/** Align the sampling grid to the scroller and combine two 2x reductions. */
@RequiresApi(33)
internal class ScrollSampling {
  val node = RenderNode("BlurView.scrollSampling")
  private val shader = RuntimeShader("""
    uniform shader content;
    uniform float2 size;
    uniform float2 outSize;
    uniform float2 offset;
    uniform float mirrorEdges;

    half4 tap(float2 p) {
      if (mirrorEdges > 0.5) {
        p = size - abs(mod(p, 2.0 * size) - size);
      }
      return content.eval(clamp(p, float2(0.5), size - 0.5));
    }

    half4 main(float2 position) {
      if (position.x >= outSize.x || position.y >= outSize.y) {
        return half4(0.0);
      }
      float2 base = position * 4.0 - offset;
      float4 sum = float4(0.0);
      for (int y = 0; y < 4; ++y) {
        float dy = float(y) - 1.5;
        for (int x = 0; x < 4; ++x) {
          sum += float4(tap(base + float2(float(x) - 1.5, dy)));
        }
      }
      return half4(sum * 0.0625);
    }
  """.trimIndent())

  fun record(
    input: RenderNode,
    outWidth: Int,
    outHeight: Int,
    offsetX: Float,
    offsetY: Float,
    mirror: Boolean,
  ) {
    // The source must fit at native resolution. Only the top-left output
    // rectangle contains reduced pixels for the next stage.
    val nodeWidth = maxOf(input.width, outWidth)
    val nodeHeight = maxOf(input.height, outHeight)
    shader.setFloatUniform("size", input.width.toFloat(), input.height.toFloat())
    shader.setFloatUniform("outSize", outWidth.toFloat(), outHeight.toFloat())
    shader.setFloatUniform("offset", offsetX, offsetY)
    shader.setFloatUniform("mirrorEdges", if (mirror) 1f else 0f)
    node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    node.setPosition(0, 0, nodeWidth, nodeHeight)
    val canvas = node.beginRecording(nodeWidth, nodeHeight)
    try {
      canvas.drawRenderNode(input)
    } finally {
      node.endRecording()
    }
  }

  fun clear() { node.discardDisplayList() }
}
