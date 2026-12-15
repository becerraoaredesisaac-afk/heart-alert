# HEART ALERT 2.0 Professional

Panel web deportivo de frecuencia cardíaca, lectura BLE estándar, sesiones, estadísticas locales y alertas informativas.

## Funciones
- Web Bluetooth para dispositivos con Heart Rate Service 0x180D y Measurement 0x2A37.
- Parser BLE de BPM 8/16 bits, detección de contacto y RR intervals.
- Limpieza de conexiones fallidas, desconexión y watchdog de lecturas caducadas.
- Bloqueo de lecturas demo mientras el sensor está conectado.
- Sesiones con media, máximo, mínimo, duración y exportación CSV.
- Aviso sonoro al detectar pulsaciones fuera de los límites configurados (con pausa de seguridad de 5 segundos entre sonidos); activa el sonido desde el panel para permitir audio en el navegador.\n- Avisos visuales tras tres lecturas consecutivas fuera de los límites configurados; notificaciones opcionales.
- Historial local, migración del formato anterior y diseño responsive.

## Publicación y prueba
1. Abrir la web mediante HTTPS.
2. Usar Chrome/Edge compatible en Android o escritorio.
3. Activar una banda/reloj que emita el perfil estándar Heart Rate.
4. Pulsar Conectar banda / reloj. Si no aparece, usar Buscar otros dispositivos.
5. Iniciar una sesión para calcular sus estadísticas.

No todos los relojes emiten Heart Rate BLE. Los protocolos propietarios requieren integraciones separadas. Safari de iPhone no ofrece Web Bluetooth nativo.

## Arquitectura iOS y Android
Consulta mobile/README.md. Se propone CoreBluetooth y HealthKit en iOS; Bluetooth LE y Health Connect en Android. Estos adaptadores nativos aún no están implementados: requieren proyectos nativos, permisos, firma y pruebas físicas.

## Privacidad y seguridad
Perfil, contacto, historial y sesiones se guardan en el almacenamiento local del navegador. Las notificaciones son locales y opcionales. No se envían datos a servidores ni se contacta automáticamente con emergencias. HEART ALERT es un prototipo deportivo/educativo, no un dispositivo médico. Los límites son configurados por el usuario y no son recomendaciones médicas. Ante síntomas graves, detén el ejercicio y llama al 112.
