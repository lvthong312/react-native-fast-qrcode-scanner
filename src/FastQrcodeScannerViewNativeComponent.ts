import { codegenNativeComponent, type ViewProps } from 'react-native';
import type { DirectEventHandler } from 'react-native/Libraries/Types/CodegenTypesNamespace';

export interface NativeProps extends ViewProps {
  onQrCodeScanned?: DirectEventHandler<Readonly<{
    value: string;
  }>>;
  startCamera?: boolean
}

export default codegenNativeComponent<NativeProps>('FastQrcodeScannerView');
