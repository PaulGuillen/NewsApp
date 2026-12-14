package com.devpaul.auth.ui.forgotpassword

import com.devpaul.auth.domain.usecase.AuthUC
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_platform.extension.isValidEmail
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class ForgotPasswordViewModel(
    private val authUC: AuthUC,
) : StatefulViewModel<ForgotPasswordUiState, ForgotPasswordUiIntent, ForgotPasswordUiEvent>(
    defaultUIState = { ForgotPasswordUiState() },
) {
    private var submitting = false

    override suspend fun onUiIntent(intent: ForgotPasswordUiIntent) {
        when (intent) {
            is ForgotPasswordUiIntent.EmailChanged -> if (!submitting) {
                updateUiStateOnMain { it.copy(email = intent.email, emailError = null, message = null, sent = false) }
            }
            ForgotPasswordUiIntent.Submit -> submit()
        }
    }

    private suspend fun submit() {
        if (submitting) return
        val email = uiState.email.trim()
        if (!isValidEmail(email)) {
            updateUiStateOnMain { it.copy(emailError = "Ingresa un correo electr\u00f3nico v\u00e1lido.") }
            return
        }
        submitting = true
        updateUiStateOnMain { it.copy(loading = true, emailError = null, message = null) }
        try {
            when (val result = authUC.recoverPassword(email)) {
                is Output.Success -> updateUiStateOnMain {
                    it.copy(loading = false, sent = true, message = "Si existe una cuenta con este correo, recibir\u00e1s las instrucciones. Revisa tambi\u00e9n la carpeta de spam.")
                }
                is Output.Failure -> updateUiStateOnMain {
                    // A missing account gets the same response as a successful request.
                    if (result.error == AuthUC.Failure.InvalidUser) {
                        it.copy(loading = false, sent = true, message = "Si existe una cuenta con este correo, recibir\u00e1s las instrucciones. Revisa tambi\u00e9n la carpeta de spam.")
                    } else {
                        it.copy(loading = false, message = if (result.error == AuthUC.Failure.Network)
                            "No se pudo conectar. Revisa tu conexi\u00f3n e int\u00e9ntalo nuevamente."
                            else "No se pudo enviar el correo. Int\u00e9ntalo nuevamente m\u00e1s tarde.")
                    }
                }
            }
        } finally {
            submitting = false
        }
    }
}
