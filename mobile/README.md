# HEART ALERT 2.2 — conexión web y móvil

## Cuenta y almacenamiento
No hay registro, inicio de sesión ni backend de usuarios. Perfil, límites, contacto, historial y sesiones se guardan en el almacenamiento local del navegador o del WebView nativo del dispositivo. No se envían a un servidor. El almacenamiento es independiente por navegador/dispositivo: Safari, Chrome y la app instalada no comparten automáticamente sus datos. Borrar los datos del navegador o desinstalar la app puede borrar esa información; exporta el CSV si quieres conservar una copia.

## Conectividad Bluetooth
- Web en Chrome/Edge compatible: requiere HTTPS y un sensor que exponga el servicio estándar Heart Rate 0x180D / Measurement 0x2A37.
- Safari en iPhone: no implementa Web Bluetooth. HTTPS, añadir a pantalla de inicio o cambiar permisos no habilita esta API. La web debe mostrar esta limitación.
- App nativa iOS/Android: el puente `mobile/native-ble.js` usa `@capacitor-community/bluetooth-le`; Vite lo empaqueta y `app.js` lo selecciona automáticamente cuando corre dentro de Capacitor. La app solicita permisos Bluetooth del sistema.
- No todos los relojes publican el perfil estándar. Algunos solo sincronizan con su propia aplicación o HealthKit/Health Connect; esos modelos requieren integración específica del fabricante o de la plataforma.

## Compilar
Requisitos: Node.js 20+, Android Studio/SDK; para iOS, Mac con Xcode y firma Apple.
```bash
npm install
npm run build
npx cap add android
npx cap sync android
npx cap open android
```
Para iOS en Mac:
```bash
npx cap add ios
npx cap sync ios
npx cap open ios
```

## Estado real de compatibilidad (actualizado)
- La conexión BLE nativa permite seleccionar dispositivos que anuncian el perfil estándar Heart Rate 0x180D y recibir 0x2A37.
- La app ahora solicita también acceso opcional a Device Information y muestra el fabricante/nombre cuando el dispositivo los publica.
- La búsqueda web de otros dispositivos puede mostrar periféricos BLE, pero solo se aceptan como fuente de pulsaciones si exponen un servicio y una característica compatibles.
- Apple Watch, Samsung Galaxy Watch/Wear OS y protocolos propietarios de Xiaomi, Huawei, Garmin, Fitbit, Amazfit, Polar, Suunto y COROS no quedan habilitados por el panel informativo: requieren sus adaptadores oficiales o que el modelo publique el perfil BLE estándar.
- No se ha certificado compatibilidad por marca o gama. Hace falta probar cada modelo y firmware en un dispositivo físico.

## Segundo plano
La conexión BLE nativa está integrada para uso con la app abierta. La monitorización persistente con pantalla bloqueada aún no está implementada: iOS necesita configuración CoreBluetooth background/restoration y Android un Foreground Service `connectedDevice` con notificación persistente y permisos. No afirmar que funciona en segundo plano hasta añadir esos componentes y probarlos en teléfonos reales.

## Estado y seguridad
La compilación CI de Android genera un APK debug si pasa. No genera IPA ni firma de App Store. Probar con una banda física antes de usar en entrenamientos. HEART ALERT es una herramienta deportiva/educativa, no un dispositivo médico ni sistema de emergencias.

## Adaptadores nativos en desarrollo
Consulta [PROVIDER-INTEGRATION.md](./PROVIDER-INTEGRATION.md) para el código fuente watchOS, Wear OS y los puentes Capacitor. Los targets nativos anfitriones aún deben generarse y registrarse antes de compilar e instalar.

## Compatibilidad ampliada de dispositivos
Consulta [DEVICE-COMPATIBILITY.md](./DEVICE-COMPATIBILITY.md) para la estrategia de integración de Apple Watch, Galaxy Watch, Xiaomi Smart Band, Garmin, Polar, Wahoo y sensores BLE estándar. La presencia de una familia en esa estrategia no significa que todos sus modelos estén ya soportados: la compatibilidad se confirma por modelo y firmware.
