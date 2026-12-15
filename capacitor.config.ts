import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.heartalert.app',
  appName: 'HEART ALERT',
  webDir: '.',
  bundledWebRuntime: false,
  plugins: {
    BluetoothLe: {
      displayStrings: {
        scanning: 'Buscando sensores cardíacos',
        cancel: 'Cancelar',
        availableDevices: 'Sensores disponibles',
        noDeviceFound: 'No se encontraron sensores'
      }
    }
  }
};
export default config;
