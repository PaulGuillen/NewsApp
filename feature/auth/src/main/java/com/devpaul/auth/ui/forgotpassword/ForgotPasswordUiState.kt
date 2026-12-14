package com.devpaul.auth.ui.forgotpassword

data class ForgotPasswordUiState(
    val email: String = "",
    val loading: Boolean = false,
    val emailError: String? = null,
    val message: String? = null,
    val sent: Boolean = false,
)
