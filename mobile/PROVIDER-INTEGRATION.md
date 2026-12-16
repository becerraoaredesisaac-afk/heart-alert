# HEART ALERT — adaptadores de dispositivos

## Contrato común
Todos los proveedores deben emitir:
`{ bpm, timestamp, source, deviceName, manufacturer, rrIntervalsMs? }`.
La función `mobile/providers/heart-rate-provider.js` normaliza y valida los datos. No inventa lecturas ni convierte datos antiguos en tiempo real.

## Apple Watch
Fuentes incluidas:
- `ios/WatchCompanion/HeartAlertWatchApp.swift`: app watchOS, sesión HealthKit de fútbol, lectura de frecuencia cardíaca y envío por WatchConnectivity.
- `ios/PhoneBridge/HeartAlertWatchReceiver.swift`: receptor para la app iOS que publica notificaciones con lecturas verificadas.

Integración pendiente para generar el binario:
1. Crear targets iOS y watchOS en Xcode (el repositorio aún no contiene el proyecto nativo generado).
2. Añadir ambos archivos al target correspondiente.
3. Activar HealthKit y HealthKit Workout Processing en el target watchOS y añadir las descripciones de privacidad requeridas.
4. Activar WatchConnectivity y ejecutar `HeartAlertWatchReceiver.shared.activate()` al iniciar la app iOS.
5. Crear el plugin Capacitor que escuche `Notification.Name.heartAlertWatchMeasurement` y emita `onMeasurement` a JavaScript.
6. Probar permisos, bloqueo de pantalla, desconexión y transferencia con Apple Watch físico.

La sesión HealthKit produce lecturas de entrenamiento; no es una API universal para extraer continuamente cualquier dato histórico del reloj.

## Wear OS
Fuente incluida:
- `wear/HeartAlertWear`: módulo Android Wear OS que inicia una sesión de fútbol con Health Services y publica BPM por Wearable Data Layer.

Integración pendiente:
1. Incluir el módulo en un proyecto Android con Gradle y configurar el plugin de Google Services / Wearable según la app anfitriona.
2. Añadir el receptor Data Layer al módulo Android del teléfono y reenviar los mensajes a HEART ALERT.
3. Configurar permisos de sensores y probar en reloj real.
4. Para Galaxy Watch4+, integrar Samsung Health Sensor SDK en una app Wear OS específica. La distribución del SDK requiere aprobación de Samsung y registro de firma/app; este módulo no contiene el AAR propietario.

## Xiaomi, Huawei, Garmin, Fitbit, Amazfit, Polar, Suunto y COROS
No existe una API BLE universal que permita leer cualquier reloj de estas marcas. Se admite directamente cualquier modelo que publique Heart Rate Service 0x180D / Measurement 0x2A37. Para otros modelos, añadir un adaptador solo cuando exista SDK/API oficial y acceso autorizado. No usar protocolos privados no verificados.

## Estado de entrega
Los archivos de companion y el contrato están añadidos como código fuente de integración. No afirmar que Apple Watch o Wear OS ya conectan con la app publicada: faltan los proyectos nativos anfitriones, registro del plugin y pruebas en hardware. La app web no puede acceder a HealthKit ni a Health Services por sí sola.
