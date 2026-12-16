# HEART ALERT — estrategia de compatibilidad de dispositivos

## Objetivo

Ampliar HEART ALERT para recibir frecuencia cardíaca del mayor número posible de relojes, pulseras y bandas de pecho, sin prometer compatibilidad universal cuando el fabricante no expone una interfaz accesible.

La app debe normalizar todas las fuentes en un único formato interno:

`{ bpm, timestamp, source, deviceName, connectionType, rrIntervalsMs? }`

Las alertas, sesiones, historial y estadísticas deben consumir ese formato sin depender de la marca del dispositivo.

## Capas de integración

### 1. Bluetooth LE estándar — primera prioridad

Mantener el adaptador BLE actual para dispositivos que anuncien:

- Heart Rate Service: `0x180D`
- Heart Rate Measurement: `0x2A37`

Debe funcionar con sensores de pecho y wearables que expongan el perfil Bluetooth SIG estándar. La búsqueda avanzada puede descubrir otros periféricos, pero solo se deben aceptar como fuente cardíaca tras identificar un servicio/protocolo compatible.

### 2. Apple Watch — integración específica Apple

No asumir que Apple Watch ofrece un servicio BLE Heart Rate estándar accesible a cualquier app.

La vía prevista es una app complementaria watchOS que use HealthKit y una sesión de entrenamiento (`HKWorkoutSession` / `HKLiveWorkoutBuilder`) para recibir muestras de frecuencia cardíaca durante el entrenamiento y transferirlas a HEART ALERT en el iPhone mediante los mecanismos de comunicación watchOS/iOS.

Requisitos:
- Proyecto y target watchOS en Xcode.
- Permisos HealthKit y capacidades de entrenamiento en segundo plano.
- Comunicación segura entre reloj e iPhone.
- Sesión de entrenamiento explícita, iniciada y detenida por el usuario.
- Pruebas con Apple Watch físico y firma de Apple.

La lectura de datos históricos de Salud no equivale a una transmisión en directo.

### 3. Samsung Galaxy Watch — integración Wear OS

Para relojes Wear OS 3 o posterior, evaluar una app complementaria para reloj con Wear Health Services, que expone frecuencia cardíaca durante sesiones de ejercicio. Detectar capacidades en tiempo de ejecución y no asumir la misma frecuencia de muestreo en todos los modelos.

Para funciones específicas del sensor Samsung (por ejemplo IBI), evaluar Samsung Health Sensor SDK. Samsung limita su SDK de sensores a Galaxy Watch4 y posteriores con Wear OS Powered by Samsung y exige aprobación de partner para distribuir una app que lo utilice. No basar la compatibilidad pública en el modo desarrollador.

### 4. Xiaomi Smart Band y otros wearables

- Intentar primero el perfil BLE estándar 0x180D/0x2A37.
- Si el modelo no lo expone, identificar el protocolo oficial/SDK disponible para esa generación.
- No implementar protocolos privados por conjetura ni declarar compatibilidad por el mero hecho de que el reloj aparezca en el escaneo BLE.
- Mantener una matriz por modelo y firmware, ya que las capacidades pueden variar entre generaciones.

### 5. Garmin, Polar, Wahoo y bandas de pecho

Priorizar los dispositivos que publiquen el servicio BLE Heart Rate estándar. Añadir adaptadores específicos únicamente cuando un modelo requiera una API o SDK del fabricante y sus condiciones permitan la integración.

## Matriz inicial de compatibilidad

| Familia | Vía principal | Estado en HEART ALERT |
|---|---|---|
| Bandas de pecho BLE estándar | BLE 0x180D/0x2A37 | Integración base presente; pendiente prueba física por modelo |
| Polar | BLE estándar cuando esté disponible | Por verificar por modelo |
| Wahoo | BLE estándar cuando esté disponible | Por verificar por modelo |
| Garmin | BLE estándar cuando esté disponible | Por verificar por modelo |
| Xiaomi Smart Band | BLE estándar o integración específica | Por verificar por generación |
| Samsung Galaxy Watch | Wear Health Services / Samsung SDK | Integración específica pendiente |
| Apple Watch | watchOS + HealthKit + comunicación con iPhone | Integración específica pendiente |

## Reglas de producto y seguridad

- La app debe mostrar marca/modelo detectado, fuente de datos, hora de última lectura y estado de conexión.
- Si el dispositivo no entrega lecturas, mostrar señal interrumpida; nunca mantener la última cifra como si fuera actual.
- Diferenciar lecturas en directo de datos sincronizados/históricos.
- Guardar perfil, sesiones e historial localmente en el dispositivo; no añadir cuentas ni backend para estas integraciones.
- Solicitar únicamente permisos necesarios y explicar su finalidad.
- HEART ALERT es una herramienta deportiva/educativa, no un dispositivo médico ni un sistema de emergencias.
- La compatibilidad final debe certificarse con pruebas en dispositivos físicos y versiones de firmware concretas.

## Orden de implementación recomendado

1. Consolidar una interfaz común de proveedores de frecuencia cardíaca y robustecer BLE estándar.
2. Añadir detección y diagnóstico del dispositivo BLE (servicios, características y fabricante).
3. Crear la app complementaria watchOS para Apple Watch.
4. Crear la app complementaria Wear OS para Galaxy Watch y evaluar la vía Samsung Partner.
5. Investigar y añadir modelos Xiaomi por generación según documentación/protocolo verificable.
6. Ejecutar una matriz de pruebas de conexión, pérdida de señal, reconexión, pantalla bloqueada, batería y alertas.

## Referencias oficiales

- Apple — Running workout sessions: https://developer.apple.com/documentation/healthkit/running-workout-sessions
- Apple — Build a workout app for Apple Watch: https://developer.apple.com/documentation/healthkit/build-a-workout-app-for-apple-watch
- Android — Wear Health Services compatibility: https://developer.android.com/health-and-fitness/health-services/compatibility
- Samsung — Health Sensor SDK: https://developer.samsung.com/health/sensor/overview.html
- Samsung — App creation and partner approval: https://developer.samsung.com/health/sensor/process.html
