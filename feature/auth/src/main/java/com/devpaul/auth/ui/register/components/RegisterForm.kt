package com.devpaul.auth.ui.register.components

import androidx.compose.material3.MaterialTheme

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.devpaul.auth.domain.entity.Register
import com.devpaul.auth.ui.register.RegisterFormCallbacks
import com.devpaul.auth.ui.register.RegisterFormState
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.extension.validateRegistration
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.BrandAccent
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.core_platform.theme.ProfileDarkBackground
import com.devpaul.core_platform.theme.ProfileDarkText
import com.devpaul.shared.ui.components.atoms.base.ScreenLoading
import com.devpaul.shared.ui.components.atoms.base.dialog.ErrorNotification
import com.devpaul.shared.ui.components.organisms.BaseContentLayout

@Composable
fun RegisterForm(
    navHostController: NavHostController,
    onRegister: (String, String, String) -> Unit,
    showSnackBar: (String) -> Unit,
    registerState: ResultState<Register>?,
    onSuccess: () -> Unit,
    onError: () -> Unit,
) {
    val context = LocalContext.current

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var showErrorDialog by remember { mutableStateOf(false) }
    LaunchedEffect(registerState) {
        when (registerState) {
            is ResultState.Error -> showErrorDialog = true
            is ResultState.Success -> {
                onSuccess()
            }
            else -> {
                showErrorDialog = false
            }
        }
    }

    fun validateAndRegister() {
        if (registerState is ResultState.Loading) return
        val validationResult = validateRegistration(
            context = context,
            name = name,
            email = email,
            password = password,
        )
        if (validationResult != null) {
            showSnackBar(validationResult)
        } else {
            onRegister(name.trim(), email.trim(), password)
        }
    }

    val state = RegisterFormState(
        name = name,
        email = email,
        password = password,
        passwordVisible = passwordVisible,
    )

    val callbacks = RegisterFormCallbacks(
        onNameChange = { name = it },
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
    )

    BaseContentLayout(
        containerColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4),
        isBodyScrollable = true,
        body = {
            RegisterBody(
                state = state,
                callbacks = callbacks,
                validateAndRegister = ::validateAndRegister,
                onBack = { navHostController.popBackStack() },
                loading = registerState is ResultState.Loading,
            )
        },
        footer = {
            RegisterFooter(
                navHostController = navHostController,
            )
        }
    )

    if (registerState is ResultState.Loading) {
        ScreenLoading()
    }

    if (registerState is ResultState.Error && showErrorDialog) {
        ErrorNotification(
            visible = true,
            titleHeader = "Oops!",
            title = AppText.get(UiTextR.string.ui_sign_up_error_b0c24),
            message = registerState.message,
            primaryButtonText = AppText.get(UiTextR.string.retry),
            onPrimaryClick = {
                showErrorDialog = false
                onError()
            },
            onDismiss = {
                showErrorDialog = false
            },
            showDismissIcon = true
        )
    }
}

@Composable
fun RegisterBody(
    state: RegisterFormState,
    callbacks: RegisterFormCallbacks,
    validateAndRegister: () -> Unit,
    onBack: () -> Unit = {},
    loading: Boolean = false,
) {
    val dark = isSystemInDarkTheme()
    val accent = if (dark) BrandAccent else Color(0xFFD8432E)
    val title = if (dark) ProfileDarkText else Color(0xFF1F1F1F)
    val muted = if (dark) Color(0xFFB9C6D8) else Color(0xFF5F6368)
    Box(modifier = Modifier.fillMaxWidth().clipToBounds(), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier.size(256.dp).offset(x = (-150).dp, y = (-80).dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.09f), Color.Transparent))),
        )
        Box(
            modifier = Modifier.size(224.dp).align(Alignment.BottomEnd).offset(x = 80.dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.18f), Color.Transparent))),
        )
        Column(modifier = Modifier.widthIn(max = 448.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp)) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(20.dp), tint = muted)
                Spacer(Modifier.size(6.dp))
                Text(text = AppText.get(UiTextR.string.ui_back_84a71), color = muted, fontSize = 15.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text(text = AppText.get(UiTextR.string.ui_create_account_97733), fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp, color = title)
            Spacer(Modifier.height(10.dp))
            Text(
                text = AppText.get(UiTextR.string.ui_sign_up_to_access_the_latest_financial_a4099),
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = muted,
            )
            Spacer(Modifier.height(28.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (dark) ProfileDarkBackground else Color.White,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 0.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, if (dark) Color(0xFF3C4B5F) else Color(0xFFE2E4E8).copy(alpha = 0.6f)),
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = AppText.get(UiTextR.string.ui_sign_up_to_stay_informed_about_changes_35184),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = muted,
                        modifier = Modifier.padding(bottom = 20.dp),
                    )
                    RegisterFormFields(state = state, callbacks = callbacks, enabled = !loading, onSubmit = validateAndRegister)
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = validateAndRegister,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (dark) Color(0xFF083A44) else accent,
                    contentColor = if (dark) BrandAccent else Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
            ) {
                Text(text = AppText.get(UiTextR.string.register_button), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun RegisterFooter(navHostController: NavHostController) {
    val dark = isSystemInDarkTheme()
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4)),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.align(Alignment.BottomEnd).size(144.dp).offset(x = 40.dp, y = (-40).dp)
            .background((if (dark) BrandAccent else Color(0xFFD8432E)).copy(alpha = 0.15f), CircleShape))
        Row(
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(text = AppText.get(UiTextR.string.register_screen_already_have_account), fontSize = 14.sp, color = if (dark) Color(0xFFB9C6D8) else Color(0xFF5F6368))
            TextButton(onClick = {
                navHostController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }) {
                Text(text = AppText.get(UiTextR.string.login_button), color = if (dark) BrandAccent else Color(0xFFD8432E), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

@Preview(name = "Crear Cuenta - Claro", showBackground = true)
@Preview(name = "Crear Cuenta - Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegisterFormPreview() {
    InfoXPeruTheme(darkTheme = isSystemInDarkTheme(), dynamicColor = false) {
        RegisterForm(
            navHostController = rememberNavController(),
            onRegister = { _, _, _ -> },
            showSnackBar = {},
            registerState = ResultState.Idle,
            onSuccess = {},
            onError = {},
        )
    }
}
