/**
 * HEART ALERT BLE adapter.
 * Connects to the Bluetooth SIG Heart Rate profile and exposes device diagnostics.
 * Vendor-specific watch integrations must use their official platform SDKs.
 */
import { BleClient } from '@capacitor-community/bluetooth-le';

const HR_SERVICE = '0000180d-0000-1000-8000-00805f9b34fb';
const HR_MEASUREMENT = '00002a37-0000-1000-8000-00805f9b34fb';
const DEVICE_INFO_SERVICE = '0000180a-0000-1000-8000-00805f9b34fb';
const MANUFACTURER_NAME = '00002a29-0000-1000-8000-00805f9b34fb';
const BATTERY_SERVICE = '0000180f-0000-1000-8000-00805f9b34fb';

function decodeText(value) {
  try { return new TextDecoder().decode(new Uint8Array(value.buffer, value.byteOffset, value.byteLength)).replace(/\0/g, '').trim(); }
  catch { return ''; }
}

export async function startNativeHeartRate(onMeasurement, onDisconnected = () => {}, onDevice = () => {}, discoverAll = false) {
  await BleClient.initialize({ androidNeverForLocation: true });
  const device = await BleClient.requestDevice(discoverAll
    ? { optionalServices: [HR_SERVICE, DEVICE_INFO_SERVICE, BATTERY_SERVICE] }
    : { services: [HR_SERVICE], optionalServices: [DEVICE_INFO_SERVICE, BATTERY_SERVICE] });
  await BleClient.connect(device.deviceId, onDisconnected);
  try {
    let manufacturer = '';
    try {
      const info = await BleClient.read(device.deviceId, DEVICE_INFO_SERVICE, MANUFACTURER_NAME);
      manufacturer = decodeText(info);
    } catch { /* Device information is optional. */ }
    onDevice({ name: device.name || 'Sensor BLE', manufacturer, deviceId: device.deviceId, services: device.uuids || [] });
    await BleClient.startNotifications(device.deviceId, HR_SERVICE, HR_MEASUREMENT, value => {
      if (!value || value.byteLength < 2) return;
      const flags = value.getUint8(0);
      const bpm = (flags & 1) ? value.getUint16(1, true) : value.getUint8(1);
      const contactSupported = !!(flags & 4);
      const contactDetected = contactSupported ? !!(flags & 2) : null;
      let offset = (flags & 1) ? 3 : 2;
      if (flags & 8) offset += 2;
      const rrIntervalsMs = [];
      if (flags & 16) {
        while (offset + 1 < value.byteLength) {
          rrIntervalsMs.push(Math.round(value.getUint16(offset, true) * 1000 / 1024));
          offset += 2;
        }
      }
      if (Number.isFinite(bpm) && bpm >= 25 && bpm <= 240) {
        onMeasurement({ bpm, timestamp: new Date().toISOString(), source: 'BLE', deviceId: device.deviceId, deviceName: device.name || 'Sensor BLE', manufacturer, rrIntervalsMs, contactDetected });
      }
    });
  } catch (error) {
    try { await BleClient.disconnect(device.deviceId); } catch {}
    throw error;
  }
  return async () => {
    try { await BleClient.stopNotifications(device.deviceId, HR_SERVICE, HR_MEASUREMENT); } catch {}
    try { await BleClient.disconnect(device.deviceId); } catch {}
  };
}
