package com.devpaul.profile.data.datasource.remote

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.devpaul.core_data.util.Constant
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.profile.data.datasource.dto.req.CommentRequest
import com.devpaul.profile.data.datasource.dto.req.UpdateRequest
import com.devpaul.profile.data.datasource.mapper.getLikedByMap
import com.devpaul.profile.data.datasource.mapper.toCommentDataEntity
import com.devpaul.profile.data.datasource.mapper.toFirestoreMap
import com.devpaul.profile.data.datasource.mapper.toGetCommentDataEntity
import com.devpaul.profile.data.datasource.mapper.toPostEntity
import com.devpaul.profile.data.datasource.mapper.toProfileEntity
import com.devpaul.profile.data.datasource.mapper.valueOrDefault
import com.devpaul.profile.domain.entity.CommentEntity
import com.devpaul.profile.domain.entity.DailyCommentLimitException
import com.devpaul.profile.domain.entity.DailyCommentPolicy
import com.devpaul.profile.domain.entity.GenericEntity
import com.devpaul.profile.domain.entity.GetCommentEntity
import com.devpaul.profile.domain.entity.PostEntity
import com.devpaul.profile.domain.entity.ProfileEntity
import com.devpaul.profile.domain.entity.UserFeedback
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import java.time.Instant
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.koin.core.annotation.Factory

