package com.devpaul.shared.ui.legal

import android.content.Intent
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.devpaul.shared.BuildConfig
import com.devpaul.core_data.util.Constant
import com.devpaul.shared.ui.components.molecules.TopBarPrincipal
import com.devpaul.shared.ui.components.organisms.BaseContentLayout

enum class LegalDocument(val title: String) {
    Terms("Términos y condiciones"),
    Privacy("Política de privacidad")
}

private data class LegalSection(val title: String, val body: String)

@Composable
fun LegalDocumentScreen(document: LegalDocument, onBack: () -> Unit) {
    val context = LocalContext.current
    BaseContentLayout(
        header = {
            TopBarPrincipal(style = 2, title = document.title, onStartIconClick = onBack)
        },
        body = {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text("InfoPerú", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Vigente desde el 1 de noviembre de 2026 · Versión del documento: ${Constant.LEGAL_DOCUMENT_VERSION}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                document.sections().forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(section.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Contacto y solicitudes", style = MaterialTheme.typography.titleMedium)
                        Text(BuildConfig.LEGAL_RESPONSIBLE, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            val email = BuildConfig.LEGAL_CONTACT_EMAIL
                            val intent = if (email.isNotBlank()) {
                                Intent(Intent.ACTION_SENDTO, "mailto:$email".toUri())
                            } else {
                                Intent(Intent.ACTION_VIEW,
                                    "https://play.google.com/store/apps/details?id=com.devpaul.infographic".toUri())
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, "No hay una aplicación disponible para abrir el contacto.", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text(BuildConfig.LEGAL_CONTACT_EMAIL.ifBlank { "Contacto del desarrollador en Google Play" })
                        }
                    }
                }
            }
        }
    )
}

