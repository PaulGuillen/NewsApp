package com.devpaul.infographic

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppLocalization
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.AppearancePreference
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.infographic.ui.ForceUpdateScreen
import com.devpaul.infographic.ui.openPlayStore
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class UpdateState {
    data object Loading : UpdateState()
    data object Required : UpdateState()
    data object NotRequired : UpdateState()
}

class MainActivity : AppCompatActivity() {

    private lateinit var appUpdateManager: AppUpdateManager

    private val immediateUpdateOptions =
        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()

    private var updateState by mutableStateOf<UpdateState>(UpdateState.Loading)

    private val updatePreferences by lazy {
        getSharedPreferences("mandatory_update", MODE_PRIVATE)
    }

    private val installedVersionCode by lazy {
        PackageInfoCompat.getLongVersionCode(
            packageManager.getPackageInfo(packageName, 0)
        )
    }

    private var validationJob: Job? = null
    private var updateFlowStarted = false

    private val immediateUpdateLauncher =
        registerForActivityResult(StartIntentSenderForResult()) { result ->
            updateFlowStarted = false
            if (result.resultCode != RESULT_OK) {
                showForceUpdateMandatoryMessageAndClose()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appUpdateManager = AppUpdateManagerFactory.create(this)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            enableEdgeToEdge()
        }

        if (isUpdateRequiredForInstalledVersion()) {
            updateState = UpdateState.Required
        }

        setContent {
            val appearance = AppearancePreference.observe()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (appearance) {
                "light" -> false
                "dark" -> true
                else -> systemDark
            }
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    if (isDarkTheme) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            }
            val navController = rememberNavController()

            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }

            CompositionLocalProvider(LocalConfiguration provides configuration) {
                AppLocalization {
                    InfoXPeruTheme(
                        darkTheme = isDarkTheme,
                        dynamicColor = false,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background
                        ) {
                            when (updateState) {
                                UpdateState.Required -> {
                                    ForceUpdateScreen(
                                        onOpenStore = {
                                            startImmediateUpdate()
                                        }
                                    )
                                }

                                UpdateState.NotRequired -> {
                                    MainGraph(
                                        navController = navController
                                    )
                                }

                                UpdateState.Loading -> {
                                    // Pantalla vacía mientras Google Play valida la actualización
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        validateAppUpdate()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppText.refreshLanguage(this)
    }

    private fun validateAppUpdate() {
        if (validationJob?.isActive == true) return
        validationJob = lifecycleScope.launch {
            updateState = checkForAppUpdate()
        }
    }

    private fun isUpdateRequiredForInstalledVersion(): Boolean {
        return updatePreferences.getLong("blocked_version_code", -1L) == installedVersionCode
    }

    private fun requireAppUpdate() {
        updatePreferences.edit()
            .putLong("blocked_version_code", installedVersionCode)
            .apply()
        updateState = UpdateState.Required
    }

    private suspend fun checkForAppUpdate(): UpdateState {
        return try {
            val appUpdateInfo = appUpdateManager.appUpdateInfo.await()

            val updateInProgress =
                appUpdateInfo.updateAvailability() ==
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

            val hasUpdate =
                appUpdateInfo.updateAvailability() ==
                        UpdateAvailability.UPDATE_AVAILABLE

            val immediateAllowed =
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

            when {
                updateInProgress -> {
                    requireAppUpdate()
                    startImmediateUpdate()
                    UpdateState.Required
                }
                hasUpdate && immediateAllowed -> {
                    requireAppUpdate()
                    UpdateState.Required
                }
                isUpdateRequiredForInstalledVersion() -> UpdateState.Required
                else -> UpdateState.NotRequired
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            if (isUpdateRequiredForInstalledVersion()) {
                UpdateState.Required
            } else {
                UpdateState.NotRequired
            }
        }
    }

    private fun startImmediateUpdate() {
        if (updateFlowStarted) return
        updateFlowStarted = true
        lifecycleScope.launch {
            try {
                val appUpdateInfo = appUpdateManager.appUpdateInfo.await()

                val started = appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    immediateUpdateLauncher,
                    immediateUpdateOptions
                )

                if (!started) {
                    updateFlowStarted = false
                    openPlayStore(this@MainActivity)
                }
            } catch (cancelled: CancellationException) {
                updateFlowStarted = false
                throw cancelled
            } catch (_: Exception) {
                updateFlowStarted = false
                openPlayStore(this@MainActivity)
            }
        }
    }

    private fun showForceUpdateMandatoryMessageAndClose() {
        Toast.makeText(
            this,
            AppText.get(UiTextR.string.ui_you_must_update_the_app_to_continue_76be0),
            Toast.LENGTH_LONG
        ).show()

        finish()
    }
}
