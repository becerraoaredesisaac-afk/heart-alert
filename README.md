# HEART ALERT — Complete Premium BLE

Prototipo web educativo de monitorización deportiva de frecuencia cardíaca, con interfaz premium y compatibilidad Web Bluetooth para sensores que implementen el perfil estándar Heart Rate.

## Publicación

La aplicación está preparada para GitHub Pages. Mantiene el punto de entrada `index.html` y no necesita compilación ni dependencias externas.

## Funciones

- Interfaz adaptable a móviles y ordenadores.
- Conexión BLE mediante Web Bluetooth al servicio Heart Rate (`0x180D`) y característica Heart Rate Measurement (`0x2A37`).
- Lecturas del sensor identificadas como BLE y separadas de las lecturas simuladas.
- Conexión, desconexión y gestión de pérdida de señal.
- Modos de reposo, entrenamiento y recuperación.
- Límites independientes y validados por actividad.
- Aviso visual cuando una lectura queda fuera del rango configurado.
- Historial local, gráfico y exportación CSV.
- Perfil y contacto de emergencia guardados en el navegador.
- Manejo de errores de almacenamiento y renderizado seguro del historial.

## Cómo conectar un sensor

1. Abre la web publicada mediante HTTPS.
2. Usa un navegador compatible con Web Bluetooth (por ejemplo, Chrome en Android o en un ordenador compatible).
3. Enciende una banda pectoral o reloj que exponga el perfil estándar Bluetooth Heart Rate.
4. Pulsa **Conectar banda / reloj** para filtrar dispositivos que anuncian el perfil Heart Rate. Si tu dispositivo no aparece, prueba **Buscar otros dispositivos**: podrás seleccionarlo manualmente y HEART ALERT comprobará si ofrece el servicio cardíaco estándar.

La búsqueda ampliada no convierte protocolos propietarios en compatibles: si el reloj no ofrece el servicio Heart Rate (`0x180D`) y la característica de medición (`0x2A37`), la conexión se rechazará con un mensaje explicativo. Algunos relojes requieren su propia aplicación o una integración nativa con Apple Health / Health Connect.

## Compatibilidad

Web Bluetooth requiere un contexto seguro (HTTPS) y permiso explícito del usuario. No está soportado de forma nativa por Safari en iPhone/iPad ni por Firefox. En esos navegadores, el panel puede utilizarse en modo demostración, pero no conectar directamente un sensor mediante esta API.

## Privacidad

El perfil, el contacto y el historial se almacenan en `localStorage` del navegador. Esta versión no envía datos a servidores, no sincroniza entre dispositivos y no transmite alertas a contactos.

## Seguridad y limitaciones

HEART ALERT es un prototipo educativo, no un producto sanitario ni un sistema de emergencias. Los umbrales son configurables por el usuario y no son recomendaciones médicas. Las lecturas de sensores pueden ser inexactas o interrumpirse. Una lectura aislada fuera de rango no diagnostica una enfermedad. La aplicación no llama automáticamente al 112 ni contacta con hospitales. Ante dolor en el pecho, desmayo o dificultad intensa para respirar, detén la actividad y llama al 112; no esperes a que la aplicación confirme una alerta.
