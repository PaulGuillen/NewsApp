package com.devpaul.infographic.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.devpaul.core_data.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun MainScreenBackHandler(
    navController: NavHostController,
    showConfirmation: Boolean,
    onRequestLogout: () -> Unit,
    onDismissLogout: () -> Unit,
    onSignOut: suspend () -> Unit,
) {
    val entry by navController.currentBackStackEntryAsState()
    val isMainScreen = entry?.destination?.route in setOf(
        Screen.Home.route, Screen.News.route, Screen.Emergency.route,
        Screen.MyList.route, Screen.Profile.route,
    )
    var signingOut by remember { mutableStateOf(false) }
    var failed by remember(showConfirmation) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = isMainScreen) {
        failed = false
        onRequestLogout()
    }

    if (isMainScreen && showConfirmation) {
        LogoutConfirmationDialog(
            loading = signingOut,
            failed = failed,
            onDismiss = onDismissLogout,
            onConfirm = {
                signingOut = true
                failed = false
                scope.launch {
                    try {
                        onSignOut()
                        onDismissLogout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        failed = true
                    } finally {
                        signingOut = false
                    }
                }
            },
        )
    }
}
