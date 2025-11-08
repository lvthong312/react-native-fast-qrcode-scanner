package com.fastqrcodescanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactContext
import com.facebook.react.uimanager.events.RCTEventEmitter
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import androidx.camera.core.ExperimentalGetImage

class FastQrcodeScannerView : FrameLayout {

  private val previewView = PreviewView(context)
  private val scanner = BarcodeScanning.getClient()
  private val cameraExecutor = Executors.newSingleThreadExecutor()

  constructor(context: Context) : super(context)
  constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
  constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

  init {
    setBackgroundColor(Color.BLACK)
    addView(
      previewView,
      LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    )
  }


  fun checkAndStartCamera() {
    val status = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
    if (status == PackageManager.PERMISSION_GRANTED) {
      startCamera()
    } else {
      val activity = (context as? ReactContext)?.currentActivity
      if (activity != null) {
        ActivityCompat.requestPermissions(
          activity,
          arrayOf(Manifest.permission.CAMERA),
          101
        )
      } else {
        Toast.makeText(context, "Unable to request permission", Toast.LENGTH_SHORT).show()
      }
    }
  }

  private fun startCamera() {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
      val cameraProvider = cameraProviderFuture.get()

      val preview = Preview.Builder().build().also {
        it.setSurfaceProvider(previewView.surfaceProvider)
      }

      val imageAnalysis = ImageAnalysis.Builder()
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
        .also {
          it.setAnalyzer(cameraExecutor) { imageProxy ->
            processImageProxy(imageProxy)
          }
        }

      val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

      try {
        val lifecycleOwner = (context as? ReactContext)?.currentActivity as? LifecycleOwner
        if (lifecycleOwner != null) {
          cameraProvider.unbindAll()
          cameraProvider.bindToLifecycle(
            lifecycleOwner,
            cameraSelector,
            preview,
            imageAnalysis
          )
        } else {
          Toast.makeText(context, "LifecycleOwner not found", Toast.LENGTH_SHORT).show()
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }, ContextCompat.getMainExecutor(context))
  }
  fun stopCamera() {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
      val cameraProvider = cameraProviderFuture.get()
      cameraProvider.unbindAll()
    }, ContextCompat.getMainExecutor(context))

    // Shutdown executor nếu chưa shutdown
    if (!cameraExecutor.isShutdown) {
      cameraExecutor.shutdownNow()
    }
  }

  @androidx.annotation.OptIn(ExperimentalGetImage::class)
  private fun processImageProxy(imageProxy: ImageProxy) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
      val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
      scanner.process(image)
        .addOnSuccessListener { barcodes ->
          for (barcode in barcodes) {
            barcode.rawValue?.let { value ->
              sendQrCodeEvent(value)
            }
          }
        }
        .addOnFailureListener { it.printStackTrace() }
        .addOnCompleteListener { imageProxy.close() }
    } else {
      imageProxy.close()
    }
  }

  private fun sendQrCodeEvent(value: String) {
    val event = Arguments.createMap().apply {
      putString("value", value)
    }
    val reactContext = context as? ReactContext ?: return
    reactContext
      .getJSModule(RCTEventEmitter::class.java)
      .receiveEvent(id, "onQrCodeScanned", event)
  }

}
