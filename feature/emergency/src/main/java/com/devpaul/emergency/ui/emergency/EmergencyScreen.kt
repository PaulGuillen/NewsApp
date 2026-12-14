package com.devpaul.emergency.ui.emergency

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.emergency.ui.emergency.components.CriticalServiceItem
import com.devpaul.emergency.ui.emergency.components.SmallServiceCard
import com.devpaul.shared.ui.components.molecules.AppHeader
import com.devpaul.shared.ui.components.molecules.HomeBottomBar
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.BaseScreenWithState
import org.koin.androidx.compose.koinViewModel

@Composable
fun EmergencyScreen(
    navHostController: NavHostController
) {

    val viewModel: EmergencyViewModel = koinViewModel()
    val ctx = LocalContext.current

    BaseScreenWithState(
        viewModel = viewModel,
        navController = navHostController,
        onUiEvent = { event, _ ->
            when (event) {
                is EmergencyUiEvent.CallNumber -> {
                    try {
                        val intent =
                            Intent(Intent.ACTION_DIAL, "tel:${event.number}".toUri()).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        ctx.startActivity(intent)
                    } catch (_: Exception) { /* ignore */
                    }
                }

                is EmergencyUiEvent.NavigateToDetails -> {
                    // Ajusta la ruta según tu navegación real
                    navHostController.navigate("emergency_detail/${event.type}")
                }
            }
        }
    ) { _, _, onIntent, _, _ ->
        BaseContentLayout(
            isBodyScrollable = true,
            header = {
                EmergencyHeader()
            },
            body = {
                EmergencyBody(
                    onIntent = onIntent,
                )
            },
            footer = {
                HomeBottomBar(navHostController)
            },
        )
    }
}

@Composable
fun EmergencyHeader() {
    AppHeader(
        title = AppText.get(UiTextR.string.ui_emergencies_d6e10),
        subtitle = AppText.get(UiTextR.string.ui_help_and_assistance_directory_cb591),
        icon = Icons.Default.LocalHospital,
    )
}

@Composable
fun EmergencyBody(
    onIntent: (EmergencyUiIntent) -> Unit,
) {

    // Ahora los efectos (dial, navegación) los emite el ViewModel como UiEvent
    // y se manejan en `onUiEvent` pasado a `BaseScreenWithState`.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        Spacer(modifier = Modifier.height(12.dp))

        SectionTitle(AppText.get(UiTextR.string.ui_critical_services_8d46a), badge = AppText.get(UiTextR.string.ui_national_e3237))

        Spacer(modifier = Modifier.height(16.dp))

        CriticalServiceItem(
            title = AppText.get(UiTextR.string.ui_national_police_0f9a0),
            number = "105",
            numberColor = Color(0xFF2563EB),
            iconBackgroundColor = if (isSystemInDarkTheme())
                Color(0xFF1E3A8A)
            else
                Color(0xFFE0ECFF),
            iconTint = Color(0xFF2563EB),
            onClick = { onIntent(EmergencyUiIntent.CallNumber("105")) }
        )

        CriticalServiceItem(
            title = AppText.get(UiTextR.string.ui_firefighters_30b23),
            number = "116",
            numberColor = Color(0xFFDC2626),
            iconBackgroundColor = if (isSystemInDarkTheme())
                Color(0xFF3F1D1D)
            else
                Color(0xFFFDE2E2),
            iconTint = Color(0xFFDC2626),
            onClick = { onIntent(EmergencyUiIntent.CallNumber("116")) }
        )
        CriticalServiceItem(
            title = "SAMU (Minsa)",
            number = "106",
            numberColor = Color(0xFF16A34A),
            iconBackgroundColor = if (isSystemInDarkTheme())
                Color(0xFF0F3D2E)
            else
                Color(0xFFD2F5D4),
            iconTint = Color(0xFF16A34A),
            onClick = { onIntent(EmergencyUiIntent.CallNumber("106")) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle(AppText.get(UiTextR.string.ui_other_services_f3b07))

        Spacer(modifier = Modifier.height(16.dp))

        OtherServicesGrid(onIntent = onIntent)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SectionTitle(title: String, badge: String? = null) {

    Row(verticalAlignment = Alignment.CenterVertically) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        badge?.let {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun OtherServicesGrid(onIntent: (EmergencyUiIntent) -> Unit) {

    Column {

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SmallServiceCard(
                title = AppText.get(UiTextR.string.ui_helpline_100_3907f),
                subtitle = AppText.get(UiTextR.string.ui_domestic_and_sexual_violence_9aee5),
                icon = Icons.Default.Female,
                iconTint = Color(0xFFE91E63),
                iconBackground = Color(0xFFFCE4EC),
                modifier = Modifier.weight(1f),
                index = 0,
                onClick = { onIntent(EmergencyUiIntent.CallNumber("100")) }
            )

            SmallServiceCard(
                title = "Indeci",
                subtitle = AppText.get(UiTextR.string.ui_national_civil_defense_4660a),
                icon = Icons.Default.Warning,
                iconTint = Color(0xFFF57C00),
                iconBackground = Color(0xFFFFF3E0),
                modifier = Modifier.weight(1f),
                index = 1,
                onClick = { onIntent(EmergencyUiIntent.CallNumber("116")) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SmallServiceCard(
                title = "EsSalud",
                subtitle = AppText.get(UiTextR.string.ui_appointments_and_medical_emergencies_c3245),
                icon = Icons.Default.LocalHospital,
                iconTint = Color(0xFF1976D2),
                iconBackground = Color(0xFFE3F2FD),
                modifier = Modifier.weight(1f),
                index = 2,
                onClick = { onIntent(EmergencyUiIntent.CallNumber("113")) }
            )

            SmallServiceCard(
                title = AppText.get(UiTextR.string.ui_red_cross_7a1f8),
                subtitle = AppText.get(UiTextR.string.ui_rescue_and_medical_assistance_ff096),
                icon = Icons.Default.Favorite,
                iconTint = Color(0xFFD32F2F),
                iconBackground = Color(0xFFFFEBEE),
                modifier = Modifier.weight(1f),
                index = 3,
                onClick = { onIntent(EmergencyUiIntent.CallNumber("123")) }
            )
        }
    }
}

@Preview(
    name = "Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun EmergencyPreview() {
    InfoXPeruTheme(
        darkTheme = isSystemInDarkTheme(),
        dynamicColor = false
    ) {
        BaseContentLayout(
            isBodyScrollable = false,
            body = {
                EmergencyBody(
                    onIntent = {},
                )
            },
            footer = {
                HomeBottomBar(rememberNavController())
            },
        )
    }
}
