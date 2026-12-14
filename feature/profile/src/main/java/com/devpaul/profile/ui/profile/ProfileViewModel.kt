package com.devpaul.profile.ui.profile

import android.content.Intent
import com.devpaul.core_data.Screen
import com.devpaul.core_data.serialization.Wrapper
import com.devpaul.core_data.util.Constant.USER_UID_KEY
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import com.devpaul.profile.domain.usecase.SubmitFeedbackUC
import com.devpaul.profile.domain.usecase.UpdateAccountUC
import com.devpaul.profile.domain.usecase.UserProfileUC
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class ProfileViewModel(
    private val dataStoreUseCase: DataStoreUseCase,
    private val userProfileUC: UserProfileUC,
    private val updateAccountUC: UpdateAccountUC,
    private val submitFeedbackUC: SubmitFeedbackUC,
) : StatefulViewModel<ProfileUiState, ProfileUiIntent, ProfileUiEvent>(
    defaultUIState = {
        ProfileUiState()
    }
) {

    init {
        ProfileUiIntent.GetUserProfile.execute()
    }

    override suspend fun onUiIntent(intent: ProfileUiIntent) {
        when (intent) {
            ProfileUiIntent.OpenEdit -> updateUiStateOnMain { it.copy(editOpen = true, editError = null, editNotice = null) }
            ProfileUiIntent.DismissEdit -> if (!uiState.editSaving) updateUiStateOnMain { it.copy(editOpen = false) }
            is ProfileUiIntent.SaveAccount -> saveAccount(intent)
            ProfileUiIntent.OpenFeedback -> updateUiStateOnMain {
                it.copy(feedbackOpen = true, feedbackSent = false, feedbackError = null)
            }
            ProfileUiIntent.DismissFeedback -> if (!uiState.feedbackSaving) updateUiStateOnMain {
                it.copy(feedbackOpen = false)
            }
            is ProfileUiIntent.SendFeedback -> sendFeedback(intent)
            is ProfileUiIntent.GetUserProfile -> launchIO { userProfile() }
            is ProfileUiIntent.ShareApp -> sharedApp()
            is ProfileUiIntent.OpenTerms -> openTerms()
            is ProfileUiIntent.OpenPrivacy -> openPrivacy()
            is ProfileUiIntent.RequestLogout -> ProfileUiEvent.RequestLogout.send()
        }
    }

    private var accountSaving = false

    private suspend fun saveAccount(intent: ProfileUiIntent.SaveAccount) {
        if (accountSaving) return
        accountSaving = true
        updateUiStateOnMain { it.copy(editSaving = true, editError = null) }
        try {
            val verificationSent = updateAccountUC(intent.name, intent.email)
            val profile = (uiState.profile as? ResultState.Success)?.response
            if (profile != null) {
                val updated = profile.copy(data = profile.data.copy(name = intent.name.trim()))
                dataStoreUseCase.setValue("profile_data", Gson().toJson(Wrapper(updated.data)))
                updateUiStateOnMain { it.copy(profile = ResultState.Success(updated), editOpen = verificationSent,
                    editNotice = if (verificationSent) AppText.get(UiTextR.string.ui_we_sent_a_link_to_1_s_872bf, intent.email.trim()) else null) }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            updateUiStateOnMain { it.copy(editError = AppText.get(UiTextR.string.ui_to_change_your_email_sign_out_and_74f3a)) }
        } catch (_: FirebaseAuthUserCollisionException) {
            updateUiStateOnMain { it.copy(editError = AppText.get(UiTextR.string.ui_that_email_already_belongs_to_another_account_507a7)) }
        } catch (error: IllegalArgumentException) {
            updateUiStateOnMain { it.copy(editError = error.message) }
        } catch (_: Exception) {
            updateUiStateOnMain { it.copy(editError = AppText.get(UiTextR.string.ui_could_not_save_check_your_connection_and_5988c)) }
        } finally {
            accountSaving = false
            updateUiStateOnMain { it.copy(editSaving = false) }
        }
    }

    private var feedbackSubmitting = false

    private suspend fun sendFeedback(intent: ProfileUiIntent.SendFeedback) {
        if (feedbackSubmitting) return
        feedbackSubmitting = true
        updateUiStateOnMain { it.copy(feedbackSaving = true, feedbackError = null) }
        try {
            submitFeedbackUC(intent.rating, intent.comment)
            updateUiStateOnMain { it.copy(feedbackSent = true) }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            updateUiStateOnMain { it.copy(feedbackError = AppText.get(UiTextR.string.ui_could_not_send_check_your_connection_and_a81ee)) }
        } finally {
            feedbackSubmitting = false
            updateUiStateOnMain { it.copy(feedbackSaving = false) }
        }
    }

    private suspend fun userProfile() {
        updateUiStateOnMain { it.copy(profile = ResultState.Loading) }

        val uid = dataStoreUseCase.getString(USER_UID_KEY).orEmpty()

        when (val result = userProfileUC.profileById(uid)) {
            is Output.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(profile = ResultState.Success(result.data))
                }

                val profileJson = Gson().toJson(Wrapper(result.data.data))
                dataStoreUseCase.setValue("profile_data", profileJson)
            }

            is Output.Failure -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        profile = ResultState.Error(
                            message = result.error.message ?: ERROR_PROFILE
                        )
                    )
                }
            }
        }
    }

    private fun sharedApp() {

        val shareMessage = AppText.get(UiTextR.string.share_app_body)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "InfoPerú")
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }

        ProfileUiEvent.LaunchIntent(
            intent = Intent.createChooser(
                shareIntent,
                AppText.get(UiTextR.string.ui_share_app_db870)
            )
        ).send()
    }

    private fun openTerms() {
        ProfileUiEvent.OpenLegal(Screen.Terms.route).send()
    }

    private fun openPrivacy() {
        ProfileUiEvent.OpenLegal(Screen.Privacy.route).send()
    }

    private companion object {
        val ERROR_PROFILE get() = AppText.get(UiTextR.string.ui_could_not_load_your_profile_7c862)
    }
}
