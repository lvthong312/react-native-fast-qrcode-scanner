//
//  FastQrcodeScannerImpl.swift
//  FastQrcodeScanner
//
//  Created by Thong Luong on 1/11/25.
//

import Foundation
import UIKit
import AVFoundation
@objc public protocol FastQrcodeScannerDelegate: AnyObject {
  func onQrCodeScanned(value: String)
}

@objc public class FastQrcodeScannerImpl: UIView, AVCaptureMetadataOutputObjectsDelegate {
  @objc public weak var deletegate: FastQrcodeScannerDelegate?
  private var captureSession: AVCaptureSession!
  private var previewLayer: AVCaptureVideoPreviewLayer!
  
  private let btnSubmit = UIButton(type: .system)
  private var isCameraPermissionGranted: Bool = false
  public override init(frame: CGRect) {
    super.init(frame:frame)
    checkPermissionAndSetupCamera()
    btnSubmit.setTitle("Hello", for: .normal)
    btnSubmit.addTarget(self, action: #selector(onPressSubmit), for: .touchUpInside)
    btnSubmit.backgroundColor = .blue
    btnSubmit.translatesAutoresizingMaskIntoConstraints = false
    addSubview(btnSubmit)
    NSLayoutConstraint.activate([
      btnSubmit.centerXAnchor.constraint(equalTo: centerXAnchor),
      btnSubmit.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -16)
    ])
  }
  
  required init?(coder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }
  @objc private func onPressSubmit() {
    deletegate?.onQrCodeScanned(value: "Hello")
    captureSession?.startRunning()
  }
 
//  public override func didMoveToWindow() {
//    super.didMoveToWindow()
//    if window != nil {
//      checkPermissionAndSetupCamera()
//    }
//  }
  private func checkPermissionAndSetupCamera() {
    switch AVCaptureDevice.authorizationStatus(for: .video) {
    case .authorized:
      setupCamera()
    case .notDetermined:
      AVCaptureDevice.requestAccess(for: .video) {
        [weak self] granted in DispatchQueue.main.async{
          if granted {
            self?.setupCamera()
          }
          else {
            print("QRScanner: Permission denined")
          }
        }
      }
    default:
      print("QRScanner: Camera access not allowed")
    }
  }
  private func setupCamera(){
    isCameraPermissionGranted = true
    let session = AVCaptureSession()
    guard let device = AVCaptureDevice.default(for: .video),
          let input = try? AVCaptureDeviceInput(device: device)
    else {
      print("QRScanner: No camera available")
      return
    }
    if session.canAddInput(input) {
      session.addInput(input)
    }
    
    let output = AVCaptureMetadataOutput()
    if(session.canAddOutput(output)) {
      session.addOutput(output)
      output.setMetadataObjectsDelegate(self, queue: DispatchQueue.main)
      output.metadataObjectTypes = [.qr]
    }
    let preview = AVCaptureVideoPreviewLayer(session: session)
    preview.videoGravity = .resizeAspectFill
    layer.addSublayer(preview)
    captureSession = session
    previewLayer = preview
    captureSession.startRunning()
  }
  
  override public func layoutSubviews() {
    super.layoutSubviews()
    previewLayer?.frame = bounds
//    if isCameraPermissionGranted {
//      captureSession?.startRunning()
//    }
//  
  }
  
  public func metadataOutput(_ output: AVCaptureMetadataOutput,
                             didOutput metadataObjects: [AVMetadataObject],
                             from connection: AVCaptureConnection) {
    guard let metadataObj = metadataObjects.first as? AVMetadataMachineReadableCodeObject,
          let value = metadataObj.stringValue else { return }

    deletegate?.onQrCodeScanned(value: value)
  }
  
  deinit {
    captureSession?.stopRunning()
  }
}
