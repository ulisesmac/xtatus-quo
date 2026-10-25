package com.xquo.effect

internal object BlurMath {
  // Optical calibration at amount 40 against Messenger and Composer references.
  // Color (Delta E 2000) and patch-spread comparisons favor 82% of nominal
  // amount / 2 sigma. This is an empirical fit, not a Figma formula.
  private const val FIGMA_SIGMA_SCALE = 0.82f

  fun sigmaPixels(amount: Float, density: Float): Float =
    amount * density / 2f * FIGMA_SIGMA_SCALE

  // AOSP RenderEffect uses sigma = 0.57735 * radius + 0.5 for positive radii.
  // Invert it AFTER downsampling, including its additive half-pixel term.
  fun renderEffectRadius(sigmaPixels: Float): Float =
    ((sigmaPixels - 0.5f) / 0.57735f).coerceAtLeast(0.01f)
}
