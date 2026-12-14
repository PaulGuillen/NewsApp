package com.devpaul.auth.ui.forgotpassword

sealed interface ForgotPasswordUiIntent {
    data class EmailChanged(val email: String) : ForgotPasswordUiIntent
    data object Submit : ForgotPasswordUiIntent
}
