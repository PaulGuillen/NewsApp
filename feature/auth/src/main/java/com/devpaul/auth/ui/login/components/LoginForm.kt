package com.devpaul.auth.ui.login.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.devpaul.auth.R as AuthR
import com.devpaul.auth.ui.components.rememberAuthUiColors
import com.devpaul.auth.ui.login.LoginUIState
import com.devpaul.auth.ui.login.LoginUiIntent
import com.devpaul.auth.ui.login.googleIdToken
import com.devpaul.core_data.BuildConfig
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.R
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.extension.validateStartSession
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.BrandAccent
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.core_platform.theme.ProfileDarkBackground
import com.devpaul.core_platform.theme.ProfileDarkText
import com.devpaul.shared.ui.components.atoms.base.ScreenLoading
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.DialogCard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val LoginFont = FontFamily(Font(AuthR.font.plus_jakarta_sans))

@Composable
fun LoginForm(
    navHostController: NavHostController,
    onLogin: (String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    showSnackBar: (String) -> Unit,
    onIntent: (LoginUiIntent) -> Unit,
    uiState: LoginUIState?,
) {
    val context = LocalContext.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var choosingGoogleAccount by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()


    fun validateLogin() {
        val validationResult = validateStartSession(context, email, password)
        if (validationResult != null) {
            showSnackBar(validationResult)
        } else {
            onLogin(email, password)
        }
    }

    fun openRecoveryPassword() {
        navHostController.navigate(Screen.ForgotPassword.route) { launchSingleTop = true }
    }

    BaseContentLayout(
        containerColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4),
        isBodyScrollable = true,
        body = {
            LoginBody(
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                passwordVisible = passwordVisible,
                onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
                onLoginClick = ::validateLogin,
                onForgotPasswordClick = ::openRecoveryPassword,
                busy = choosingGoogleAccount || uiState?.loginStatus is ResultState.Loading,
                onGoogleClick = {
                    if (!choosingGoogleAccount && uiState?.loginStatus !is ResultState.Loading) {
                        choosingGoogleAccount = true
                        scope.launch {
                            try {
                                val resourceId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                                if (resourceId == 0) {
                                    showSnackBar(AppText.get(UiTextR.string.ui_update_google_services_json_from_firebase_to_9e2a1))
                                } else {
                                    val token = googleIdToken(context = context, webClientId = context.getString(resourceId))
                                    onIntent(LoginUiIntent.GoogleToken(token))
                                }
                            } catch (_: GetCredentialCancellationException) {
                                // Dismissing the account picker leaves the form available.
                            } catch (_: NoCredentialException) {
                                showSnackBar(AppText.get(UiTextR.string.ui_no_google_account_was_found_add_one_a1f95))
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                showSnackBar(AppText.get(UiTextR.string.ui_could_not_open_google_check_your_connection_c3226))
                            } finally {
                                choosingGoogleAccount = false
                            }
                        }
                    }
                },
            )
        },
        footer = {
            LoginFooter(
                navHostController = navHostController
            )
        },
    )

    when (val status = uiState?.loginStatus) {
        is ResultState.Loading -> ScreenLoading()
        is ResultState.Error -> {
            DialogCard(
                message = status.message,
                onDismiss = {
                    onIntent(LoginUiIntent.DismissDialog)
                }
            )
        }

        else -> Unit
    }

    when (uiState?.recoveryPasswordStatus) {
        is ResultState.Loading -> ScreenLoading()
        else -> Unit
    }
}

