import { registerPlugin } from '@capacitor/core';

const AppleWatchBridge = registerPlugin('HeartAlertWatch');
const WearWatchBridge = registerPlugin('HeartAlertWear');

export async function connectWatchProvider(kind, onMeasurement, onDisconnect = () => {}) {
  const plugin = kind === 'apple' ? AppleWatchBridge : WearWatchBridge;
  const listener = await plugin.addListener('heartRate', value => onMeasurement(value));
  try {
    await plugin.start();
  } catch (error) {
    await listener.remove();
    throw error;
  }
  return async () => {
    await listener.remove();
    try { await plugin.stop(); } catch {}
    onDisconnect();
  };
}
