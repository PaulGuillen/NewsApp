package com.devpaul.profile.domain.usecase

import com.devpaul.profile.domain.entity.UserFeedback
import com.devpaul.profile.domain.repository.ProfileRepository
import org.koin.core.annotation.Factory

@Factory
class SubmitFeedbackUC(private val repository: ProfileRepository) {
    suspend operator fun invoke(rating: Int, comment: String) {
        repository.submitFeedback(UserFeedback(rating, comment.trim()))
    }
}
