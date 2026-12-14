package com.devpaul.auth.ui.register.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devpaul.auth.ui.register.RegisterFormCallbacks
import com.devpaul.auth.ui.register.RegisterFormState
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.BrandAccent
import com.devpaul.core_platform.theme.ProfileDarkText

@Composable
fun RegisterFormFields(
    state: RegisterFormState,
    callbacks: RegisterFormCallbacks,
    enabled: Boolean = true,
    onSubmit: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        RegisterField(
            value = state.name,
            onValueChange = callbacks.onNameChange,
            placeholder = AppText.get(UiTextR.string.register_screen_name),
            icon = Icons.Outlined.Person,
            enabled = enabled,
        )
        RegisterField(
            value = state.email,
            onValueChange = callbacks.onEmailChange,
            placeholder = AppText.get(UiTextR.string.register_screen_email),
            icon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            enabled = enabled,
        )
        RegisterField(
            value = state.password,
            onValueChange = callbacks.onPasswordChange,
            placeholder = AppText.get(UiTextR.string.register_screen_password),
            icon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Password,
            passwordVisible = state.passwordVisible,
            onVisibilityClick = callbacks.onPasswordVisibilityChange,
            enabled = enabled,
            onSubmit = onSubmit,
        )
    }
}

@Composable
private fun RegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    passwordVisible: Boolean = false,
    onVisibilityClick: () -> Unit = {},
    enabled: Boolean = true,
    onSubmit: () -> Unit = {},
) {
    val dark = isSystemInDarkTheme()
    val accent = if (dark) BrandAccent else Color(0xFFD8432E)
    val muted = if (dark) Color(0xFFB9C6D8) else Color(0xFF5F6368)
    val isPassword = keyboardType == KeyboardType.Password
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = placeholder },
        singleLine = true,
        textStyle = TextStyle(fontSize = 15.sp, color = if (dark) ProfileDarkText else Color(0xFF1F1F1F)),
        cursorBrush = SolidColor(accent),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = if (isPassword) ImeAction.Done else ImeAction.Next),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        decorationBox = { innerField ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(if (dark) Color(0xFF111C26) else Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, if (focused) accent else if (dark) Color(0xFF3C4B5F) else Color(0xFFE2E4E8), RoundedCornerShape(16.dp))
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = muted)
                Box(modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 16.dp)) {
                    if (value.isEmpty()) Text(text = placeholder, fontSize = 15.sp, color = muted.copy(alpha = 0.8f))
                    innerField()
                }
                if (isPassword) IconButton(onClick = onVisibilityClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = if (passwordVisible) AppText.get(UiTextR.string.ui_hide_password_a0e89) else AppText.get(UiTextR.string.ui_show_password_3d04b),
                        modifier = Modifier.size(20.dp),
                        tint = muted,
                    )
                }
            }
        },
    )
}
