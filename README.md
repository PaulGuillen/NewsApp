# 📱 InfoPerú / InfoXPeru

Aplicación Android modular para consultar noticias y servicios de interés en Perú:

- 📰 Noticias nacionales e internacionales, con distintas fuentes y selección de país.
- 💱 Consulta del tipo de cambio del dólar y del valor de la UIT (Unidad Impositiva Tributaria).
- 🆘 Directorio de emergencias de distritos de Lima: policía, bomberos y serenazgo.
- 🔖 Noticias guardadas para consultar desde Mi lista.
- 🔐 Acceso con Google o correo, registro y recuperación de contraseña con Firebase Authentication.
- 👤 Perfil, edición de datos y envío de opiniones sobre la aplicación.
- 🌗 Apariencia clara y oscura, con recursos en español e inglés.
- 💾 Caché local de servicios y guías de uso en la interfaz.

<br><br>

## 🧭 Tecnologías principales

- **Kotlin**, **Jetpack Compose** y **Material 3** — interfaz declarativa y componentes compartidos.
- **Arquitectura por capas**, **MVVM / MVI** y **ViewModels** — organización de datos, lógica y estado de pantalla.
- **Koin** con **KSP** — inyección de dependencias entre módulos.
- **Coroutines** y **Flow** — operaciones asíncronas y estado observable.
- **Navigation Compose** — grafos de autenticación y funcionalidades.
- **Retrofit**, **OkHttp**, **Gson** y **Simple XML** — consumo de servicios REST y fuentes XML.
- **Firebase Authentication** y **Cloud Firestore** — autenticación y datos remotos de usuarios.
- **Room** y **DataStore** — caché local, preferencias y almacenamiento de datos.
- **Coil** y **Shimmer** — imágenes y estados de carga.
- **Node.js** — [backend REST de InfoPerú](https://github.com/PaulGuillen/InfoPeru-BE).
- **Gradle Kotlin DSL**, **catálogo de versiones** y **buildSrc** — configuración compartida y módulos independientes.

<br><br>

## 🚀 Requisitos para ejecutar el proyecto

- **Android Studio** compatible con el Android Gradle Plugin configurado en `gradle/libs.versions.toml`.
- **JDK 21** y Android SDK con `compileSdk 36` y `targetSdk 36`, según `buildSrc/src/main/kotlin/Config.kt`.
- Emulador o dispositivo con **API 28 (Android 9)** o superior (`minSdk 28`).
- Proyecto **Firebase** configurado para `com.devpaul.infographic`, con `google-services.json` en `app/` o en el directorio de la variante.
- Proveedor **Google** habilitado en Firebase Authentication y certificado de firma registrado para acceder con Google.
- **Cloud Firestore** configurado con las reglas necesarias para las colecciones utilizadas.
- Conexión a Internet para autenticación y consultas remotas.

### Configuración local

1. Abre el proyecto y configura `sdk.dir` en `local.properties` con la ubicación de tu Android SDK.
2. Completa las propiedades de firma `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD` en ese archivo. El plugin de aplicación las lee al configurar Gradle, incluso para desarrollo. No publiques el archivo ni el almacén de claves.
3. Agrega la configuración de Firebase y sincroniza Gradle.
4. Selecciona **devDebug** y ajusta `BASE_URL` de `dev` en `buildSrc/src/main/kotlin/plugin/environment.gradle.kts` para apuntar a tu backend local, accesible desde el emulador o dispositivo.

```powershell
.\gradlew.bat :app:assembleDevDebug
.\gradlew.bat :app:installDevDebug
```

Las variantes combinan los ambientes **dev / prod** con los tipos **debug / release**. `dev` apunta a una dirección de red local configurada en el proyecto; `prod` utiliza el backend alojado en Fly.io. Las direcciones de los servicios de noticias y consultas también se definen en el plugin de ambiente.

Para generar el bundle de producción:

```powershell
.\gradlew.bat :app:bundleProdRelease
```

Consulta [la guía de publicación](RELEASE.md) para la firma, optimización con R8 y validación de release. Las [reglas y pruebas de Firestore](firebase/README.md) describen la integración pendiente de las reglas de comentarios y opiniones privadas; compilar la app no publica esas reglas.

---

<br><br>

## 🛠️ Estructura de módulos

| Módulo | Propósito |
|--------|-----------|
| `app` | Punto de entrada, composición de Koin, grafo principal y control de actualizaciones |
| `feature/auth` | Acceso con Google o correo, registro y recuperación de contraseña |
| `feature/home` | Inicio, noticias destacadas, tipo de cambio y UIT |
| `feature/news` | Consulta y detalle de noticias |
| `feature/emergency` | Directorio de emergencias por distrito |
| `feature/mylist` | Consulta y gestión de noticias guardadas |
| `feature/profile` | Perfil, preferencias y opiniones de usuarios |
| `feature/shared` | Componentes Compose, estados de carga, guías y recursos compartidos |
| `core-domain` | Modelos y contratos compartidos de dominio |
| `core-data` | Acceso a datos, servicios remotos, caché Room y persistencia |
| `core-platform` | Tema, recursos e integraciones comunes de Android |
| `session` | Utilidades y almacenamiento de sesión compartidos |
| `navigation` | Infraestructura de navegación compartida |
| `buildSrc` | Plugins de convención y configuración común de compilación |

Los módulos se registran en `settings.gradle.kts`. Consulta también la [descripción de arquitectura](ARQUITECTURA_PROYECTO.md).

---

<br><br>

## 🎨 Diseño y demostración

Capturas tomadas en el emulador **InfoPeruScreenshots**, con perfil Pixel 7, Android 16 (API 36) y resolución 1080 × 2400, en **español**. Cada pantalla se muestra en modo claro y oscuro, con una altura de **380 px**.

El perfil y su diálogo de edición utilizan **Usuario Demo** (`demo@example.com`), inyectado únicamente durante la prueba. No se inició sesión en una cuenta personal ni se enviaron opiniones. Inicio y Noticias utilizan los servicios configurados en la variante `prodDebug`; sus datos y disponibilidad pueden variar.

### 🔐 Acceso y seguridad

**Modo claro**

<p align="center">
<img height="380" alt="Acceso a InfoPerú en español, modo claro" src="docs/screenshots/acceso-claro.png" />
<img height="380" alt="Registro de cuenta, modo claro" src="docs/screenshots/registro-claro.png" />
<img height="380" alt="Recuperación de contraseña, modo claro" src="docs/screenshots/recuperar-claro.png" />
</p>

**Modo oscuro**

<p align="center">
<img height="380" alt="Acceso a InfoPerú en español, modo oscuro" src="docs/screenshots/acceso-oscuro.png" />
<img height="380" alt="Registro de cuenta, modo oscuro" src="docs/screenshots/registro-oscuro.png" />
<img height="380" alt="Recuperación de contraseña, modo oscuro" src="docs/screenshots/recuperar-oscuro.png" />
</p>

### 🏠 Inicio y noticias

<p align="center">
<img height="380" alt="Inicio con indicadores y servicios, modo claro" src="docs/screenshots/inicio-claro.png" />
<img height="380" alt="Inicio con indicadores y servicios, modo oscuro" src="docs/screenshots/inicio-oscuro.png" />
<img height="380" alt="Noticias por país, modo claro" src="docs/screenshots/noticias-claro.png" />
<img height="380" alt="Noticias por país, modo oscuro" src="docs/screenshots/noticias-oscuro.png" />
</p>

### 🆘 Emergencias y noticias guardadas

<p align="center">
<img height="380" alt="Directorio de emergencias, modo claro" src="docs/screenshots/emergencias-claro.png" />
<img height="380" alt="Directorio de emergencias, modo oscuro" src="docs/screenshots/emergencias-oscuro.png" />
<img height="380" alt="Mi lista sin noticias guardadas, modo claro" src="docs/screenshots/mi-lista-claro.png" />
<img height="380" alt="Mi lista sin noticias guardadas, modo oscuro" src="docs/screenshots/mi-lista-oscuro.png" />
</p>

### 👤 Perfil y edición de cuenta

Datos ficticios de demostración; la prueba abre el diálogo de edición sin guardar cambios.

<p align="center">
<img height="380" alt="Perfil de Usuario Demo, modo claro" src="docs/screenshots/perfil-demo-claro.png" />
<img height="380" alt="Perfil de Usuario Demo, modo oscuro" src="docs/screenshots/perfil-demo-oscuro.png" />
<img height="380" alt="Edición de cuenta de demostración, modo claro" src="docs/screenshots/editar-cuenta-demo-claro.png" />
<img height="380" alt="Edición de cuenta de demostración, modo oscuro" src="docs/screenshots/editar-cuenta-demo-oscuro.png" />
</p>

### ⚙️ Apariencia, idioma y opiniones

<details>
<summary>Ver preferencias y formulario de opiniones en ambos temas</summary>

<p align="center">
<img height="380" alt="Selector de apariencia, modo claro" src="docs/screenshots/apariencia-claro.png" />
<img height="380" alt="Selector de apariencia, modo oscuro" src="docs/screenshots/apariencia-oscuro.png" />
<img height="380" alt="Español seleccionado, modo claro" src="docs/screenshots/idioma-claro.png" />
<img height="380" alt="Español seleccionado, modo oscuro" src="docs/screenshots/idioma-oscuro.png" />
<img height="380" alt="Formulario de opiniones sin enviar, modo claro" src="docs/screenshots/opiniones-claro.png" />
<img height="380" alt="Formulario de opiniones sin enviar, modo oscuro" src="docs/screenshots/opiniones-oscuro.png" />
</p>

</details>

### 📄 Información y documentos legales

<details>
<summary>Ver términos, privacidad, acerca de la app</summary>

<p align="center">
<img height="380" alt="Términos y condiciones, modo claro" src="docs/screenshots/terminos-claro.png" />
<img height="380" alt="Términos y condiciones, modo oscuro" src="docs/screenshots/terminos-oscuro.png" />
<img height="380" alt="Política de privacidad, modo claro" src="docs/screenshots/privacidad-claro.png" />
<img height="380" alt="Política de privacidad, modo oscuro" src="docs/screenshots/privacidad-oscuro.png" />
<img height="380" alt="Acerca de la app, modo claro" src="docs/screenshots/acerca-de-claro.png" />
<img height="380" alt="Acerca de la app, modo oscuro" src="docs/screenshots/acerca-de-oscuro.png" />
</p>

</details>

Consulta [el procedimiento y los resultados de las pruebas](docs/screenshots/README.md).

### 🎬 Video de funcionalidades

Video de una versión anterior, conservado como referencia histórica:

https://github.com/user-attachments/assets/4d74e088-98a0-4ba6-84f3-1825d33271a7

<br><br>

## Autor ✒️

* **Paul Guillen Acuña** - *Mi Repositorio* - [PaulGuillen](https://github.com/PaulGuillen?tab=repositories)
