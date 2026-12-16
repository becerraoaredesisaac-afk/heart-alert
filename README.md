# HEART ALERT 2.2

Monitor deportivo de frecuencia cardíaca, sesiones, estadísticas locales y alertas informativas.

## Privacidad y cuentas
- Acceso directo: no hay pantalla de registro, cuentas ni inicio de sesión.
- La app funciona como instalación local y no necesita crear una cuenta ni conectarse a un servidor de usuarios.
- Perfil, contacto, límites, historial y sesiones se guardan localmente en el navegador o WebView de la app.
- Los datos no se sincronizan entre Safari, Chrome y la app instalada. Cada entorno mantiene su almacenamiento local.
- Exporta el historial CSV para guardar una copia externa.

## Conexión con sensores
- Web Bluetooth: Chrome/Edge compatible en HTTPS, con sensor BLE estándar Heart Rate 0x180D y Measurement 0x2A37.
- Safari iPhone no admite Web Bluetooth; no se puede activar desde una página HTTPS. Para iPhone se necesita la aplicación nativa.
- App nativa: Capacitor + plugin BLE. En la app, el botón de conexión utiliza el adaptador nativo. Ver `mobile/README.md`.
- La compatibilidad depende de que la pulsera exponga el perfil estándar; los protocolos propietarios necesitan integración específica.

## App móvil
```bash
npm install
npm run build
npx cap add android
npx cap sync android
npx cap open android
```
Para iOS se necesita macOS/Xcode, `npx cap add ios`, firma y provisioning profile.

GitHub Actions intenta generar un APK debug de Android. No existe aún IPA firmado ni publicación en tiendas. La monitorización BLE con pantalla bloqueada está pendiente de implementar con servicios/background modes nativos.

## Seguridad
HEART ALERT es una herramienta deportiva/educativa, no un producto sanitario ni sistema de emergencias. Los umbrales son configurados por el usuario, no son recomendaciones médicas. Ante síntomas graves, detén la actividad y llama al 112.
