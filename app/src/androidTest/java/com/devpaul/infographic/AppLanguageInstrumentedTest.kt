package com.devpaul.infographic

import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.res.stringResource
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.devpaul.core_platform.R as PlatformR
import com.devpaul.core_platform.localization.AppLanguage
import com.devpaul.core_platform.localization.AppLocalization
import com.devpaul.core_platform.localization.AppText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLanguageInstrumentedTest {
    @Test
    fun languageUpdatesVisibleTextWithoutRestartingTheActivity() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var original = "system"
            lateinit var initialActivity: MainActivity
            var visibleText = ""
            var visibleResourceText = ""
            scenario.onActivity { activity ->
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                original = AppLanguage.selected()
                initialActivity = activity
                activity.setContent {
                    AppLocalization {
                    val text = AppText.get(PlatformR.string.bottom_nav_profile)
                    val resourceText = stringResource(PlatformR.string.bottom_nav_profile)
                    SideEffect { visibleText = text; visibleResourceText = resourceText }
                    Text(text)
                    }
                }
            }
            try {
                for ((tag, expected) in listOf("es" to "Perfil", "en" to "Profile", "es" to "Perfil")) {
                    scenario.onActivity { AppLanguage.select(tag) }
                    val deadline = SystemClock.uptimeMillis() + 5_000
                    do {
                        instrumentation.waitForIdleSync()
                        var updated = false
                        scenario.onActivity {
                            updated = AppLanguage.selected() == tag && visibleText == expected && visibleResourceText == expected
                        }
                        if (updated) break
                        SystemClock.sleep(50)
                    } while (SystemClock.uptimeMillis() < deadline)
                    instrumentation.waitForIdleSync()
                    scenario.onActivity { activity ->
                        assertSame("Changing language must keep the current screen alive", initialActivity, activity)
                        assertEquals("Compose string resources must update in place", expected, visibleResourceText)
                        assertEquals("Resource accessor must follow the selected locale: " + AppLanguage.selected() + "/" + AppText.locale.toLanguageTag(),
                            expected, AppText.get(PlatformR.string.bottom_nav_profile))
                        assertEquals("Visible Compose text must update in place", expected, visibleText)
                    }
                }
            } finally {
                scenario.onActivity { AppLanguage.select(original) }
                instrumentation.waitForIdleSync()
            }
        }
    }

    @Test
    fun languageChangesResourcesAndSurvivesActivityRecreation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var original = "system"
            scenario.onActivity {
                it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                original = AppLanguage.selected()
            }
            try {
                for ((tag, expected) in listOf(
                    "es" to listOf("Inicio", "Perfil", "Iniciar sesión", "Cerrar sesión"),
                    "en" to listOf("Home", "Profile", "Sign in", "Sign out"),
                )) {
                    scenario.onActivity { AppLanguage.select(tag) }
                    instrumentation.waitForIdleSync()
                    scenario.recreate()
                    instrumentation.waitForIdleSync()
                    scenario.onActivity { activity ->
                        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        assertEquals(tag, AppLanguage.selected())
                        assertEquals(expected[0], activity.getString(PlatformR.string.bottom_nav_home))
                        assertEquals(expected[1], AppText.get(PlatformR.string.bottom_nav_profile))
                        assertEquals(expected[2], activity.getString(PlatformR.string.login_button))
                        assertEquals(expected[3], activity.getString(R.string.logout_confirmation_confirm))
                        assertEquals(tag, activity.resources.configuration.locales[0].language)
                    }
                }
            } finally {
                scenario.onActivity { AppLanguage.select(original) }
                instrumentation.waitForIdleSync()
            }
        }
    }
}
