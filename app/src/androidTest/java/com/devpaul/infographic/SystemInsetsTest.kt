package com.devpaul.infographic

import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SystemInsetsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun headersAndFootersStayInsideSystemBarsAndDisplayCutouts() {
        verifySafeContent(withBars = true)
    }

    @Test fun formsWithoutHeadersOrFootersStayInsideSafeDrawingBounds() {
        verifySafeContent(withBars = false)
    }

    private fun verifySafeContent(withBars: Boolean) {
        val dark = mutableStateOf(false)
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            compose.activity.setContent {
                InfoXPeruTheme(darkTheme = dark.value, dynamicColor = false) {
                    BaseContentLayout(
                        isBodyScrollable = false,
                        header = if (withBars) ({
                            Box(Modifier.fillMaxWidth().height(48.dp).testTag("safe_header")) {
                                Text("Header")
                            }
                        }) else null,
                        footer = if (withBars) ({
                            Box(Modifier.fillMaxWidth().height(48.dp).testTag("safe_footer")) {
                                Text("Footer")
                            }
                        }) else null,
                        body = { Box(Modifier.fillMaxSize().testTag("safe_body")) },
                    )
                }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            compose.waitForIdle()
            val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
            var insets: WindowInsetsCompat? = null
            compose.runOnIdle {
                insets = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
            }
            assertNotNull("System window insets must be available", insets)
            val safe = insets!!.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val top = compose.onNodeWithTag(if (withBars) "safe_header" else "safe_body")
                .fetchSemanticsNode().boundsInRoot
            val bottom = compose.onNodeWithTag(if (withBars) "safe_footer" else "safe_body")
                .fetchSemanticsNode().boundsInRoot
            assertTrue("Content overlaps the status bar or cutout", top.top >= safe.top - 1f)
            assertTrue("Content overlaps system navigation", bottom.bottom <= root.bottom - safe.bottom + 1f)
            assertTrue("Content overlaps the left cutout", top.left >= safe.left - 1f)
            assertTrue("Content overlaps the right cutout", top.right <= root.right - safe.right + 1f)
            assertTrue("The body must keep usable space", bottom.bottom > top.top)
        }
    }
}
