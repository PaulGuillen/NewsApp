package com.devpaul.profile.ui.profile

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.devpaul.core_data.BuildConfig
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppLanguage
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.AppearancePreference
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.profile.domain.entity.ProfileEntity
import com.devpaul.profile.domain.entity.ProfileUserEntity
import com.devpaul.profile.ui.components.ProfileActionButton
import com.devpaul.profile.ui.components.rememberProfileUiColors
import com.devpaul.profile.ui.profile.components.EditAccountDialog
import com.devpaul.profile.ui.profile.components.FeedbackDialog
import com.devpaul.profile.ui.profile.components.ProfileCardSkeleton
import com.devpaul.profile.ui.profile.components.ProfileItem
import com.devpaul.profile.ui.profile.components.ProfileSectionDivider
import com.devpaul.profile.ui.profile.components.Section
import com.devpaul.shared.domain.buildDisplayName
import com.devpaul.shared.domain.displayOrDefault
import com.devpaul.shared.ui.components.atoms.base.image.ProfileImagePicker
import com.devpaul.shared.ui.components.molecules.AppHeader
import com.devpaul.shared.ui.components.molecules.HomeBottomBar
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.BaseScreenWithState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileScreen(navController: NavHostController, onRequestLogout: () -> Unit) {
    val viewModel: ProfileViewModel = koinViewModel()
    val context = LocalContext.current
    val colors = rememberProfileUiColors()

    BaseScreenWithState(
        containerColor = colors.background,
        viewModel = viewModel,
        navController = navController,
        onUiEvent = { event, _ ->
            when (event) {
                is ProfileUiEvent.LaunchIntent -> context.startActivity(event.intent)
                is ProfileUiEvent.OpenLegal -> navController.navigate(event.route) { launchSingleTop = true }
                is ProfileUiEvent.RequestLogout -> onRequestLogout()
            }
        },
    ) { _, uiState, onIntent, _, _ ->
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, uiState.editOpen, uiState.editNotice) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME && uiState.editOpen && uiState.editNotice != null) {
                    onIntent(ProfileUiIntent.GetUserProfile)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        val profile = (uiState.profile as? ResultState.Success)?.response?.data
        if (uiState.editOpen && profile != null) {
            EditAccountDialog(
                name = profile.name,
                email = profile.email,
                saving = uiState.editSaving,
                error = uiState.editError,
                notice = uiState.editNotice,
                onDismiss = { onIntent(ProfileUiIntent.DismissEdit) },
                onSave = { name, email -> onIntent(ProfileUiIntent.SaveAccount(name, email)) },
            )
        }
        if (uiState.feedbackOpen) {
            FeedbackDialog(
                saving = uiState.feedbackSaving,
                sent = uiState.feedbackSent,
                error = uiState.feedbackError,
                onDismiss = { onIntent(ProfileUiIntent.DismissFeedback) },
                onSubmit = { rating, comment -> onIntent(ProfileUiIntent.SendFeedback(rating, comment)) },
            )
        }
        BaseContentLayout(
            containerColor = colors.background,
            isBodyScrollable = false,
            header = { ProfileHeader() },
            body = {
                ProfileContent(
                    uiState = uiState,
                    navController = navController,
                    onIntent = onIntent
                )
            },
            footer = { HomeBottomBar(navController) },
        )
    }
}

