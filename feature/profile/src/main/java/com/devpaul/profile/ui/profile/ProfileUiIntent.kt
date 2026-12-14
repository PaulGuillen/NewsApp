package com.devpaul.profile.ui.profile

sealed class ProfileUiIntent {
    data object OpenEdit : ProfileUiIntent()
    data object DismissEdit : ProfileUiIntent()
    data class SaveAccount(val name: String, val email: String) : ProfileUiIntent()
    data object OpenFeedback : ProfileUiIntent()
    data object DismissFeedback : ProfileUiIntent()
    data class SendFeedback(val rating: Int, val comment: String) : ProfileUiIntent()
    data object GetUserProfile : ProfileUiIntent()
    data object ShareApp : ProfileUiIntent()
    data object OpenTerms : ProfileUiIntent()
    data object OpenPrivacy : ProfileUiIntent()
    data object RequestLogout : ProfileUiIntent()
}