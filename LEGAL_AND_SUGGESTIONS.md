# Documentos legales y participación de InfoPerú

## Acceso nativo desde Perfil

Perfil → Términos y condiciones / Política de privacidad abre pantallas Compose,
con navegación atrás, desplazamiento, colores del tema e insets compartidos.
No se añaden enlaces, casillas ni bloqueos legales al inicio de sesión o registro.
No se registra una aceptación que el usuario no haya realizado.

Los textos describen las funciones de InfoPerú, el perfil, las fotos, los aportes
visibles, los servicios de Firebase/Analytics, las fuentes externas y las
solicitudes relacionadas con datos. No reutilizan las páginas de Think.

El responsable y correo están configurados por `environment.gradle.kts` en ambos
flavors. Definir las propiedades de Gradle antes de publicar:

```properties
infoperu.legalResponsible=Nombre del responsable
infoperu.legalContactEmail=correo de contacto
```

Mientras no se confirme esa identidad, se muestra «Equipo de InfoPerú» y un
acceso al contacto del desarrollador de la ficha de Google Play. Estos valores
deben revisarse junto con los textos, los proveedores realmente habilitados,
la conservación y el procedimiento de eliminación antes de publicar la política.
La versión de la app se conserva en `1.0.10`, código `13`.

Se eliminó la copia de contraseñas al crear perfiles. Al actualizar un perfil se
elimina el campo heredado `password`, y los mappers nuevos ya no lo leen. Las
contraseñas existentes en otros documentos o copias previas no se borraron de
forma masiva: se necesita una revisión y saneamiento administrativo del servidor.

## Sugerencias y comentarios

- Una participación conjunta por cuenta y día calendario de Perú. Los likes de
  publicaciones no consumen el cupo.
- Envío atómico en Firestore; prevención local de pulsaciones simultáneas.
- Estado diario consultado en servidor al entrar, al volver a la pantalla y al
  comenzar otro día. Sin conexión no se habilita un envío sin verificar.
- Texto conservado al fallar, contador de 1000 caracteres, envío deshabilitado
  mientras procesa o al agotar el cupo, y opción de reintentar la verificación.
- Estado vacío y paginación sin duplicados ni solicitudes simultáneas.

La protección del servidor está preparada y probada en el emulador. Su
integración y publicación se describen en [firebase/README.md](firebase/README.md).

## Fuentes para revisar los textos

- [Reglamento peruano de protección de datos personales](https://www.gob.pe/institucion/anpd/normas-legales/6554453-16-2024-jus).
- [Privacidad y seguridad en Firebase](https://firebase.google.com/support/privacy).
- [Transacciones de Firestore](https://firebase.google.com/docs/firestore/manage-data/transactions).

La revisión del código y estas referencias no sustituyen la confirmación del
responsable sobre sus prácticas y el contenido legal que publicará.

## Verificación

- 5 pruebas unitarias del calendario de Perú, la medianoche y las cuentas independientes.
- 10 pruebas de reglas ejecutadas en el emulador Firestore, sin tocar producción.
- `:feature:profile:testProdDebugUnitTest`, `:app:compileProdDebugKotlin` y
  `:app:assembleProdRelease` correctos, incluyendo R8 y lint vital de release.
- Sin errores en `git diff --check`. No se instaló la app ni se ejecutó una
  validación visual de estas pantallas en el dispositivo del usuario.
