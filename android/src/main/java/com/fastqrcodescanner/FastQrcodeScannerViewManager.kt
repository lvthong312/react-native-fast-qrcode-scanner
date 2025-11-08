package com.fastqrcodescanner

import android.widget.Toast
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
  override fun onDropViewInstance(view: FastQrcodeScannerView) {
    super.onDropViewInstance(view)
    view.stopCamera()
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


  @ReactProp(name = "startCamera")
  override fun setStartCamera(view: FastQrcodeScannerView?, value: Boolean) {
    if (value) {
      Thread{
        reactApplicationContext.currentActivity?.runOnUiThread {
          Toast.makeText(reactApplicationContext.currentActivity, "Start", Toast.LENGTH_LONG).show()
        }
      }
      view?.checkAndStartCamera()
    }
  }
  companion object {
    const val NAME = "FastQrcodeScannerView"
  }
}
