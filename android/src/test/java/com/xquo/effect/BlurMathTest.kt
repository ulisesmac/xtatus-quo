package com.xquo.effect

import org.junit.Assert.assertEquals
import org.junit.Test

class BlurMathTest {
  @Test fun figmaFortyHasCalibratedSigmaAcrossDensitiesAndCaptureRounding() {
    for (density in listOf(0.75f, 1f, 1.5f, 2f, 2.625f, 3f, 4f)) {
      for (scale in listOf(0.25f, 0.251f, 0.267f, 0.5f, 1f)) {
        val radius = BlurMath.renderEffectRadius(BlurMath.sigmaPixels(40f, density) * scale)
        val actualSigma = (0.57735f * radius + 0.5f) / scale / density
        assertEquals("density=$density scale=$scale", 16.4f, actualSigma, 0.0001f)
      }
    }
  }

  @Test fun fractionalAmountsAreNotRoundedToIntensityPercentages() {
    for (amount in listOf(8f, 15.5f, 25f, 39.75f, 64f, 100f)) {
      val density = 2.625f
      val scale = 0.253f
      val radius = BlurMath.renderEffectRadius(BlurMath.sigmaPixels(amount, density) * scale)
      assertEquals(amount * 0.41f, (0.57735f * radius + 0.5f) / scale / density, 0.0001f)
    }
  }

  @Test fun zeroAmountHasZeroTargetSigma() {
    assertEquals(0f, BlurMath.sigmaPixels(0f, 3f), 0f)
  }

  @Test fun onlyScrollingBackdropsIncreaseReductionAtSkiaThresholds() {
    assertEquals(4f, BlurMath.reduction(46f, false), 0f)
    assertEquals(4f, BlurMath.reduction(-1f, true), 0f)
    assertEquals(4f, BlurMath.reduction(14f, true), 0f)
    assertEquals(8f, BlurMath.reduction(14.01f, true), 0f)
    assertEquals(16f, BlurMath.reduction(BlurMath.sigmaPixels(40f, 2.625f), true), 0f)
  }

  @Test fun baseReductionKeepsTheOriginalFilterStrength() {
    for (sigma in listOf(-1f, 0f, 14f, 43.05f)) {
      assertEquals(sigma, BlurMath.filterSigma(sigma, BlurMath.reduction(sigma, false)), 0f)
    }
    assertEquals(14f, BlurMath.filterSigma(14f, BlurMath.reduction(14f, true)), 0f)
  }

  @Test fun scrollingCompensatesForAdditionalVarianceAtEachReductionStep() {
    for ((sigma, extraVariance) in listOf(14.01f to 12f, 28.01f to 60f, 56.01f to 252f)) {
      val filtered = BlurMath.filterSigma(sigma, BlurMath.reduction(sigma, true))
      assertEquals(sigma * sigma, filtered * filtered + extraVariance, 0.001f)
    }
  }

  @Test fun scrollPhaseWrapsAcrossZeroAndRepeatsOnTheSameGrid() {
    for (factor in listOf(4f, 8f, 16f, 32f)) {
      assertEquals(factor - 0.25f, BlurMath.scrollPhase(-0.25f, factor), 0f)
      assertEquals(0f, BlurMath.scrollPhase(-factor, factor), 0f)
      assertEquals(0.25f, BlurMath.scrollPhase(factor * 3 + 0.25f, factor), 0f)
    }
  }

  @Test fun paddedInputCoversBothEdgesWithoutAddingAnExtraAlignedTile() {
    assertEquals(4, BlurMath.alignedExtent(1, 0, 4f))
    assertEquals(16, BlurMath.alignedExtent(10, 3, 16f))
    assertEquals(32, BlurMath.alignedExtent(11, 3, 16f))
    assertEquals(1344, BlurMath.alignedExtent(1029, 155, 16f))
  }
}
