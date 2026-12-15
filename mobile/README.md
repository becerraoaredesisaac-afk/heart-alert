# HEART ALERT 2.1 — aplicación móvil nativa

Este directorio acompaña a la aplicación web y prepara el empaquetado con Capacitor.

## Requisitos
- Node.js 20+
- Android Studio + Android SDK para Android
- macOS + Xcode para compilar iOS
- Para instalar en iPhone: cuenta Apple Developer, firma y provisioning profile; para App Store, revisión de Apple.

## Preparar proyectos nativos
```bash
npm install
npx cap add android
npx cap add ios
npx cap sync
```
Después abre con `npm run android:open` o `npm run ios:open`.

## BLE nativo
`mobile/native-ble.js` usa `@capacitor-community/bluetooth-le` para descubrir dispositivos que anuncien Heart Rate Service (0x180D) y leer Heart Rate Measurement (0x2A37), incluyendo BPM de 8/16 bits y RR intervals. Es una base de integración: debe conectarse al ciclo de vida de la interfaz y probarse con sensores físicos.

## Segundo plano: limitaciones reales
- **iOS:** CoreBluetooth puede restaurar conexiones y eventos en segundo plano si se habilitan los modos Bluetooth adecuados y se implementa el estado/restauración nativa. iOS puede suspender o terminar procesos; no se garantiza monitorización ilimitada. HealthKit/Apple Watch requieren permisos y APIs separadas.
- **Android:** la monitorización sostenida requiere un Foreground Service de tipo `connectedDevice`, notificación persistente, permisos Bluetooth runtime y tratamiento de restricciones de batería. La implementación de ese servicio y su integración con el puente JS todavía requiere completar y validar el código nativo.
- El plugin BLE por sí solo no garantiza ejecución continua en segundo plano. No se debe presentar la función como operativa hasta completar los servicios nativos y pruebas de bloqueo de pantalla, suspensión y reconexión.

## Sonidos de alarma
La web usa Web Audio y necesita interacción previa del usuario. En la app nativa, el volumen final depende del volumen multimedia/tono, modo silencio, No molestar y políticas del sistema. Una app no puede forzar el volumen físico al máximo ni saltarse esos controles. Para alarmas fiables con pantalla apagada se necesita implementar sonido/notificación nativos en cada plataforma.

## Estado
- Preparado: configuración Capacitor, dependencias, adaptador BLE nativo de perfil estándar.
- Pendiente: generar y revisar proyectos Xcode/Android Studio, integrar adaptador en la interfaz, servicios BLE persistentes de segundo plano, permisos/consentimiento, sonido nativo, firma, pruebas con sensores y publicación en tiendas.
- No hay todavía APK/IPA firmado ni publicación en App Store/Google Play.

Compatibilidad no universal: los dispositivos que no expongan el perfil estándar requieren SDK o integración del fabricante. HEART ALERT es una herramienta deportiva/educativa, no un dispositivo médico ni un sustituto de atención de urgencia.
