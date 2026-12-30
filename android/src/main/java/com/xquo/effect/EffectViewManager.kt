package com.xquo.effect

import android.graphics.Color
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.views.view.ReactViewGroup
import com.facebook.react.views.view.ReactViewManager

@ReactModule(name = EffectViewManager.REACT_CLASS)
class EffectViewManager : ReactViewManager() {
  override fun getName() = REACT_CLASS
  override fun createViewInstance(context: ThemedReactContext): ReactViewGroup = EffectView(context)

  @ReactProp(name = "blurIntensity", defaultInt = 100)
  fun setBlurIntensity(view: ReactViewGroup, value: Int) { (view as EffectView).strength = value }

  @ReactProp(name = "blurAmount", defaultFloat = -1f)
  fun setBlurAmount(view: ReactViewGroup, value: Float) { (view as EffectView).blurAmount = value }

  @ReactProp(name = "blurEdgeMode")
  fun setBlurEdgeMode(view: ReactViewGroup, value: String?) { (view as EffectView).blurEdgeMode = value ?: "clamp" }

  @ReactProp(name = "blurScope")
  fun setBlurScope(view: ReactViewGroup, value: String?) { (view as EffectView).sheetScope = value == "sheet" }

  @ReactProp(name = "intensity")
  fun setIntensity(view: ReactViewGroup, value: String?) { (view as EffectView).material = value ?: "regular" }

  @ReactProp(name = "theme")
  fun setTheme(view: ReactViewGroup, value: String?) { (view as EffectView).theme = value ?: "system" }

  @ReactProp(name = "effect")
  fun setEffect(view: ReactViewGroup, value: String?) { /* Glass uses the frosted material fallback. */ }

  @ReactProp(name = "interactive", defaultBoolean = false)
  fun setInteractive(view: ReactViewGroup, value: Boolean) { /* Touch handling uses ordinary ViewProps. */ }

  override fun setBackgroundColor(view: ReactViewGroup, backgroundColor: Int) {
    (view as EffectView).tint = backgroundColor
    super.setBackgroundColor(view, Color.TRANSPARENT)
  }

  override fun setBoxShadow(view: ReactViewGroup, shadows: ReadableArray?) {
    (view as EffectView).hasBoxShadow = shadows != null && shadows.size() > 0
    super.setBoxShadow(view, shadows)
  }

  companion object { const val REACT_CLASS = "MTREffectView" }
}
