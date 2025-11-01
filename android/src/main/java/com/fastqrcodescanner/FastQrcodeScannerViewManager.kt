package com.fastqrcodescanner

import android.graphics.Color
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.FastQrcodeScannerViewManagerInterface
import com.facebook.react.viewmanagers.FastQrcodeScannerViewManagerDelegate

@ReactModule(name = FastQrcodeScannerViewManager.NAME)
class FastQrcodeScannerViewManager : SimpleViewManager<FastQrcodeScannerView>(),
  FastQrcodeScannerViewManagerInterface<FastQrcodeScannerView> {
  private val mDelegate: ViewManagerDelegate<FastQrcodeScannerView>

  init {
    mDelegate = FastQrcodeScannerViewManagerDelegate(this)
  }

  override fun getDelegate(): ViewManagerDelegate<FastQrcodeScannerView>? {
    return mDelegate
  }

  override fun getName(): String {
    return NAME
  }

  public override fun createViewInstance(context: ThemedReactContext): FastQrcodeScannerView {
    return FastQrcodeScannerView(context)
  }

  @ReactProp(name = "color")
  override fun setColor(view: FastQrcodeScannerView?, color: String?) {
    view?.setBackgroundColor(Color.parseColor(color))
  }

  companion object {
    const val NAME = "FastQrcodeScannerView"
  }
}
