#import "FastQrcodeScannerView.h"

#import <react/renderer/components/FastQrcodeScannerViewSpec/ComponentDescriptors.h>
#import <react/renderer/components/FastQrcodeScannerViewSpec/EventEmitters.h>
#import <react/renderer/components/FastQrcodeScannerViewSpec/Props.h>
#import <react/renderer/components/FastQrcodeScannerViewSpec/RCTComponentViewHelpers.h>

#import "RCTFabricComponentsPlugins.h"
#import <AVFoundation/AVFoundation.h>
#import "FastQrcodeScanner-Swift.h"

using namespace facebook::react;

@interface FastQrcodeScannerView () <RCTFastQrcodeScannerViewViewProtocol, FastQrcodeScannerDelegate>

@end

@implementation FastQrcodeScannerView {
    FastQrcodeScannerImpl * _view;
    AVCaptureSession *_captureSession;
    AVCaptureVideoPreviewLayer *_previewLayer;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
    return concreteComponentDescriptorProvider<FastQrcodeScannerViewComponentDescriptor>();
}

- (instancetype)initWithFrame:(CGRect)frame
{
  if (self = [super initWithFrame:frame]) {
    static const auto defaultProps = std::make_shared<const FastQrcodeScannerViewProps>();
    _props = defaultProps;

    _view = [[FastQrcodeScannerImpl alloc] init];
    _view.deletegate = self;
    self.contentView = _view;
  }

  return self;
}

- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps
{
    const auto &oldViewProps = *std::static_pointer_cast<FastQrcodeScannerViewProps const>(_props);
    const auto &newViewProps = *std::static_pointer_cast<FastQrcodeScannerViewProps const>(props);

//    if (oldViewProps.color != newViewProps.color) {
//        NSString * colorToConvert = [[NSString alloc] initWithUTF8String: newViewProps.color.c_str()];
//        [_view setBackgroundColor:[self hexStringToColor:colorToConvert]];
//    }

    [super updateProps:props oldProps:oldProps];
}

Class<RCTComponentViewProtocol> FastQrcodeScannerViewCls(void)
{
    return FastQrcodeScannerView.class;
}

- hexStringToColor:(NSString *)stringToConvert
{
    NSString *noHashString = [stringToConvert stringByReplacingOccurrencesOfString:@"#" withString:@""];
    NSScanner *stringScanner = [NSScanner scannerWithString:noHashString];

    unsigned hex;
    if (![stringScanner scanHexInt:&hex]) return nil;
    int r = (hex >> 16) & 0xFF;
    int g = (hex >> 8) & 0xFF;
    int b = (hex) & 0xFF;

    return [UIColor colorWithRed:r / 255.0f green:g / 255.0f blue:b / 255.0f alpha:1.0f];
}

- (void)onQrCodeScannedWithValue:(NSString *)value {
  const auto eventEmitter = std::static_pointer_cast<const FastQrcodeScannerViewEventEmitter>(_eventEmitter);
  if (eventEmitter) {
    
    eventEmitter->onQrCodeScanned({
      .value = [value UTF8String],
    });
  }
}

@end
