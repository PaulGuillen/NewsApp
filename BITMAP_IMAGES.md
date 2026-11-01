# Optimización de imágenes

## Revisión del aviso de Google Play

La captura corresponde a la versión 12 y muestra métodos ofuscados
(`B4.k.invoke`, `M4.e.invoke`, `p1.c.c` y llamadas bajo `J5`). El mapping local
se ha regenerado con las compilaciones posteriores: no permite atribuir esos
nombres con certeza al código actual de la versión publicada.

En el código fuente actual no se encontraron descargas de imágenes de red con
`HttpURLConnection` ni `URL.openStream`. Las imágenes remotas usan Coil o los
helpers de Glide. `UpdateChecker` descarga texto de configuración, no imágenes.

Sí se encontraron oportunidades de reducir memoria y trabajo en el hilo principal:

| Lugar | Antes | Cambio |
| --- | --- | --- |
| Cámara y galería del perfil | `BitmapFactory.decodeStream`, resolución completa, stream sin cierre explícito y compresión síncrona | Coil con tamaño de salida máximo de 1024 × 1024, proporción conservada y compresión en `Dispatchers.IO` |
| Avatar almacenado como Base64 | Decodificación completa del bitmap desde Compose | Conversión a bytes fuera del hilo principal; `AsyncImage` decodifica según el espacio disponible |
| Imagen de agradecimiento | `rememberAsyncImagePainter` sin resolución explícita | `AsyncImage` resuelve el tamaño con las restricciones del componente |
| Imagen de publicación | `rememberAsyncImagePainter` sin resolución explícita | `AsyncImage` resuelve el tamaño con las restricciones del componente |

Se conserva JPEG con calidad 40 para los datos enviados por el formulario.
La conversión para subir fotos usa el `ImageLoader` compartido y desactiva su caché
para esa solicitud: la cámara puede volver a escribir sobre la misma URI.
Las vistas mantienen las políticas de caché predeterminadas de Coil.

El selector procesa la imagen en una coroutine ligada a la composición, cancela
una selección anterior y conserva la foto previa si falla el procesamiento.
Solo entrega la nueva foto al formulario cuando la conversión termina.

No quedan usos directos de `BitmapFactory` ni de `rememberAsyncImagePainter`
en el código fuente de la aplicación. Coil y Glide siguen realizando decodificación
internamente; eso es parte del funcionamiento de una biblioteca de imágenes.

## Verificación ejecutada

- `gradlew.bat :app:compileProdDebugKotlin :app:assembleProdRelease --console=plain`:
  compilación debug y release correctas, incluidas las comprobaciones vitales
  de lint y la optimización con R8.
- Revisión de llamadas: sin decodificaciones directas con `BitmapFactory`
  ni usos de `rememberAsyncImagePainter` en el código fuente.
- `git diff --check`: sin errores de espacios en blanco.

## Validación visual pendiente

No se ejecutaron pruebas visuales ni mediciones de memoria en dispositivo en esta
revisión. Queda pendiente verificar:

- Foto grande desde galería y cámara, en vertical y horizontal: orientación,
  proporción, previsualización y guardado correctos.
- Repetir una captura de cámara: debe mostrarse la nueva imagen.
- Seleccionar un archivo inválido: mostrar error y conservar la foto anterior.
- Abandonar el formulario mientras procesa: cancelar sin entregar resultados tardíos.
- Avatares, publicaciones y agradecimientos con imágenes grandes y red lenta.

El resultado del aviso debe comprobarse cuando Google Play analice el próximo
artefacto. Esta revisión no mide el consumo máximo de memoria en ejecución.

Referencia: [implementación de AsyncImage en Coil 2.1.0](https://github.com/coil-kt/coil/blob/2.1.0/coil-compose-base/src/main/java/coil/compose/AsyncImage.kt).
