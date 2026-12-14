package com.devpaul.auth.ui.login

import com.devpaul.auth.domain.entity.Auth
import com.devpaul.auth.domain.usecase.AuthUC
import com.devpaul.core_data.util.Constant
import com.devpaul.core_data.util.Constant.LOG_IN_KEY
import com.devpaul.core_data.util.Constant.USER_UID_KEY
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import kotlinx.coroutines.delay
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class LoginViewModel(
    private val dataStoreUseCase: DataStoreUseCase,
    private val authUC: AuthUC,
) : StatefulViewModel<LoginUIState, LoginUiIntent, LoginUiEvent>(
    defaultUIState = {
        LoginUIState()
    }
) {

    init {
        LoginUiIntent.CheckUserLoggedIn.execute()
    }

    override suspend fun onUiIntent(intent: LoginUiIntent) {
        when (intent) {
            is LoginUiIntent.Login -> login(
                email = intent.email,
                password = intent.password,
            )

            is LoginUiIntent.GoogleToken -> loginWithGoogle(intent.idToken)
            is LoginUiIntent.ResetPassword -> sendPasswordResetEmail(email = intent.email)
            is LoginUiIntent.CheckUserLoggedIn -> launchIO { checkUserLoggedIn() }
            is LoginUiIntent.DismissDialog -> onDialogDismissed()
        }
    }

    private suspend fun login(email: String, password: String) {
        updateUiStateOnMain {
            it.copy(loginStatus = ResultState.Loading)
        }

        when (val result = authUC.login(email = email, password = password)) {
            is Output.Success -> {
                val auth: Auth = result.data

                dataStoreUseCase.setValue(USER_UID_KEY, auth.uid)
                dataStoreUseCase.setValue(LOG_IN_KEY, true)

                updateUiStateOnMain {
                    it.copy(loginStatus = ResultState.Success(auth))
                }

                LoginUiEvent.UserLogged.send()
            }

            is Output.Failure -> {
                val message = mapAuthErrorToMessage(result.error)

                updateUiStateOnMain {
                    it.copy(loginStatus = ResultState.Error(message))
                }
            }
        }
    }

    private suspend fun loginWithGoogle(idToken: String) {
        if (uiState.loginStatus is ResultState.Loading) return
        updateUiStateOnMain { it.copy(loginStatus = ResultState.Loading) }
        when (val result = authUC.signInWithGoogle(idToken)) {
            is Output.Success -> {
                dataStoreUseCase.setValue(USER_UID_KEY, result.data.uid)
                dataStoreUseCase.setValue(LOG_IN_KEY, true)
                updateUiStateOnMain { it.copy(loginStatus = ResultState.Success(result.data)) }
                LoginUiEvent.UserLogged.send()
            }
            is Output.Failure -> updateUiStateOnMain {
                it.copy(loginStatus = ResultState.Error(
                    if (result.error == AuthUC.Failure.Network)
                        AppText.get(UiTextR.string.ui_could_not_connect_check_your_connection_and_d064a)
                    else AppText.get(UiTextR.string.ui_could_not_sign_in_with_google_or_23752),
                ))
            }
        }
    }

    private fun mapAuthErrorToMessage(error: AuthUC.Failure): String =
        when (error) {
            AuthUC.Failure.InvalidCredentials ->
                AppText.get(UiTextR.string.auth_error_invalid_credentials)

            AuthUC.Failure.EmailAlreadyInUse ->
                AppText.get(UiTextR.string.auth_error_email_already_in_use)

            AuthUC.Failure.InvalidUser ->
                AppText.get(UiTextR.string.ui_no_account_is_associated_with_this_email_b1819)

            AuthUC.Failure.Network ->
                AppText.get(UiTextR.string.auth_error_network)

            is AuthUC.Failure.Unknown ->
                AppText.get(UiTextR.string.auth_error_unknown)
        }

    suspend fun onDialogDismissed() {
        updateUiStateOnMain {
            it.copy(loginStatus = ResultState.Idle)
        }
    }

    private suspend fun sendPasswordResetEmail(email: String) {
        updateUiStateOnMain {
            it.copy(recoveryPasswordStatus = ResultState.Loading)
        }

        when (val result = authUC.recoverPassword(email)) {
            is Output.Success -> {
                updateUiStateOnMain {
                    it.copy(recoveryPasswordStatus = ResultState.Idle)
                }

                LoginUiEvent.RecoveryPasswordSuccess(Constant.PASSWORD_RECOVERY_SUCCESS).send()
            }

            is Output.Failure -> {
                updateUiStateOnMain {
                    it.copy(recoveryPasswordStatus = ResultState.Idle)
                }

                LoginUiEvent.RecoveryPasswordError(
                    error = mapRecoveryErrorToMessage(result.error)
                ).send()
            }
        }
    }

    private fun mapRecoveryErrorToMessage(error: AuthUC.Failure): String {
        val base = Constant.PASSWORD_RECOVERY_FAILURE
        return when (error) {
            AuthUC.Failure.InvalidCredentials ->
                base + AppText.get(UiTextR.string.ui_invalid_email_address_5a473)

            AuthUC.Failure.InvalidUser ->
                base + AppText.get(UiTextR.string.ui_no_account_is_associated_with_this_email_3bf00)

            AuthUC.Failure.Network ->
                base + AppText.get(UiTextR.string.ui_check_your_internet_connection_08e63)

            AuthUC.Failure.EmailAlreadyInUse ->
                base + AppText.get(UiTextR.string.ui_could_not_process_the_request_7c19a)

            is AuthUC.Failure.Unknown ->
                base + AppText.get(UiTextR.string.ui_please_try_again_8e93e)
        }
    }

    private suspend fun checkUserLoggedIn() {
        val isLoggedIn = dataStoreUseCase.getBoolean(LOG_IN_KEY) == true
        if (isLoggedIn && authUC.hasActiveSession()) {
            updateUiStateOnMain { it.copy(loginStatus = ResultState.Loading) }
            delay(Constant.LOGIN_DELAY)
            LoginUiEvent.UserLogged.send()
        }
        updateUiStateOnMain { it.copy(loginStatus = ResultState.Idle) }
    }
}
