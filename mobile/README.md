# HEART ALERT 2.0 — arquitectura móvil nativa

Esta carpeta documenta la ruta móvil. No afirma que ya exista una aplicación nativa publicada.

## Adaptadores objetivo
- iOS: CoreBluetooth para sensores BLE que anuncien Heart Rate; HealthKit para leer datos autorizados de Apple Health / Apple Watch. HealthKit no es un canal BLE genérico.
- Android: Bluetooth LE con permisos runtime según versión; Health Connect como fuente de datos autorizados.
- Los protocolos propietarios requieren SDK o integración del fabricante. No hay compatibilidad universal garantizada.
- Persistencia local con migraciones, exportación y borrado. Sin nube por defecto.

## Contrato de dominio propuesto
```ts
type HeartRateMeasurement = {
  bpm: number;
  timestamp: string;
  source: 'ble' | 'healthkit' | 'health_connect' | 'demo';
  deviceId?: string;
  rrIntervalsMs?: number[];
  contactDetected?: boolean | null;
};
interface HeartRateSource {
  connect(): Promise<void>;
  disconnect(): Promise<void>;
  onMeasurement(cb: (m: HeartRateMeasurement) => void): () => void;
  onSignalLost(cb: () => void): () => void;
}
```

## Permisos y privacidad
Solicitar Bluetooth, notificaciones y acceso a salud solo al activar cada función; explicar finalidad; permitir revocación, exportación y borrado. No pedir credenciales Apple/Google ni transmitir datos sanitarios por defecto.

## Estado real
La web implementa BLE Web estándar, BPM de 8/16 bits, detección de contacto y RR intervals, watchdog, sesiones, estadísticas locales, CSV y notificaciones web opcionales. CoreBluetooth, HealthKit y Health Connect requieren proyectos nativos, permisos, firma y pruebas físicas; están pendientes.
