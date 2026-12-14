package com.devpaul.auth.ui.forgotpassword


import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.BrandAccent
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.core_platform.theme.ProfileDarkBackground
import com.devpaul.core_platform.theme.ProfileDarkText
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.BaseScreenWithState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ForgotPasswordScreen(navHostController: NavHostController) {
    val viewModel: ForgotPasswordViewModel = koinViewModel()
    val dark = isSystemInDarkTheme()
    BaseScreenWithState(
        viewModel = viewModel,
        navController = navHostController,
        containerColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4),
    ) { _, state, onIntent, _, _ ->
        ForgotPasswordContent(
            state = state,
            onIntent = onIntent,
            onBack = { navHostController.popBackStack() },
            onLogin = {
                navHostController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
}

@Composable
fun ForgotPasswordContent(
    state: ForgotPasswordUiState,
    onIntent: (ForgotPasswordUiIntent) -> Unit,
    onBack: () -> Unit,
    onLogin: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val accent = if (dark) BrandAccent else Color(0xFFF04B3A)
    val title = if (dark) ProfileDarkText else Color(0xFF1F1F1F)
    val muted = if (dark) Color(0xFFB9C6D8) else Color(0xFF4B5056)
    val border = if (dark) Color(0xFF3C4B5F) else Color(0xFFE2E4E8)
    val background = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4)
    BaseContentLayout(
        containerColor = background,
        header = {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
                TextButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(20.dp), tint = muted)
                    Spacer(Modifier.size(8.dp))
                    Text(text = AppText.get(UiTextR.string.ui_back_84a71), color = muted, fontSize = 15.sp)
                }
            }
        },
        body = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Box(modifier = Modifier.size(256.dp).align(Alignment.TopEnd).offset(x = 80.dp, y = (-80).dp)
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.1f), Color.Transparent))))
                Column(
                    modifier = Modifier.widthIn(max = 430.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier.size(64.dp).background(if (dark) Color(0xFF052A2E) else Color(0xFFFFDAD4), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(imageVector = Icons.Outlined.LockReset, contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = AppText.get(UiTextR.string.ui_forgot_your_password_9f1e2),
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = title,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = AppText.get(UiTextR.string.ui_enter_your_registered_email_and_we_will_fd16e),
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(32.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (dark) ProfileDarkBackground else Color.White,
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 0.dp,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, border),
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(text = AppText.get(UiTextR.string.ui_email_address_59a16), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = title)
                            OutlinedTextField(
                                value = state.email,
                                onValueChange = { onIntent(ForgotPasswordUiIntent.EmailChanged(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.loading,
                                singleLine = true,
                                isError = state.emailError != null,
                                placeholder = { Text(text = AppText.get(UiTextR.string.ui_example_email_com_9c083), fontSize = 15.sp, color = muted) },
                                leadingIcon = { Icon(imageVector = Icons.Outlined.Email, contentDescription = null) },
                                shape = RoundedCornerShape(8.dp),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = title),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accent,
                                    unfocusedBorderColor = border,
                                    cursorColor = accent,
                                    focusedLeadingIconColor = accent,
                                    unfocusedLeadingIconColor = muted,
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { onIntent(ForgotPasswordUiIntent.Submit) }),
                            )
                            state.emailError?.let { Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                            Button(
                                onClick = { onIntent(ForgotPasswordUiIntent.Submit) },
                                enabled = !state.loading && !state.sent,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (dark) Color(0xFF083A44) else accent,
                                    contentColor = if (dark) BrandAccent else Color.White,
                                ),
                            ) {
                                if (state.loading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = if (dark) BrandAccent else Color.White, strokeWidth = 2.dp)
                                else Text(text = if (state.sent) AppText.get(UiTextR.string.ui_instructions_sent_81581) else AppText.get(UiTextR.string.ui_send_instructions_9df59), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                            state.message?.let {
                                Text(text = it, color = if (state.sent) muted else MaterialTheme.colorScheme.error, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = AppText.get(UiTextR.string.ui_remember_your_password_ae665), color = muted, fontSize = 13.sp)
                TextButton(onClick = onLogin) {
                    Text(text = AppText.get(UiTextR.string.login_button), color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
    )
}

@Preview(name = "Recuperar - Claro", showBackground = true)
@Preview(name = "Recuperar - Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ForgotPasswordPreview() {
    InfoXPeruTheme(darkTheme = isSystemInDarkTheme(), dynamicColor = false) {
        ForgotPasswordContent(state = ForgotPasswordUiState(), onIntent = {}, onBack = {}, onLogin = {})
    }
}
