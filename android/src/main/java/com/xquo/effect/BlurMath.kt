package com.xquo.effect

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

internal object BlurMath {
  // The sampling shader combines at least the first two 2x reductions.
  const val BASE_REDUCTION = 4

  // Optical calibration at amount 40 against Messenger and Composer references.
  // Color (Delta E 2000) and patch-spread comparisons favor 82% of nominal
  // amount / 2 sigma. This is an empirical fit, not a Figma formula.
  private const val FIGMA_SIGMA_SCALE = 0.82f

  fun sigmaPixels(amount: Float, density: Float): Float =
    amount * density / 2f * FIGMA_SIGMA_SCALE

  fun reduction(sigma: Float, shaderAvailable: Boolean): Float {
    var factor = BASE_REDUCTION.toFloat()
    // Keep the kernel below Skia's threshold for another resampling pass.
    while (shaderAvailable && sigma / factor > 3.5f) factor *= 2f
    return factor
  }

  // Cover the Gaussian kernel plus one texel each for scroll phase and interpolation.
  fun sampleGuard(sigma: Float, reduction: Float): Int =
    ((ceil(3f * sigma / reduction) + 2f) * reduction).toInt()

  // Box reduction and bilinear reconstruction add variance. Remove only
  // the excess over the calibrated 4x path, in full-resolution pixels.
  fun filterSigma(sigma: Float, reduction: Float): Float {
    if (reduction <= BASE_REDUCTION) return sigma
    val extraVariance = (reduction * reduction - BASE_REDUCTION * BASE_REDUCTION) * 0.25f
    return sqrt(sigma * sigma - extraVariance)
  }

  fun scrollPhase(offset: Float, reduction: Float): Float =
    offset - floor(offset / reduction) * reduction

  fun alignedExtent(pixels: Int, guard: Int, reduction: Float): Int =
    (ceil((pixels + guard * 2) / reduction) * reduction).toInt()

  // AOSP RenderEffect uses sigma = 0.57735 * radius + 0.5 for positive radii.
  // Invert it AFTER downsampling, including its additive half-pixel term.
  fun renderEffectRadius(sigmaPixels: Float): Float =
    ((sigmaPixels - 0.5f) / 0.57735f).coerceAtLeast(0.01f)
}
