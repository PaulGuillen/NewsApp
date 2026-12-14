# Límite diario de Sugerencias de InfoPerú

La app escribe el documento `comments/{uid}_{día}` en una transacción. El día es
el número de días transcurridos desde 1970 en `America/Lima` (UTC−05:00).
La identidad procede de Firebase Authentication y el texto admite 1–1000 caracteres.
Reinstalar o usar otro dispositivo no crea un segundo documento del mismo día.

`comments.rules` valida también el día con la hora del servidor, el autor, la
longitud y el timestamp. Impide modificar o eliminar el comentario desde clientes
para evitar borrar y volver a publicar. Los likes de las publicaciones (`posts`)
no se modifican con estas reglas.

## Integración en producción pendiente

No se han cambiado las reglas de la base de datos publicada. Antes de lanzar:

1. Exportar y revisar las reglas actuales de Firebase.
2. Integrar las funciones y el bloque `match /comments/{commentId}` de
   `comments.rules` en ellas, conservando las reglas del resto de colecciones.
   Evitar funciones duplicadas al integrar.
3. Eliminar autorizaciones superpuestas que permitan crear, actualizar o borrar
   comentarios sin estas condiciones; en Firestore basta un `allow` verdadero
   para autorizar una operación.
4. Publicar las reglas integradas en el proyecto correcto. El archivo de ejemplo
   aislado deniega el acceso a las demás colecciones: no debe reemplazar por sí
   solo las reglas de toda la aplicación.
5. Coordinar el cambio a las 00:00 de Perú, o migrar previamente los comentarios
   del día al identificador determinista. Las publicaciones históricas con IDs
   aleatorios se siguen leyendo, pero no consumen automáticamente la nueva cuota.
   Los clientes antiguos que publican IDs aleatorios dejarán de poder publicar
   con las reglas nuevas y deberán actualizarse.

El cliente oficial evita duplicados mediante transacciones. La protección frente
a clientes modificados y relojes manipulados requiere las reglas publicadas.
Si se retira un comentario por moderación, conservar su documento como registro
sin contenido visible, o mantener una cuota separada: borrarlo físicamente desde
un backend administrativo permite reutilizar su identificador ese mismo día.

## Pruebas locales

Los tests usan únicamente el emulador de Firestore y un proyecto `demo-infoperu`;
no requieren credenciales ni paquetes de Node adicionales. Requieren Node con
soporte de `fetch`, Java y Firebase CLI o el JAR del emulador.

Desde la raíz del proyecto:

```powershell
firebase emulators:exec --project demo-infoperu --config firebase/firebase.json --only firestore "node --test firebase/comments.rules.test.mjs"
```

También se puede iniciar el JAR con `--host 127.0.0.1 --port 8088
--project_id demo-infoperu --rules firebase/comments.rules` y ejecutar el test con
`node --test firebase/comments.rules.test.mjs`.

Se verifican envíos repetidos y simultáneos, cuotas independientes por cuenta,
suplantación, sesión ausente, cambio del día del cliente, tamaño del mensaje,
timestamp manipulado y borrado para reiniciar el límite.


## Private profile feedback

The profile dialog writes `user_feedback/{uid}` with `userId`, an integer `rating`
from 1 to 5, an optional `comment` of up to 1000 characters, and the server
`updatedAt` timestamp. A later submission replaces that account's previous rating.
The UID comes from Firebase Authentication, not form input. This collection is
separate from legacy daily public comments, which remain unchanged.

Merge the `match /user_feedback/{userId}` block from `comments.rules` into the
production rules before using the dialog against production. Preserve existing
rules for users and other collections. No rules are deployed by this change.
Only the owner may read or write their document; administrative review requires
Firebase Console or a trusted backend. Check for broader wildcard grants in the
production rules, since Firestore grants from matching rules are additive.

Run both comment and feedback rules tests with the local emulator:
`firebase emulators:exec --only firestore --project demo-infoperu "node --test comments.rules.test.mjs"`
