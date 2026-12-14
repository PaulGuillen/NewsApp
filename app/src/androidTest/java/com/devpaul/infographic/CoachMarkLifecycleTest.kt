package com.devpaul.infographic

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.shared.ui.components.organisms.coachmark.CoachMarkOverlay
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class CoachMarkLifecycleTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun removingTheTargetWhileTheGuideIsVisibleDoesNotCrashDrawing() {
        val showTarget = mutableStateOf(true)
        var retainedTarget: LayoutCoordinates? = null
        compose.runOnUiThread {
            compose.activity.setContent {
                InfoXPeruTheme {
                    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
                    Box(Modifier.fillMaxSize()) {
                        if (showTarget.value) {
                            Box(Modifier.size(80.dp).onGloballyPositioned {
                                coordinates = it
                                retainedTarget = it
                            })
                        }
                        coordinates?.let {
                            CoachMarkOverlay(it, "Guide regression", "Temporary target", {}, {},
                                targetVerticalPadding = 12.dp)
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Guide regression").assertIsDisplayed()
        compose.runOnIdle { assertNotNull(retainedTarget) }
        repeat(5) {
            compose.runOnIdle { showTarget.value = false }
            compose.runOnIdle { assertFalse(retainedTarget!!.isAttached) }
            // Force an actual frame using the detached coordinates from the crash.
            compose.onRoot().captureToImage()
            compose.onNodeWithText("Guide regression").assertIsDisplayed()
            compose.runOnIdle { showTarget.value = true }
            compose.onRoot().captureToImage()
        }
    }
}
