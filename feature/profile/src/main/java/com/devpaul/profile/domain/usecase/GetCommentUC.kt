package com.devpaul.profile.domain.usecase

import com.devpaul.core_domain.entity.Output
import com.devpaul.profile.domain.entity.GetCommentEntity
import com.devpaul.profile.domain.repository.ProfileRepository
import org.koin.core.annotation.Factory
import kotlinx.coroutines.CancellationException

@Factory
class GetCommentUC(
    private val profileRepository: ProfileRepository
) {
    suspend fun hasCommentedToday(): Output<Boolean, Throwable> = try {
        Output.Success(profileRepository.hasCommentedToday())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (exception: Exception) {
        Output.Failure(exception)
    }

    suspend fun getComments(
        limit: Int,
        lastTimestamp: Long? = null
    ): Output<GetCommentEntity, Throwable> {
        return try {
            Output.Success(profileRepository.getComments(limit, lastTimestamp))
        } catch (ex: Exception) {
            Output.Failure(ex)
        }
    }
}
