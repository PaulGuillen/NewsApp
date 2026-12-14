package com.devpaul.shared.ui.components.atoms.base.textfield

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.MaterialTheme as Material2Theme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.vanpra.composematerialdialogs.MaterialDialog
import com.vanpra.composematerialdialogs.datetime.date.DatePickerDefaults
import com.vanpra.composematerialdialogs.datetime.date.datepicker
import com.vanpra.composematerialdialogs.rememberMaterialDialogState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

@Composable
fun DateTextField(
    @StringRes labelRes: Int,
    value: String,
    onDateSelected: (String) -> Unit,
    enabled: Boolean = true,
    tooltipMessage: String = "",
    tooltipDuration: Long = 3000L,
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val date = remember { mutableStateOf(LocalDate.now()) }
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.primary
    val dialogBackground = scheme.surface
    val dialogText = scheme.onSurface
    val buttonColor = scheme.primary

    val dialogState = rememberMaterialDialogState()
    var showTooltip by remember { mutableStateOf(false) }

    LaunchedEffect(showTooltip) {
        if (showTooltip) {
            delay(tooltipDuration)
            showTooltip = false
        }
    }

    Material2Theme(
        colors = Material2Theme.colors.copy(
            primary = scheme.primary,
            primaryVariant = scheme.primary,
            secondary = scheme.secondary,
            secondaryVariant = scheme.secondary,
            background = scheme.background,
            surface = scheme.surface,
            error = scheme.error,
            onPrimary = scheme.onPrimary,
            onSecondary = scheme.onSecondary,
            onBackground = scheme.onBackground,
            onSurface = scheme.onSurface,
            onError = scheme.onError,
            isLight = scheme.surface.luminance() > 0.5f
        )
    ) {
        MaterialDialog(
            dialogState = dialogState,
            backgroundColor = dialogBackground,
            buttons = {
                positiveButton(text = "OK", textStyle = TextStyle(color = buttonColor))
                negativeButton(text = AppText.get(UiTextR.string.ui_cancel_c111e), textStyle = TextStyle(color = buttonColor))
            }
        ) {
            datepicker(
                initialDate = date.value,
                title = AppText.get(UiTextR.string.ui_select_a_date_cd996),
                colors = DatePickerDefaults.colors(
                    headerBackgroundColor = accent,
                    dateActiveBackgroundColor = accent,
                    dateActiveTextColor = scheme.onPrimary,
                    dateInactiveBackgroundColor = dialogBackground,
                    dateInactiveTextColor = dialogText,
                    calendarHeaderTextColor = dialogText,
                    headerTextColor = scheme.onPrimary,
                ),
                allowedDateValidator = { it.year <= LocalDate.now().year }
            ) {
                date.value = it
                onDateSelected(it.format(formatter))
            }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = showTooltip,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = tween(800)
            ) + fadeIn(tween(800)),
            exit = slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(600)
            ) + fadeOut(animationSpec = tween(600)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-8).dp, y = (-36).dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF333333), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = tooltipMessage,
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedTextField(
            value = value,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        showTooltip = true
                    }
                },
            label = { Text(stringResource(id = labelRes)) },
            leadingIcon = {
                Icon(
                    modifier = Modifier.clickable {
                        dialogState.show()
                    },
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = accent
                )
            },
            enabled = enabled,
            readOnly = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            colors = profileFieldColors()
        )
    }
}
