package com.devpaul.auth.ui.forgotpassword

import com.devpaul.auth.domain.usecase.AuthUC
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.isValidEmail
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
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
            updateUiStateOnMain { it.copy(emailError = AppText.get(UiTextR.string.ui_enter_a_valid_email_address_e3c97)) }
            return
        }
        submitting = true
        updateUiStateOnMain { it.copy(loading = true, emailError = null, message = null) }
        try {
            when (val result = authUC.recoverPassword(email)) {
                is Output.Success -> updateUiStateOnMain {
                    it.copy(loading = false, sent = true, message = AppText.get(UiTextR.string.ui_if_an_account_exists_for_this_email_a0f6f))
                }
                is Output.Failure -> updateUiStateOnMain {
                    // A missing account gets the same response as a successful request.
                    if (result.error == AuthUC.Failure.InvalidUser) {
                        it.copy(loading = false, sent = true, message = AppText.get(UiTextR.string.ui_if_an_account_exists_for_this_email_a0f6f))
                    } else {
                        it.copy(loading = false, message = if (result.error == AuthUC.Failure.Network)
                            AppText.get(UiTextR.string.ui_could_not_connect_check_your_connection_and_d064a)
                            else AppText.get(UiTextR.string.ui_could_not_send_the_email_please_try_1e624))
                    }
                }
            }
        } finally {
            submitting = false
        }
    }
}
