import { StyleSheet, View } from 'react-native';
import { FastQRCodeScanner } from 'react-native-fast-qrcode-scanner';

export default function App() {
  return (
    <View style={styles.container}>
      <FastQRCodeScanner
        style={styles.box}
        onQrCodeScanned={(e) => {
          console.log('value', e?.nativeEvent?.value);
        }}
        startCamera={true}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  box: {
    width: '100%',
    height: '100%',
  },
});
