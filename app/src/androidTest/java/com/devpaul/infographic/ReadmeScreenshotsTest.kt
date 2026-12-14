package com.devpaul.infographic

import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.localization.AppLocalization
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.profile.domain.entity.ProfileEntity
import com.devpaul.profile.domain.entity.ProfileUserEntity
import com.devpaul.profile.domain.repository.ProfileRepository
import java.io.File
import java.lang.reflect.Proxy
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.loadKoinModules
import org.koin.core.context.unloadKoinModules
import org.koin.dsl.module

/** Opt-in emulator documentation run. Never signs in or writes to a remote account. */
class ReadmeScreenshotsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun captureApplicationInBothThemes() {
        val args = InstrumentationRegistry.getArguments()
        if (args.getString("readmeScreenshots") != "true") return
        val demoProfile = ProfileEntity(200, "Demo", ProfileUserEntity(
            "demo", "demo", "Usuario", "Demo", "", "", "demo@example.com", "",
        ))
        val repository = Proxy.newProxyInstance(
            ProfileRepository::class.java.classLoader, arrayOf(ProfileRepository::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "profileById" -> demoProfile
                "toString" -> "ReadmeDemoProfile"
                else -> error("Documentation run must not invoke ${method.name}")
            }
        } as ProfileRepository
        val fixtures = module { single<ProfileRepository> { repository } }
        loadKoinModules(fixtures)
        try {
            Locale.setDefault(Locale.forLanguageTag("es-PE"))
            AppText.initialize(compose.activity)
            val dark = mutableStateOf(false)
            lateinit var nav: NavHostController
            compose.runOnUiThread {
                compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                compose.activity.setContent {
                    val config = Configuration(LocalConfiguration.current).apply {
                        uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                            if (dark.value) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                    }
                    CompositionLocalProvider(LocalConfiguration provides config) {
                        AppLocalization {
                            InfoXPeruTheme(darkTheme = dark.value, dynamicColor = false) {
                                Surface(color = MaterialTheme.colorScheme.background) {
                                    nav = rememberNavController()
                                    MainGraph(nav)
                                }
                            }
                        }
                    }
                }
            }
            for (night in listOf(false, true)) {
                val suffix = if (night) "oscuro" else "claro"
                compose.runOnIdle {
                    dark.value = night
                    WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView).apply {
                        isAppearanceLightStatusBars = !night
                        isAppearanceLightNavigationBars = !night
                    }
                }
                fun route(screen: Screen, name: String, settle: Long = 1500) {
                    compose.runOnIdle { nav.navigate(screen.route) }
                    compose.waitForIdle()
                    SystemClock.sleep(settle)
                    compose.runOnIdle { assertEquals(screen.route, nav.currentDestination?.route) }
                    capture("$name-$suffix")
                }
                val onlyNews = args.getString("readmeOnlyNews") == "true"
                if (!onlyNews) {
                    route(Screen.Login, "acceso")
                    route(Screen.Register, "registro")
                    route(Screen.ForgotPassword, "recuperar")
                    route(Screen.Home, "inicio", 15000)
                }
                route(Screen.News, "noticias", 15000)
                if (compose.onAllNodesWithText("Saltar").fetchSemanticsNodes().isNotEmpty()) {
                    capture("guia-noticias-$suffix")
                    compose.onNodeWithText("Saltar").performClick()
                    compose.waitUntil(timeoutMillis = 15000) {
                        compose.onAllNodesWithText("Saltar").fetchSemanticsNodes().isEmpty()
                    }
                    capture("noticias-$suffix")
                }
                if (onlyNews) continue
                route(Screen.Emergency, "emergencias")
                route(Screen.MyList, "mi-lista")
                route(Screen.Profile, "perfil-demo")
                compose.onNodeWithText("Editar").performClick()
                SystemClock.sleep(500)
                capture("editar-cuenta-demo-$suffix")
                compose.onNodeWithText("Cancelar").performClick()
                SystemClock.sleep(500)
                compose.onNodeWithText("Apariencia").performScrollTo().performClick()
                SystemClock.sleep(500)
                capture("apariencia-$suffix")
                compose.onNodeWithText("Cerrar").performClick()
                compose.onNodeWithText("Idioma").performScrollTo().performClick()
                SystemClock.sleep(500)
                capture("idioma-$suffix")
                compose.onNodeWithText("Cerrar").performClick()
                compose.onNodeWithText("Sugerencias y comentarios").performScrollTo().performClick()
                SystemClock.sleep(500)
                capture("opiniones-$suffix")
                // Navigating removes the dialog without submitting any feedback.
                route(Screen.Terms, "terminos")
                route(Screen.Privacy, "privacidad")
                route(Screen.About, "acerca-de")
            }
        } finally {
            unloadKoinModules(fixtures)
        }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        // Navigation uses Compose's test clock; let SurfaceFlinger present the final frame too.
        SystemClock.sleep(700)
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val directory = File(compose.activity.getExternalFilesDir(null), "readme-screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { stream ->
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
        }
        bitmap.recycle()
    }
}
