# HEART ALERT — adaptadores de dispositivos

## Contrato común
Todos los proveedores deben emitir:
`{ bpm, timestamp, source, deviceName, manufacturer, rrIntervalsMs? }`.
La función `mobile/providers/heart-rate-provider.js` normaliza y valida los datos. No inventa lecturas ni convierte datos antiguos en tiempo real.

## Apple Watch
Fuentes incluidas:
- `ios/WatchCompanion/HeartAlertWatchApp.swift`: app watchOS, sesión HealthKit de fútbol, lectura de frecuencia cardíaca y envío por WatchConnectivity.
- `ios/PhoneBridge/HeartAlertWatchReceiver.swift`: receptor para la app iOS que publica notificaciones con lecturas verificadas.
- `ios/PhoneBridge/HeartAlertWatchPlugin.swift`: plugin Capacitor que publica el evento `heartRate` a JavaScript.
- `mobile/providers/platform-watch.js`: adaptador JS para el puente watchOS.

Integración pendiente para generar el binario:
1. Crear targets iOS y watchOS en Xcode (el repositorio aún no contiene el proyecto nativo generado).
2. Añadir ambos archivos al target correspondiente.
3. Activar HealthKit y HealthKit Workout Processing en el target watchOS y añadir las descripciones de privacidad requeridas.
4. Activar WatchConnectivity y añadir `HeartAlertWatchReceiver.swift` y `HeartAlertWatchPlugin.swift` al target iOS.
5. Registrar `HeartAlertWatchPlugin` en el `CAPBridgeViewController` personalizado del host Capacitor y comprobar que el plugin se expone como `HeartAlertWatch`.
6. Probar permisos, bloqueo de pantalla, desconexión y transferencia con Apple Watch físico.

La sesión HealthKit produce lecturas de entrenamiento; no es una API universal para extraer continuamente cualquier dato histórico del reloj.

## Wear OS
Fuente incluida:
- `wear/HeartAlertWear`: módulo Android Wear OS que inicia una sesión de fútbol con Health Services y publica BPM por Wearable Data Layer.
- `wear/PhoneBridge/HeartAlertWearReceiver.kt`: receptor Data Layer del teléfono.
- `android/PhoneBridge/HeartAlertWearPlugin.java`: plugin Capacitor que reenvía las lecturas como evento `heartRate`.
- `mobile/providers/platform-watch.js`: adaptador JS compartido.

Integración pendiente:
1. Incluir el módulo en un proyecto Android con Gradle y configurar el plugin de Google Services / Wearable según la app anfitriona.
2. Añadir `HeartAlertWearReceiver.kt` y `HeartAlertWearPlugin.java` al módulo Android anfitrión; registrar el plugin Capacitor y declarar el servicio Data Layer en el manifiesto del teléfono.
3. Configurar permisos de sensores y probar en reloj real.
4. Para Galaxy Watch4+, integrar Samsung Health Sensor SDK en una app Wear OS específica. La distribución del SDK requiere aprobación de Samsung y registro de firma/app; este módulo no contiene el AAR propietario.

## Xiaomi, Huawei, Garmin, Fitbit, Amazfit, Polar, Suunto y COROS
No existe una API BLE universal que permita leer cualquier reloj de estas marcas. Se admite directamente cualquier modelo que publique Heart Rate Service 0x180D / Measurement 0x2A37. Para otros modelos, añadir un adaptador solo cuando exista SDK/API oficial y acceso autorizado. No usar protocolos privados no verificados.

## Compilaciones automáticas
- Android anfitrión + puente de Wear Data Layer: workflow `.github/workflows/mobile-build.yml`; genera un APK debug de prueba.
- App iOS anfitriona + companion watchOS: workflow `.github/workflows/ios-build.yml`; compila artefactos para simuladores, no firmados para distribución.
- App complementaria Wear OS: workflow `.github/workflows/wear-build.yml`; genera un APK debug independiente del reloj.

## Estado de entrega
Los archivos de companion, los puentes y las canalizaciones de compilación están añadidos como código fuente de integración. No afirmar que Apple Watch o Wear OS ya conectan con la app publicada: faltan pruebas en hardware, firma de distribución, emparejamiento y verificación de transferencia en segundo plano. La app web no puede acceder a HealthKit ni a Health Services por sí sola.

## Controles en HEART ALERT
La interfaz ya incluye botones separados para Apple Watch y Galaxy / Wear OS. En la web o en una compilación móvil sin los plugins nativos registrados, mostrarán un error explícito; no se generan pulsaciones ficticias. En el reloj, el usuario debe iniciar la sesión de entrenamiento para que HealthKit/Health Services entregue datos.

## Limitaciones verificadas
- El repositorio todavía no contiene proyectos Xcode ni un proyecto Android anfitrión generado; por eso los archivos Swift/Kotlin/Java son fuentes de integración y no un binario listo para instalar.
- Samsung Health Sensor SDK está restringido a Galaxy Watch4+ y requiere aprobación de partner para distribución. El código de Wear OS genérico usa Health Services y no suplanta ese SDK.
- La fuente Xiaomi u otros fabricantes solo funciona directamente si el modelo expone el perfil BLE estándar. No se ha implementado ni validado un protocolo propietario.
