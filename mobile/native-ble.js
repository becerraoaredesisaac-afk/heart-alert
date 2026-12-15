/**
 * Puente BLE nativo HEART ALERT.
 * Usa el servicio estándar Bluetooth SIG Heart Rate (0x180D / 0x2A37).
 * No sustituye a los protocolos propietarios de cada fabricante.
 */
import { BleClient } from '@capacitor-community/bluetooth-le';

const HEART_RATE_SERVICE = ' heart-rate'.trim() === 'heart-rate' ? '0000180d-0000-1000-8000-00805f9b34fb' : '0000180d-0000-1000-8000-00805f9b34fb';
const HEART_RATE_MEASUREMENT = '00002a37-0000-1000-8000-00805f9b34fb';

export async function startNativeHeartRate(onMeasurement, onDisconnected = () => {}) {
  await BleClient.initialize({ androidNeverForLocation: true });
  const device = await BleClient.requestDevice({ services: [HEART_RATE_SERVICE] });
  await BleClient.connect(device.deviceId, onDisconnected);
  await BleClient.startNotifications(device.deviceId, HEART_RATE_SERVICE, HEART_RATE_MEASUREMENT, (value) => {
    const flags = value.getUint8(0);
    const bpm = (flags & 1) ? value.getUint16(1, true) : value.getUint8(1);
    const contactSupported = !!(flags & 4);
    const contactDetected = contactSupported ? !!(flags & 2) : null;
    const offset = (flags & 1) ? 3 : 2;
    const rrIntervalsMs = [];
    if (flags & 8) for (let p = offset; p + 1 < value.byteLength; p += 2) rrIntervalsMs.push(Math.round(value.getUint16(p, true) * 1000 / 1024));
    if (Number.isFinite(bpm) && bpm >= 25 && bpm <= 240) onMeasurement({ bpm, timestamp: new Date().toISOString(), source: 'ble-native', deviceId: device.deviceId, rrIntervalsMs, contactDetected });
  });
  return async () => {
    try { await BleClient.stopNotifications(device.deviceId, HEART_RATE_SERVICE, HEART_RATE_MEASUREMENT); } catch {}
    try { await BleClient.disconnect(device.deviceId); } catch {}
  };
}