@Composable
fun LoginBody(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: () -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleClick: () -> Unit = {},
    busy: Boolean = false,
) {
    val dark = isSystemInDarkTheme()
    val coral = if (dark) BrandAccent else Color(0xFFD8432E)
    val background = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4)
    val surface = if (dark) ProfileDarkBackground else Color.White
    val title = if (dark) ProfileDarkText else Color(0xFF1E1E1E)
    val muted = if (dark) Color(0xFFB9C6D8) else Color(0xFF6B7280)
    val border = if (dark) BrandAccent.copy(alpha = 0.3f) else Color(0xFFF3E6E3)
    Box(modifier = Modifier.fillMaxWidth().background(background), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 430.dp).fillMaxWidth().padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(160.dp).background(if (dark) Color(0xFF052A2E) else Color(0xFFFBEAE6).copy(alpha = 0.7f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(AuthR.drawable.ic_stitch_login),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(128.dp),
                )
                Text(
                        fontFamily = LoginFont,
                    text = "InfoPer\u00fa",
                    modifier = Modifier.offset(x = 12.dp, y = 24.dp),
                    fontSize = 6.sp,
                    lineHeight = 8.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = surface,
                tonalElevation = 0.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, border),
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(
                        fontFamily = LoginFont,
                        text = AppText.get(UiTextR.string.ui_welcome_to_infoperu_d636f),
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 24.sp,
                        letterSpacing = (-0.6).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = title,
                    )
                    Text(
                        fontFamily = LoginFont,
                        text = AppText.get(UiTextR.string.ui_sign_in_with_your_credentials_d146a),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 24.dp),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = muted,
                    )

                    LoginField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = AppText.get(UiTextR.string.register_screen_email),
                        placeholder = AppText.get(UiTextR.string.ui_example_email_com_9c083),
                        isEmail = true,
                    )
                    Spacer(Modifier.height(16.dp))
                    LoginField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = AppText.get(UiTextR.string.register_screen_password),
                        placeholder = AppText.get(UiTextR.string.ui_enter_your_password_feb21),
                        isEmail = false,
                        passwordVisible = passwordVisible,
                        onVisibilityClick = onPasswordVisibilityChange,
                        onDone = onLoginClick,
                    )
                    TextButton(modifier = Modifier.align(Alignment.End).padding(top = 4.dp, bottom = 8.dp), onClick = onForgotPasswordClick) {
                        Text(fontFamily = LoginFont, text = AppText.get(UiTextR.string.ui_forgot_your_password_0a6a3), color = coral, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onLoginClick,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dark) Color(0xFF083A44) else Color(0xFFD8432E),
                            contentColor = if (dark) BrandAccent else Color.White,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    ) {
                        Text(fontFamily = LoginFont, text = stringResource(R.string.login_button), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = if (dark) Color(0xFF3C4B5F) else Color(0xFFE5E7EB))
                        Text(fontFamily = LoginFont, text = AppText.get(UiTextR.string.ui_or_with_your_email_03ccd), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = if (dark) Color(0xFF3C4B5F) else Color(0xFFE5E7EB))
                    }                    OutlinedButton(
                        onClick = onGoogleClick,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (dark) Color(0xFF3C4B5F) else Color(0xFFD1D5DB)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = title),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Image(painter = painterResource(AuthR.drawable.ic_google_sign_in), contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(12.dp))
                        Text(fontFamily = LoginFont, text = if (busy) AppText.get(UiTextR.string.ui_connecting_4c541) else AppText.get(UiTextR.string.ui_continue_with_google_4943a), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }

                }
            }
            Text(
                        fontFamily = LoginFont,
                text = AppText.get(UiTextR.string.ui_version_fb270) + BuildConfig.VERSION_NAME,
                modifier = Modifier.padding(top = 24.dp),
                color = muted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isEmail: Boolean,
    passwordVisible: Boolean = false,
    onVisibilityClick: () -> Unit = {},
    onDone: () -> Unit = {},
) {
    val dark = isSystemInDarkTheme()
    val coral = if (dark) BrandAccent else Color(0xFFD8432E)
    val textColor = if (dark) ProfileDarkText else Color(0xFF1E1E1E)
    Text(
        text = label,
        fontFamily = LoginFont,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isEmail) coral else if (dark) Color(0xFFB9C6D8) else Color(0xFF4B5563),
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(fontFamily = LoginFont, fontSize = 14.sp, color = textColor),
        singleLine = true,
        cursorBrush = SolidColor(coral),
        visualTransformation = if (isEmail || passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isEmail) KeyboardType.Email else KeyboardType.Password,
            imeAction = if (isEmail) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        decorationBox = { innerField ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(if (dark) ProfileDarkBackground else if (isEmail) Color.White else Color(0xFFFCFCFD), RoundedCornerShape(12.dp))
                    .border(if (isEmail) 2.dp else 1.dp, if (isEmail) coral else if (dark) Color(0xFF3C4B5F) else Color(0xFFD1D5DB), RoundedCornerShape(12.dp))
                    .padding(start = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isEmail) Icons.Default.Email else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isEmail) coral else Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp),
                )
                Box(modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 14.dp)) {
                    if (value.isEmpty()) Text(text = placeholder, fontFamily = LoginFont, fontSize = 14.sp, color = Color(0xFF9CA3AF))
                    innerField()
                }
                if (!isEmail) IconButton(onClick = onVisibilityClick, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) AppText.get(UiTextR.string.ui_hide_password_a0e89) else AppText.get(UiTextR.string.ui_show_password_3d04b),
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
    )
}

@Composable
fun LoginFooter(
    navHostController: NavHostController
) {
    val colors = rememberAuthUiColors()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4))
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                        fontFamily = LoginFont,
                text = stringResource(id = R.string.not_have_account),
                color = colors.body,
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = {
                if (navHostController.currentDestination?.route != Screen.Register.route) {
                    navHostController.navigate(Screen.Register.route) {
                        launchSingleTop = true
                    }
                }
            }) {
                Text(
                        fontFamily = LoginFont,
                    modifier = Modifier.offset(x = (-4).dp),
                    text = stringResource(id = R.string.register),
                    color = colors.link,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Preview(
    name = "Login Form - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Login Form - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun BaseContentLayoutPreview() {
    InfoXPeruTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme(), dynamicColor = false) {
        BaseContentLayout(
        containerColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFFDF6F4),
            header = {},
            body = {
                LoginBody(
                    email = "",
                    onEmailChange = {},
                    password = "",
                    onPasswordChange = {},
                    passwordVisible = false,
                    onPasswordVisibilityChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                )
            },
            footer = {
                LoginFooter(navHostController = rememberNavController())
            }
        )
    }
}
