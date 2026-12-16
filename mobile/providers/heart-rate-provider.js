/**
 * Provider contract shared by all HEART ALERT native integrations.
 * Every provider emits { bpm, timestamp, source, deviceName, manufacturer, rrIntervalsMs }.
 */
export function normalizeHeartRate(input, defaults = {}) {
  const bpm = Math.round(Number(input?.bpm));
  const date = input?.timestamp ? new Date(input.timestamp) : new Date();
  if (!Number.isFinite(bpm) || bpm < 25 || bpm > 240 || Number.isNaN(date.getTime())) return null;
  return {
    bpm,
    timestamp: date.toISOString(),
    source: String(input?.source || defaults.source || 'UNKNOWN'),
    deviceName: String(input?.deviceName || defaults.deviceName || 'Dispositivo'),
    manufacturer: String(input?.manufacturer || defaults.manufacturer || ''),
    rrIntervalsMs: Array.isArray(input?.rrIntervalsMs) ? input.rrIntervalsMs.filter(x => Number.isFinite(x) && x > 0 && x < 3000) : []
  };
}

/**
 * Capacitor plugins can implement this interface:
 * start({ onMeasurement, onStatus, onDisconnect }) -> Promise<stopFunction>
 * Providers are optional; missing native plugins are reported, never faked.
 */
export async function startPlatformProvider(name, callbacks = {}) {
  const plugins = globalThis.Capacitor?.Plugins || {};
  const plugin = plugins[name];
  if (!plugin || typeof plugin.start !== 'function') {
    throw new Error('La integración nativa ' + name + ' todavía no está instalada en esta compilación.');
  }
  return plugin.start({
    onMeasurement: value => {
      const reading = normalizeHeartRate(value);
      if (reading) callbacks.onMeasurement?.(reading);
    },
    onStatus: value => callbacks.onStatus?.(String(value || '')),
    onDisconnect: () => callbacks.onDisconnect?.()
  });
}

export const HEART_RATE_PROVIDER_CAPABILITIES = Object.freeze({
  bleStandard: true,
  appleWatchHealthKit: 'watchOS companion source included; requires Xcode target, HealthKit entitlement and phone bridge registration',
  wearOsHealthServices: 'Wear OS companion source included; requires Wear module and phone Data Layer receiver',
  samsungHealthSensor: 'Requires Samsung SDK AAR, Galaxy Watch4+ and Samsung partner approval for distribution',
  vendorPrivateProtocols: 'Not assumed; requires a documented vendor SDK or verified model-specific protocol'
});
