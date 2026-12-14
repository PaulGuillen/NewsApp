package com.devpaul.profile.ui.profile

import com.devpaul.core_platform.extension.ResultState
import com.devpaul.profile.domain.entity.ProfileEntity

data class ProfileUiState(
    val editOpen: Boolean = false,
    val editSaving: Boolean = false,
    val editNotice: String? = null,
    val editError: String? = null,
    val feedbackOpen: Boolean = false,
    val feedbackSaving: Boolean = false,
    val feedbackError: String? = null,
    val feedbackSent: Boolean = false,
    val profile: ResultState<ProfileEntity>? = ResultState.Loading,
)