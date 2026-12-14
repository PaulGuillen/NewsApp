package com.devpaul.auth.ui.register

import com.devpaul.auth.domain.entity.Register
import com.devpaul.auth.domain.usecase.AuthUC
import com.devpaul.core_data.util.Constant.LOG_IN_KEY
import com.devpaul.core_data.util.Constant.USER_UID_KEY
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class RegisterViewModel(
    private val dataStoreUseCase: DataStoreUseCase,
    private val authUC: AuthUC,
) : StatefulViewModel<RegisterUiState, RegisterUiIntent, RegisterUiEvent>(
    defaultUIState = {
        RegisterUiState()
    }
) {

    override suspend fun onUiIntent(intent: RegisterUiIntent) {
        when (intent) {
            is RegisterUiIntent.Register -> launchIO {
                register(
                    name = intent.name,
                    lastName = intent.lastname,
                    email = intent.email,
                    password = intent.password,
                )
            }
        }
    }

    suspend fun register(
        name: String,
        lastName: String,
        email: String,
        password: String,
    ) {
        updateUiStateOnMain {
            it.copy(register = ResultState.Loading)
        }

        when (
            val result = authUC.register(
                name = name.trim(),
                lastname = lastName.trim(),
                email = email.trim().lowercase(),
                password = password,
            )
        ) {
            is Output.Success -> {
                val register: Register = result.data

                dataStoreUseCase.setValue(USER_UID_KEY, register.uid)
                dataStoreUseCase.setValue(LOG_IN_KEY, true)

                updateUiStateOnMain {
                    it.copy(register = ResultState.Success(register))
                }
            }

            is Output.Failure -> {
                val message = mapRegisterErrorToMessage(result.error)

                updateUiStateOnMain {
                    it.copy(register = ResultState.Error(message))
                }

                RegisterUiEvent.RegisterError(message).send()
            }
        }
    }

    private fun mapRegisterErrorToMessage(error: AuthUC.Failure): String =
        when (error) {
            AuthUC.Failure.InvalidCredentials ->
                AppText.get(UiTextR.string.ui_the_details_you_entered_are_invalid_afc8c)

            AuthUC.Failure.EmailAlreadyInUse ->
                AppText.get(UiTextR.string.auth_error_email_already_in_use)

            AuthUC.Failure.InvalidUser ->
                AppText.get(UiTextR.string.ui_could_not_create_the_requested_account_8c333)

            AuthUC.Failure.Network ->
                AppText.get(UiTextR.string.auth_error_network)

            is AuthUC.Failure.Unknown ->
                AppText.get(UiTextR.string.auth_error_unknown)
        }
}
