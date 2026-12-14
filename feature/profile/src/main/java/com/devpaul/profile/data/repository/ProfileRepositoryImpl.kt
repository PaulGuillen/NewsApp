package com.devpaul.profile.data.repository

import com.devpaul.profile.domain.entity.UserFeedback
import com.devpaul.profile.data.datasource.dto.req.CommentRequest
import com.devpaul.profile.data.datasource.dto.req.UpdateRequest
import com.devpaul.profile.data.datasource.remote.ProfileServiceDS
import com.devpaul.profile.domain.entity.CommentEntity
import com.devpaul.profile.domain.entity.GenericEntity
import com.devpaul.profile.domain.entity.GetCommentEntity
import com.devpaul.profile.domain.entity.PostEntity
import com.devpaul.profile.domain.entity.ProfileEntity
import com.devpaul.profile.domain.repository.ProfileRepository
import org.koin.core.annotation.Factory

@Factory([ProfileRepository::class])
class ProfileRepositoryImpl(
    private val profileServiceDS: ProfileServiceDS,
) : ProfileRepository {
    override suspend fun submitFeedback(feedback: UserFeedback) = profileServiceDS.submitFeedback(feedback)

    override suspend fun updateAccount(name: String, email: String): Boolean = profileServiceDS.updateAccount(name, email)

    override suspend fun signOut() = profileServiceDS.signOut()

    override suspend fun hasCommentedToday(): Boolean = profileServiceDS.hasCommentedToday()

    override suspend fun profileById(uid: String): ProfileEntity {
        return profileServiceDS.getProfileById(uid = uid)
    }

    override suspend fun updateUserData(
        uid: String,
        profileUser: UpdateRequest
    ): GenericEntity {
        return profileServiceDS.getUpdateUserData(uid = uid, profileUser = profileUser)
    }

    override suspend fun createComment(postRequest: CommentRequest): CommentEntity {
        return profileServiceDS.createComment(postRequest = postRequest)
    }

    override suspend fun incrementLike(
        type: String,
        commentId: String,
        userId: String,
        increment: Boolean,
    ): GenericEntity {
        return profileServiceDS.incrementLike(
            type = type,
            commentId = commentId,
            userId = userId,
            increment = increment
        )
    }

    override suspend fun getPost(): PostEntity {
        return profileServiceDS.getPost()
    }

    override suspend fun getComments(
        limit: Int,
        lastTimestamp: Long?
    ): GetCommentEntity {
        return profileServiceDS.getComments(
            limit = limit,
            lastTimestamp = lastTimestamp
        )
    }
}
