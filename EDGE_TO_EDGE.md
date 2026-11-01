# Revisión de edge-to-edge

## Alcance

Revisión estática de los seis grafos registrados en `MainGraph`, sus doce destinos,
la pantalla de actualización obligatoria y los componentes de ventana compartidos.
La aplicación usa `targetSdk = 36`. En Android 15 o posterior el sistema impone
edge-to-edge; en versiones anteriores `MainActivity` llama a `enableEdgeToEdge()`.

| Pantalla | Manejo de insets revisado |
| --- | --- |
| Login | `LoginForm` → `BaseContentLayout`; teclado y footer |
| Registro | `RegisterForm` → `BaseContentLayout`; teclado y footer |
| Inicio | `BaseContentLayout`; header y navegación inferior |
| Agradecimientos | `BaseContentLayout`; header y protección inferior sin footer |
| Noticias | `BaseContentLayout`; header y navegación inferior |
| Emergencias | `BaseContentLayout`; header y navegación inferior |
| Detalle de emergencia | `BaseContentLayout`; header y protección inferior sin footer |
| Mi lista | `BaseContentLayout`; header y navegación inferior |
| Perfil | `BaseContentLayout`; header y navegación inferior |
| Actualizar perfil | `BaseContentLayout`; header, formulario y footer |
| Sugerencias | `BaseContentLayout`; publicaciones, comentarios y editor inferior |
| Acerca de | Destino vacío: `AboutScreen` no dibuja contenido |
| Actualización obligatoria | `safeDrawingPadding` y tarjeta desplazable |

`PostScreen` y `CommentScreen` son contenido de Sugerencias, no destinos independientes.
Los diálogos usan ventanas de Compose con sus propiedades predeterminadas.
La hoja de emergencia usa los insets predeterminados de `ModalBottomSheet` de Material 3.
La tarjeta del tutorial de Noticias usa `safeDrawingPadding`; el canvas que resalta
el objetivo conserva sus coordenadas y tamaño de ventana.

## Cambios

- Un único `BaseContentLayout` para ambas orientaciones, con `WindowInsets.safeDrawing`
  para barras y recortes de pantalla, incluidos los laterales.
- El contenido aplica todo el `innerPadding` de `Scaffold` y lo consume para que
  los descendientes no vuelvan a reservar el mismo espacio.
- Header y footer reservan y consumen sus propios insets; sus alturas siempre
  se descuentan del cuerpo. Las pantallas sin footer protegen el borde inferior
  de forma predeterminada.
- `imePadding` en el layout completo permite que el footer acompañe al teclado;
  `adjustResize` en la actividad permite recibir sus insets en versiones anteriores.
- `TopBarPrincipal` aplica el inset antes de sus 60 dp de contenido.
- El scaffold de estado usa `safeDrawing` para posicionar los snackbars. Sus
  pantallas delegan la protección del cuerpo en `BaseContentLayout`.
- `MainActivity` usa `enableEdgeToEdge` solo antes de Android 15. El contraste
  de los iconos de ambas barras se configura con `WindowInsetsControllerCompat`
  mediante `SideEffect`, según el tema de Compose.

## Aviso de APIs obsoletas de Google Play

El aviso de la versión 12 menciona `Window.setStatusBarColor`,
`Window.setNavigationBarColor` y `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`.
El mapping local anterior permite identificar estos orígenes:

| Nombre ofuscado | Origen en el mapping local |
| --- | --- |
| `b.p.a` | `androidx.activity.EdgeToEdgeApi26.setUp` |
| `b.r.a` | `androidx.activity.EdgeToEdgeApi29.setUp` |
| `com.google.android.material.datepicker.n.F` | Código de `MaterialDatePicker` que incluye `EdgeToEdgeUtils.applyEdgeToEdge` |
| `h2.q.f` | Incluye el helper de la app `DesignKt.setStatusBarColor`, integrado por R8 |

Los nombres dependen del artefacto y su mapping: `b.g.b` no se pudo identificar
con certeza en este mapping local. No reutilizar estos nombres para otra compilación.

Cambios aplicados:

- Eliminado `Design.kt`: el helper ya no tenía consumidores y escribía directamente
  los colores de ambas barras con APIs obsoletas.
- AndroidX Activity y Activity Compose alineados en `1.11.0`.
- Material Components actualizado de `1.12.0` a `1.14.0`, cuya utilidad de barras
  limita las escrituras de color a versiones anteriores a Android 15.
- Core KTX alineado en `1.16.0`, versión de Core requerida por Material Components.
- La llamada de la app a `enableEdgeToEdge()` queda limitada a Android 14 o anterior;
  Android 15 y 16 usan el comportamiento obligatorio del sistema para este target SDK.

Las librerías conservan referencias a APIs antiguas para dispositivos compatibles
con `minSdk = 28`. Que esas referencias existan no implica que se ejecuten en
Android 15. La desaparición del aviso solo se puede comprobar cuando Google Play
analice un nuevo artefacto; el aviso mostrado corresponde a la versión 12 ya subida.

Fuentes: [código de Material 1.14.0](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/internal/EdgeToEdgeUtils.java),
[AndroidX Activity 1.11.0](https://developer.android.com/jetpack/androidx/releases/activity#1.11.0)
y [cambios de Android 15](https://developer.android.com/about/versions/15/behavior-changes-15#edge-to-edge).

## Verificación ejecutada

- `gradlew.bat :app:compileProdDebugKotlin --console=plain`: `BUILD SUCCESSFUL`;
  incluye la compilación de los módulos de las pantallas revisadas.
- `gradlew.bat :app:compileProdDebugKotlin :app:assembleProdRelease --console=plain`:
  `BUILD SUCCESSFUL`, incluidas las comprobaciones vitales de lint y R8, después
  de actualizar las dependencias y limitar la inicialización antigua por versión.
- `dependencyInsight` de `prodReleaseRuntimeClasspath` confirma Activity `1.11.0`.
- El mapping regenerado de `prodRelease` ya no contiene `DesignKt` ni su helper.
- APK generado: `app/build/outputs/apk/prod/release/app-prod-release.apk`.
- `git diff --check`: sin errores de espacios en blanco.

## Validación visual pendiente

No había dispositivos ni emuladores conectados al ejecutar `adb devices`.
La revisión de código y la compilación no certifican el resultado visual ni
garantizan que desaparezca inmediatamente la recomendación de Google Play.

Probar todos los destinos con contenido en Android 14, 15 y 16:

- Vertical y horizontal, navegación por gestos y por tres botones.
- Dispositivo con recorte de cámara, especialmente en horizontal.
- Tema claro y oscuro: iconos de ambas barras legibles.
- Abrir y cerrar el teclado en Login, Registro, Actualizar perfil y Sugerencias:
  campos y acciones accesibles, sin espacio inferior duplicado.
- Primer y último elemento de cada lista, botones inferiores y snackbars.
- Hoja de emergencia, diálogos y tutorial de Noticias.
- Actualización obligatoria en horizontal y con fuente grande: el botón debe
  poder alcanzarse mediante desplazamiento.

Referencia: [Insets en Compose](https://developer.android.com/develop/ui/compose/system/insets-ui).
