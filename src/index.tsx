import { useEffect, useState } from 'react';
import { PermissionsAndroid, Platform } from 'react-native';
import FastQrcodeScannerView, {
    type NativeProps,
} from './FastQrcodeScannerViewNativeComponent';
export * from './FastQrcodeScannerViewNativeComponent';

export const FastQRCodeScanner = (
  props: NativeProps & {
    onCameraState?: (granted: boolean) => void;
  }
) => {
  const [hasPermission, setHasPermission] = useState(false);

  useEffect(() => {
    const checkPermission = async () => {
      if (Platform.OS === 'android') {
        try {
          const granted = await PermissionsAndroid.check(
            PermissionsAndroid.PERMISSIONS.CAMERA
          );

          if (!granted) {
            const result = await PermissionsAndroid.request(
              PermissionsAndroid.PERMISSIONS.CAMERA
            );

            if (result === PermissionsAndroid.RESULTS.GRANTED) {
              setHasPermission(true);
            } else {
              props?.onCameraState?.(false);
              setHasPermission(false);
            }
          } else {
            setHasPermission(true);
          }
        } catch (err) {
          setHasPermission(false);
        }
      } else {
        // iOS sẽ xử lý ở Native side hoặc Info.plist
        setHasPermission(true);
      }
    };

    checkPermission();
  }, []);

  if (!hasPermission) {
    return null; // hoặc có thể hiển thị message yêu cầu permission
  }

  return <FastQrcodeScannerView {...props} />;
};