@Composable
fun ProfileHeader() {
    AppHeader(
        title = "InfoPerú",
        subtitle = AppText.get(UiTextR.string.bottom_nav_profile),
        icon = Icons.Outlined.Person,
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    navController: NavHostController,
    onIntent: (ProfileUiIntent) -> Unit
) {
    val colors = rememberProfileUiColors()
    val profileState = uiState.profile
    val context = LocalContext.current
    val selectedLanguage = AppLanguage.selected()
    val languageLabel = when (selectedLanguage.substringBefore("-")) { "en" -> AppText.get(UiTextR.string.ui_english_3d9be); "es" -> AppText.get(UiTextR.string.ui_spanish_2001c); else -> AppText.get(UiTextR.string.ui_system_c0041) }
    val appearance = AppearancePreference.observe()
    val appearanceLabel = when (appearance) { "light" -> AppText.get(UiTextR.string.ui_light_21f72); "dark" -> AppText.get(UiTextR.string.ui_dark_36c9b); else -> AppText.get(UiTextR.string.ui_system_c0041) }
    var preferenceDialog by rememberSaveable { mutableStateOf<String?>(null) }
    if (preferenceDialog != null) {
        val language = preferenceDialog == "language"
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            onDismissRequest = { preferenceDialog = null },
            title = { Text(if (language) AppText.get(UiTextR.string.ui_language_00943) else AppText.get(UiTextR.string.ui_appearance_4b819)) },
            text = {
                Column {
                    if (language) {
                        listOf("system" to AppText.get(UiTextR.string.ui_system_c0041), "es" to AppText.get(UiTextR.string.ui_spanish_2001c), "en" to AppText.get(UiTextR.string.ui_english_3d9be)).forEach { (tag, label) ->
                            Row(modifier = Modifier.fillMaxWidth().clickable {
                                preferenceDialog = null
                                AppLanguage.select(tag)
                            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedLanguage.substringBefore("-") == tag, onClick = {
                                    preferenceDialog = null
                                    AppLanguage.select(tag)
                                })
                                Text(label)
                            }
                        }
                    } else {
                        listOf("system" to AppText.get(UiTextR.string.ui_system_c0041), "light" to AppText.get(UiTextR.string.ui_light_21f72), "dark" to AppText.get(UiTextR.string.ui_dark_36c9b)).forEach { (mode, label) ->
                            Row(modifier = Modifier.fillMaxWidth().clickable {
                                AppearancePreference.set(context, mode)
                                preferenceDialog = null
                            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = appearance == mode, onClick = {
                                    AppearancePreference.set(context, mode)
                                    preferenceDialog = null
                                })
                                Text(label)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { preferenceDialog = null }) { Text(AppText.get(UiTextR.string.ui_close_4b081)) } },
        )
    }

    Column(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(AppText.get(UiTextR.string.ui_my_profile_0391b), style = MaterialTheme.typography.headlineLarge, color = colors.primaryText)
        Text(AppText.get(UiTextR.string.ui_your_account_your_preferences_and_your_peace_788c2), style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText, modifier = Modifier.padding(top = 6.dp, bottom = 24.dp))

        when (profileState) {
            is ResultState.Loading -> ProfileCardSkeleton()

            is ResultState.Error -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = profileState.message,
                        color = Color(0xFFEF4444),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = { onIntent(ProfileUiIntent.GetUserProfile) }) { Text(AppText.get(UiTextR.string.retry)) }
                }
            }

            is ResultState.Success -> {
                val user = profileState.response.data

                ProfileHero(
                    user = user,
                    textPrimary = colors.primaryText,
                    accentColor = colors.accent,
                    onEdit = { onIntent(ProfileUiIntent.OpenEdit) },
                )


            }

            ResultState.Idle, null -> ProfileCardSkeleton()
        }

        Spacer(modifier = Modifier.height(24.dp))

        Section(AppText.get(UiTextR.string.ui_preferences_02e85), colors.surface) {
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_language_00943),
                subtitle = AppText.get(UiTextR.string.ui_app_language_65937),
                value = languageLabel,
                icon = Icons.Outlined.Language,
                onClick = { preferenceDialog = "language" },
            )
            ProfileSectionDivider()
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_appearance_4b819),
                subtitle = AppText.get(UiTextR.string.ui_choose_how_infoperu_looks_a9a38),
                value = appearanceLabel,
                icon = Icons.Outlined.DarkMode,
                onClick = { preferenceDialog = "appearance" },
            )
        }

        Section(AppText.get(UiTextR.string.ui_support_e2493), colors.surface) {
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_suggestions_and_feedback_eb142),
                icon = Icons.Outlined.StarBorder,
                subtitle = AppText.get(UiTextR.string.ui_rate_your_experience_and_share_your_feedback_d5703),
                onClick = { onIntent(ProfileUiIntent.OpenFeedback) }
            )
            ProfileSectionDivider()
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_share_app_db870),
                icon = Icons.Outlined.Share,
                onClick = { onIntent(ProfileUiIntent.ShareApp) }
            )
            ProfileSectionDivider()
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_terms_and_conditions_5878e),
                icon = Icons.Outlined.Description,
                onClick = { onIntent(ProfileUiIntent.OpenTerms) }
            )
            ProfileSectionDivider()
            ProfileItem(
                title = AppText.get(UiTextR.string.ui_privacy_policy_fe7a4),
                icon = Icons.Outlined.Shield,
                onClick = { onIntent(ProfileUiIntent.OpenPrivacy) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileActionButton(
            text = AppText.get(UiTextR.string.ui_sign_out_f394d),
            icon = Icons.AutoMirrored.Filled.Logout,
            onClick = { onIntent(ProfileUiIntent.RequestLogout) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = AppText.get(UiTextR.string.ui_version_fb270) + BuildConfig.VERSION_NAME,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = colors.secondaryText,
            fontSize = 10.sp
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileHero(
    user: ProfileUserEntity,
    textPrimary: Color,
    accentColor: Color,
    onEdit: () -> Unit,
) {
    val initials = buildString {
        user.name.firstOrNull()?.let { append(it.uppercaseChar()) }
        user.lastname.firstOrNull()?.let { append(it.uppercaseChar()) }
    }.ifBlank { "?" }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!user.image.isNullOrBlank()) {
                ProfileImagePicker(defaultImageUrl = "", base64Image = user.image,
                    showDialogOnClick = false, onImageSelected = { _, _ -> },
                    modifier = Modifier.size(52.dp), isCircular = true)
            } else {
                Box(modifier = Modifier.size(52.dp).background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(initials, color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(buildDisplayName(user.name, user.lastname), color = textPrimary,
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(user.email.displayOrDefault(), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onEdit) { Text(AppText.get(UiTextR.string.ui_edit_2b5f2)) }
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
fun ProfileContentPreview() {
    InfoXPeruTheme(
        darkTheme = isSystemInDarkTheme(),
        dynamicColor = false
    ) {
        BaseContentLayout(
            isBodyScrollable = false,
            header = { ProfileHeader() },
            body = {
                ProfileContent(
                    uiState = ProfileUiState(
                        profile = ResultState.Success(
                            ProfileEntity(
                                status = 200,
                                message = "ok",
                                data = ProfileUserEntity(
                                    id = "1",
                                    uid = "uid-1",
                                    name = "Paul",
                                    lastname = "Guillen",
                                    phone = "977588535",
                                    birthdate = "20/01/1998",
                                    email = "paulguillen190@gmail.com",
                                    password = "123456",
                                )
                            )
                        )
                    ),
                    navController = rememberNavController(),
                    onIntent = {}
                )
            },
            footer = { HomeBottomBar(rememberNavController()) },
        )
    }
}