@Factory
class FirebaseProfileDS(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val context: Context,
) {

    suspend fun submitFeedback(feedback: UserFeedback) {
        val uid = checkNotNull(auth.currentUser?.uid) { AppText.get(UiTextR.string.ui_sign_in_to_send_your_feedback_fadde) }
        withTimeout(15_000) {
            firestore.collection("user_feedback").document(uid).set(mapOf(
                "userId" to uid,
                "rating" to feedback.rating,
                "comment" to feedback.comment.trim(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )).await()
        }
    }

    suspend fun updateAccount(name: String, email: String): Boolean {
        val user = checkNotNull(auth.currentUser)
        return withTimeout(15_000) {
            user.reload().await()
            val emailChanged = !email.equals(user.email, ignoreCase = true)
            if (emailChanged) user.verifyBeforeUpdateEmail(email).await()
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build()).await()
            firestore.collection(Constant.USERS_COLLECTION).document(user.uid)
                .update("name", name).await()
            emailChanged
        }
    }

    suspend fun signOut() = withContext(NonCancellable) {
        auth.signOut()
        try {
            withTimeout(3_000) {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        } catch (_: Exception) {
            // Firebase logout still succeeds when the provider is unavailable.
        }
    }

    suspend fun getProfileById(uid: String): ProfileEntity {
        val user = checkNotNull(auth.currentUser)
        check(user.uid == uid)
        withTimeout(15_000) { user.reload().await() }
        val reference = firestore.collection(Constant.USERS_COLLECTION).document(uid)
        var snapshot = reference.get().await()
        val accountEmail = auth.currentUser?.email
        if (snapshot.exists() && accountEmail != null && snapshot.getString("email") != accountEmail) {
            reference.update("email", accountEmail).await()
            snapshot = reference.get().await()
        }

        if (!snapshot.exists()) {
            throw NoSuchElementException(AppText.get(UiTextR.string.ui_your_profile_could_not_be_found_5d16b))
        }

        return snapshot.toProfileEntity(uid)
    }

    suspend fun updateUserData(
        uid: String,
        profileUser: UpdateRequest
    ): GenericEntity {
        firestore.collection(Constant.USERS_COLLECTION)
            .document(uid)
            .set(profileUser.toFirestoreMap(uid), SetOptions.merge())
            .await()

        return GenericEntity(
            status = 200,
            message = AppText.get(UiTextR.string.ui_profile_updated_successfully_6bd03)
        )
    }

    suspend fun createComment(
        commentRequest: CommentRequest
    ): CommentEntity {
        val userId = requireNotNull(auth.currentUser?.uid) { AppText.get(UiTextR.string.ui_sign_in_to_participate_36ec9) }
        require(userId == commentRequest.userId) { AppText.get(UiTextR.string.ui_your_session_changed_please_reopen_suggestions_24f66) }
        val comment = commentRequest.comment.trim()
        require(comment.isNotBlank() && comment.length <= DailyCommentPolicy.MAX_LENGTH) {
            AppText.get(UiTextR.string.ui_enter_between_1_and_1_s_characters_fa0ed, DailyCommentPolicy.MAX_LENGTH)
        }
        val commentRef = firestore.collection(Constant.COMMENTS_COLLECTION)
            .document(DailyCommentPolicy.documentId(userId, Instant.now()))

        firestore.runTransaction { transaction ->
            if (transaction.get(commentRef).exists()) throw DailyCommentLimitException()
            transaction.set(
                commentRef,
                hashMapOf(
                    COMMENT_ID_FIELD to commentRef.id,
                    USER_ID_FIELD to userId,
                    NAME_FIELD to commentRequest.name.valueOrDefault(),
                    LASTNAME_FIELD to commentRequest.lastname.valueOrDefault(),
                    IMAGE_FIELD to commentRequest.image.orEmpty(),
                    COMMENT_FIELD to comment,
                    CREATED_AT_FIELD to FieldValue.serverTimestamp(),
                    LIKES_FIELD to 0
                )
            )
        }.await()

        val snapshot = commentRef.get().await()

        return CommentEntity(
            status = 200,
            message = AppText.get(UiTextR.string.ui_comment_submitted_successfully_6761d),
            commentId = commentRef.id,
            data = snapshot.toCommentDataEntity()
        )
    }

    suspend fun getComments(
        limit: Int,
        lastTimestamp: Long? = null
    ): GetCommentEntity {
        var query: Query = firestore.collection(Constant.COMMENTS_COLLECTION)
            .orderBy(CREATED_AT_FIELD, Query.Direction.DESCENDING)
            .limit(limit.toLong())

        if (lastTimestamp != null) {
            query = query.startAfter(Timestamp(lastTimestamp, 0))
        }

        val snapshot = query.get().await()
        val comments = snapshot.documents.map { it.toGetCommentDataEntity() }
        val nextCursor = snapshot.documents
            .lastOrNull()
            ?.getTimestamp(CREATED_AT_FIELD)
            ?.seconds
            ?.takeIf { snapshot.size() >= limit }

        return GetCommentEntity(
            status = 200,
            comments = comments,
            nextPageCursor = nextCursor
        )
    }

    suspend fun hasCommentedToday(): Boolean {
        val userId = requireNotNull(auth.currentUser?.uid) { AppText.get(UiTextR.string.ui_sign_in_to_participate_36ec9) }
        return firestore.collection(Constant.COMMENTS_COLLECTION)
            .document(DailyCommentPolicy.documentId(userId, Instant.now()))
            .get(Source.SERVER).await().exists()
    }

    suspend fun getPost(): PostEntity {
        val snapshot = firestore.collection(Constant.POSTS_COLLECTION)
            .orderBy(CREATED_AT_FIELD, Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.toPostEntity()
    }

    suspend fun incrementLike(
        type: String,
        commentId: String,
        userId: String,
        increment: Boolean
    ): GenericEntity {
        val collection = type.toCollectionName()
        val idField = collection.toIdField()
        val document = findTargetDocument(collection, idField, commentId)
            ?: throw NoSuchElementException(AppText.get(UiTextR.string.ui_the_record_to_update_could_not_be_789a9))

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(document)
            val currentLikes = snapshot.getLong(LIKES_FIELD)?.toInt() ?: 0
            val likedBy = snapshot.getLikedByMap().toMutableMap()

            val alreadyLiked = likedBy[userId] == true
            val shouldIncrement = increment && !alreadyLiked
            val shouldDecrement = !increment && alreadyLiked

            if (shouldIncrement) {
                likedBy[userId] = true
                transaction.update(document, buildLikePayload(currentLikes + 1, likedBy))
            } else if (shouldDecrement) {
                likedBy.remove(userId)
                transaction.update(
                    document,
                    buildLikePayload((currentLikes - 1).coerceAtLeast(0), likedBy)
                )
            } else {
                // No se realiza ninguna actualización si el estado de like no cambia
                return@runTransaction
            }
        }.await()

        return GenericEntity(
            status = 200,
            message = AppText.get(UiTextR.string.ui_like_updated_successfully_7fa74)
        )
    }

    private suspend fun findTargetDocument(
        collection: String,
        idField: String,
        targetId: String
    ): DocumentReference? {
        val byDocumentId = firestore.collection(collection).document(targetId).get().await()
        if (byDocumentId.exists()) {
            return byDocumentId.reference
        }

        return firestore.collection(collection)
            .whereEqualTo(idField, targetId)
            .limit(1)
            .get()
            .await()
            .documents
            .firstOrNull()
            ?.reference
    }

    private fun buildLikePayload(
        likes: Int,
        likedBy: Map<String, Boolean>
    ): Map<String, Any> {
        return mapOf(
            LIKES_FIELD to likes,
            LIKED_BY_FIELD to likedBy
        )
    }

    private fun String.toCollectionName(): String {
        return when (lowercase()) {
            "post", "posts" -> Constant.POSTS_COLLECTION
            else -> Constant.COMMENTS_COLLECTION
        }
    }

    private fun String.toIdField(): String {
        return when (this) {
            Constant.POSTS_COLLECTION -> POST_ID_FIELD
            else -> COMMENT_ID_FIELD
        }
    }

    private companion object {
        const val COMMENT_ID_FIELD = "commentId"
        const val POST_ID_FIELD = "postId"
        const val USER_ID_FIELD = "userId"
        const val NAME_FIELD = "name"
        const val LASTNAME_FIELD = "lastname"
        const val IMAGE_FIELD = "image"
        const val COMMENT_FIELD = "comment"
        const val CREATED_AT_FIELD = "createdAt"
        const val LIKES_FIELD = "likes"
        const val LIKED_BY_FIELD = "likedBy"
    }
}
