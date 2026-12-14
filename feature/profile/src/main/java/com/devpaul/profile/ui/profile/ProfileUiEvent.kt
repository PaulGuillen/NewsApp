package com.devpaul.profile.ui.profile

import android.content.Intent

sealed class ProfileUiEvent {
    data class LaunchIntent(val intent: Intent) : ProfileUiEvent()
    data object RequestLogout : ProfileUiEvent()
    data class OpenLegal(val route: String) : ProfileUiEvent()
}
