#import <React/RCTViewComponentView.h>
#import <UIKit/UIKit.h>
#import <AVFoundation/AVFoundation.h>
#ifndef FastQrcodeScannerViewNativeComponent_h
#define FastQrcodeScannerViewNativeComponent_h

NS_ASSUME_NONNULL_BEGIN

@interface FastQrcodeScannerView : RCTViewComponentView<AVCaptureMetadataOutputObjectsDelegate>
@end

NS_ASSUME_NONNULL_END

#endif /* FastQrcodeScannerViewNativeComponent_h */
