package com.devpaul.profile

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.devpaul.core_data.Screen
import com.devpaul.profile.ui.about.AboutScreen
import com.devpaul.profile.ui.profile.ProfileScreen
import com.devpaul.profile.ui.suggestions.SuggestionsScreen
import com.devpaul.profile.ui.update.UpdateScreen
import com.devpaul.shared.ui.legal.LegalDocument
import com.devpaul.shared.ui.legal.LegalDocumentScreen

fun NavGraphBuilder.profileGraph(
    navController: NavHostController,
    onRequestLogout: () -> Unit,
) {
    composable(Screen.Terms.route) {
        LegalDocumentScreen(LegalDocument.Terms, onBack = { navController.popBackStack() })
    }
    composable(Screen.Privacy.route) {
        LegalDocumentScreen(LegalDocument.Privacy, onBack = { navController.popBackStack() })
    }
    composable(route = Screen.Profile.route) {
        ProfileScreen(navController = navController, onRequestLogout = onRequestLogout)
    }

    composable(route = Screen.ProfileUpdate.route) {
        UpdateScreen(navController = navController)
    }

    composable(route = Screen.Suggestions.route) {
        SuggestionsScreen(navController = navController)
    }

    composable(route = Screen.About.route) {
        AboutScreen(navController = navController)
    }
}
