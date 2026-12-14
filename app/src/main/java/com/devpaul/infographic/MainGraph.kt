package com.devpaul.infographic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.devpaul.auth.authGraph
import com.devpaul.core_data.Screen
import com.devpaul.core_data.util.Constant.LOG_IN_KEY
import com.devpaul.core_data.util.Constant.USER_UID_KEY
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.emergency.emergencyGraph
import com.devpaul.home.homeGraph
import com.devpaul.infographic.ui.MainScreenBackHandler
import com.devpaul.news.newsGraph
import com.devpaul.profile.domain.usecase.UserProfileUC
import com.devpaul.profile.profileGraph
import com.example.mylist.myListGraph
import org.koin.compose.koinInject

@Composable
fun MainGraph(
    navController: NavHostController,
) {
    var showLogoutConfirmation by rememberSaveable { mutableStateOf(false) }
    val userProfileUC: UserProfileUC = koinInject()
    val dataStoreUseCase: DataStoreUseCase = koinInject()
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        authGraph(navController)
        homeGraph(navController)
        newsGraph(navController)
        emergencyGraph(navController)
        myListGraph(navController)
        profileGraph(navController, onRequestLogout = { showLogoutConfirmation = true })
    }
    MainScreenBackHandler(
        navController = navController,
        showConfirmation = showLogoutConfirmation,
        onRequestLogout = { showLogoutConfirmation = true },
        onDismissLogout = { showLogoutConfirmation = false },
        onSignOut = {
            userProfileUC.signOut()
            dataStoreUseCase.setValue(LOG_IN_KEY, false)
            dataStoreUseCase.setValue(USER_UID_KEY, "")
        },
    )
}
