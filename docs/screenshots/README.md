# Capturas de InfoPerú

Galería en español para el README principal. Los archivos terminados en `-claro`
y `-oscuro` corresponden a los dos temas de la aplicación.

## Entorno

- Fecha: 14 de diciembre de 2026.
- AVD independiente: `InfoPeruScreenshots`, perfil Pixel 7.
- Android 16 / API 36, x86_64, 1080 × 2400, densidad 420.
- Variante: `prodDebug`.
- Idioma por aplicación: `es-PE`.

## Alcance

La prueba abre el grafo de navegación real desde instrumentación, sin autenticar
una cuenta. Recorre acceso, registro, recuperación, inicio, noticias, emergencias,
Mi lista, perfil, edición de cuenta, apariencia, idioma, opiniones, términos,
privacidad, acerca de la app.

El repositorio de perfil se sustituye **solo en la prueba** por un usuario ficticio
(`Usuario Demo`, `demo@example.com`). Los métodos de escritura del sustituto
rechazan llamadas. No se guardan cambios de cuenta, no se publican opiniones y
no se realizan llamadas telefónicas. Mi lista muestra el estado sin guardados.

Inicio y Noticias consultan los servicios configurados por el proyecto y pueden
mostrar datos almacenados en caché o estados de disponibilidad del proveedor.
Las cifras visibles son parte de la captura, no una validación de su vigencia.
Estas pruebas no certifican el acceso real con Google ni escrituras en Firestore.

## Repetir la captura

Con el emulador iniciado, desde la raíz del repositorio:

```powershell
.\gradlew.bat :app:assembleProdDebug :app:assembleProdDebugAndroidTest
adb -s emulator-5556 install -r app/build/outputs/apk/prod/debug/app-prod-debug.apk
adb -s emulator-5556 install -r app/build/outputs/apk/androidTest/prod/debug/app-prod-debug-androidTest.apk
adb -s emulator-5556 shell cmd locale set-app-locales com.devpaul.infographic --locales es-PE
adb -s emulator-5556 shell am instrument -w -e class com.devpaul.infographic.ReadmeScreenshotsTest -e readmeScreenshots true com.devpaul.infographic.test/androidx.test.runner.AndroidJUnitRunner
adb -s emulator-5556 pull /sdcard/Android/data/com.devpaul.infographic/files/readme-screenshots/. docs/screenshots/
```

Sustituye `emulator-5556` por el identificador que indique `adb devices`.
`ReadmeScreenshotsTest` solo realiza la captura cuando recibe el argumento
`readmeScreenshots=true`. Los PNG conservan la resolución original del emulador;
el README limita su altura al mostrarlos.

## Resultados

- Compilación de `prodDebug` y del APK de instrumentación: correcta.
- Recorrido completo de captura en ambos temas: `OK (1 test)`.
- Recaptura de Noticias sin la guía superpuesta: `OK (1 test)`.
- Verificación de PNG: 1080 × 2400 y 30 referencias del README existentes.
- Regresión final: `OK (17 tests)`. Incluye márgenes del sistema, caché,
  cuotas, guías, disposición de noticias y cambio y persistencia del idioma.
- En ejecuciones previas, `languageUpdatesVisibleTextWithoutRestartingTheActivity`
  falló de forma intermitente: esperaba `Perfil` y observaba `Profile`.
  La ejecución final completa pasó sin modificar el código de producción.

La primera ejecución con `es-PE` también encontró que la limpieza del test de
idioma solo admite `es`, `en` o `system`. Se repitió esa comprobación con `es`,
que es el valor que utiliza el selector de la app. El emulador queda en español.