private fun LegalDocument.sections(): List<LegalSection> = when (this) {
    LegalDocument.Terms -> listOf(
        LegalSection("1. Servicio y responsable",
            "InfoPerú es una aplicación informativa administrada por ${BuildConfig.LEGAL_RESPONSIBLE}. Reúne noticias, tipo de cambio, valor de la UIT y directorios de emergencia, y permite mantener un perfil y compartir sugerencias. No representa a una entidad del Estado peruano."),
        LegalSection("2. Uso de la información",
            "Las noticias y los datos proceden de fuentes externas y pueden cambiar o presentar retrasos. Consulta la fuente original y los canales oficiales antes de tomar decisiones. El contenido no constituye asesoramiento financiero, médico ni legal. Ante una emergencia, comunícate directamente con el servicio correspondiente; publicar un comentario no solicita asistencia."),
        LegalSection("3. Cuenta y seguridad",
            "Proporciona información que puedas utilizar legítimamente y protege tus credenciales. No compartas tu contraseña ni suplantes a otras personas. Para recuperar el acceso, utiliza la opción de recuperación de contraseña del inicio de sesión. Comunica los accesos no autorizados mediante los canales de contacto."),
        LegalSection("4. Sugerencias y comentarios",
            "Cada cuenta puede enviar una sugerencia o comentario por día calendario, desde las 00:00 hasta las 23:59 según la hora de Perú (America/Lima). El límite es conjunto para este espacio y no se reinicia al cerrar sesión o reinstalar la aplicación. El mensaje admite hasta 1000 caracteres. La conexión a Internet es necesaria para confirmar la publicación."),
        LegalSection("5. Participación respetuosa",
            "Publica ideas relacionadas con InfoPerú. No publiques amenazas, acoso, discriminación, contenido ilegal, publicidad repetitiva, datos personales de terceros ni información confidencial. Tu nombre, foto y mensaje pueden ser visibles para otras personas que accedan al espacio de comentarios. La administración puede restringir contenido o cuentas por incumplimientos, respetando la normativa aplicable. Puedes comunicar contenido indebido por los canales de contacto."),
        LegalSection("6. Contenido y enlaces externos",
            "Los derechos de las noticias, imágenes, marcas y publicaciones pertenecen a sus respectivos titulares. Conservas los derechos sobre tus aportes y autorizas su almacenamiento y visualización para operar el espacio de participación. Al abrir una fuente externa, se aplican sus propias condiciones y políticas."),
        LegalSection("7. Disponibilidad y cambios",
            "El servicio puede interrumpirse por mantenimiento, cambios de proveedores o problemas de conectividad. Las actualizaciones pueden ser necesarias para continuar usando la aplicación. Los cambios de estas condiciones se reflejarán en la fecha y versión de este documento. Ninguna disposición elimina los derechos que te reconoce la legislación aplicable."),
        LegalSection("8. Privacidad y consultas",
            "La Política de privacidad describe los datos tratados y los canales para solicitar su acceso, actualización o supresión. Para consultas sobre estas condiciones, utiliza el contacto indicado al final de esta pantalla.")
    )
    LegalDocument.Privacy -> listOf(
        LegalSection("1. Responsable y alcance",
            "${BuildConfig.LEGAL_RESPONSIBLE} administra InfoPerú y el tratamiento de los datos necesarios para sus funciones. Esta política se refiere a la aplicación Android identificada como com.devpaul.infographic. Las páginas externas abiertas desde la app tienen políticas propias."),
        LegalSection("2. Datos de cuenta y perfil",
            "Al registrarte facilitas nombre, apellidos, correo y credenciales de acceso. La autenticación se realiza con Firebase Authentication. Puedes añadir teléfono, fecha de nacimiento y fotografía al perfil. La app conserva identificadores de cuenta y datos del perfil localmente para mantener la sesión y mostrar tu información."),
        LegalSection("3. Fotografías y permisos",
            "La cámara se solicita cuando eliges tomar una foto. También puedes seleccionar una imagen de la galería. La imagen elegida se procesa y se envía al guardar el perfil; no se publica automáticamente el resto de tu galería. Puedes denegar o revocar el permiso de cámara en los ajustes de Android."),
        LegalSection("4. Participación y datos visibles",
            "Al enviar una sugerencia o comentario se almacenan tu identificador, nombre, apellidos, foto, mensaje y fecha de publicación. Estos datos pueden mostrarse a otros usuarios del espacio. También se registran las interacciones con publicaciones y la información necesaria para aplicar el límite diario. Evita incluir datos sensibles o de otras personas en tus mensajes."),
        LegalSection("5. Finalidades y servicios integrados",
            "Los datos permiten crear y recuperar la cuenta, mostrar y actualizar el perfil, publicar aportes, mantener interacciones y prevenir envíos repetidos. La app integra servicios de Google Firebase para autenticación, base de datos y funciones técnicas, así como Google Analytics para estadísticas de uso. Estos servicios pueden tratar identificadores de instalación, información del dispositivo, eventos de uso y datos de conexión. Los proveedores de noticias e imágenes reciben las solicitudes necesarias para cargar su contenido."),
        LegalSection("6. Proveedores y transferencias",
            "Los datos se procesan mediante proveedores de infraestructura, incluido Google Firebase, que pueden operar fuera del Perú. Abrir noticias, imágenes remotas o servicios externos implica comunicaciones con sus proveedores. Para conocer el tratamiento que realiza Google en Firebase, consulta su información de privacidad en firebase.google.com/support/privacy."),
        LegalSection("7. Conservación y protección",
            "Los datos se conservan mientras sean necesarios para las finalidades descritas, atender solicitudes y cumplir obligaciones legales. Eliminar o cerrar la app no borra automáticamente la cuenta ni los comentarios del servidor. Se aplican controles de acceso y comunicaciones protegidas; ningún sistema ofrece seguridad absoluta. No envíes contraseñas ni información sensible en comentarios o solicitudes de soporte."),
        LegalSection("8. Tus derechos y eliminación",
            "Puedes solicitar información sobre tus datos, su acceso, rectificación, cancelación o supresión y oposición al tratamiento, según corresponda. Para solicitar la eliminación de tu cuenta y sus datos, contacta al responsable e indica el correo de la cuenta y el alcance de tu solicitud. Se podrá verificar tu identidad sin pedirte la contraseña. Los datos sujetos a conservación legal se tratarán conforme a esas obligaciones. Puedes acudir a la Autoridad Nacional de Protección de Datos Personales del Perú si consideras que tus derechos no han sido atendidos."),
        LegalSection("9. Menores y actualizaciones",
            "Si eres menor de edad, utiliza el servicio con la intervención de tu representante cuando la normativa lo requiera y no publiques información sensible. Esta política puede actualizarse para reflejar cambios del servicio o de la normativa. La fecha y versión vigentes aparecen al inicio. Para ejercer tus derechos o resolver consultas, utiliza el contacto que figura a continuación.")
    )
}
