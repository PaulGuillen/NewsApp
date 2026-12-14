package com.devpaul.profile.ui.suggestions

import com.devpaul.core_data.serialization.Wrapper
import com.devpaul.core_data.serialization.fromJsonGeneric
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import com.devpaul.profile.data.datasource.dto.req.CommentRequest
import com.devpaul.profile.domain.entity.DailyCommentLimitException
import com.devpaul.profile.domain.entity.DailyCommentPolicy
import com.devpaul.profile.domain.entity.ProfileUserEntity
import com.devpaul.profile.domain.usecase.CreateCommentUC
import com.devpaul.profile.domain.usecase.GetCommentUC
import com.devpaul.profile.domain.usecase.GetPostUC
import com.devpaul.profile.domain.usecase.IncrementLikeUC
import com.google.gson.Gson
import kotlinx.coroutines.sync.Mutex
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class SuggestionViewModel(
    private val getPostUC: GetPostUC,
    private val getCommentUC: GetCommentUC,
    private val patchIncrementLike: IncrementLikeUC,
    private val createCommentUC: CreateCommentUC,
    private val dataStoreUseCase: DataStoreUseCase,
) : StatefulViewModel<SuggestionUiState, SuggestionUiIntent, SuggestionUiEvent>(
    defaultUIState = {
        SuggestionUiState()
    }
) {

    var profile: ProfileUserEntity? = null
    private val commentMutex = Mutex()
    private val paginationMutex = Mutex()

    init {
        SuggestionUiIntent.GetPost.execute()
        SuggestionUiIntent.GetComments(isNextPage = false).execute()
        SuggestionUiIntent.CheckDailyLimit.execute()
    }

    override suspend fun onUiIntent(intent: SuggestionUiIntent) {
        when (intent) {
            is SuggestionUiIntent.CheckDailyLimit -> launchIO { checkDailyLimit() }
            is SuggestionUiIntent.CreateComment -> launchIO {
                createComment(
                    userId = intent.userId,
                    name = intent.name,
                    lastname = intent.lastname,
                    image = intent.image,
                    comment = intent.comment,
                )
            }

            is SuggestionUiIntent.PatchIncrementLike -> launchIO {
                incrementLike(
                    type = intent.type,
                    commentId = intent.commentId,
                    userId = intent.userId,
                    increment = intent.increment,
                )
            }

            is SuggestionUiIntent.GetPost -> launchIO {
                fetchPost()
            }

            is SuggestionUiIntent.GetComments -> launchIO {
                fetchComments(intent.isNextPage)
            }

            is SuggestionUiIntent.NavigateBack -> navigationBack()
        }
    }

    suspend fun getProfileData() {
        val profileJson = dataStoreUseCase.getString("profile_data")
        val wrapper: Wrapper<ProfileUserEntity>? = profileJson
            ?.takeIf { it.isNotBlank() }
            ?.let { Gson().fromJsonGeneric(it) }
        profile = wrapper?.data

        updateUiStateOnMain {
            it.copy(profile = profile)
        }
    }

    private suspend fun createComment(
        userId: String,
        name: String,
        lastname: String,
        image: String,
        comment: String
    ) {
        if (!commentMutex.tryLock()) return
        try {
            if (comment.isBlank() || comment.trim().length > DailyCommentPolicy.MAX_LENGTH) {
                updateUiStateOnMain {
                    it.copy(createComment = ResultState.Error(AppText.get(UiTextR.string.ui_enter_between_1_and_1_s_characters_fa0ed, DailyCommentPolicy.MAX_LENGTH)))
                }
                return
            }
            updateUiStateOnMain { it.copy(createComment = ResultState.Loading) }

            val request = CommentRequest(
                userId = userId.trim(),
                name = name.trim(),
                lastname = lastname.trim(),
                image = image,
                comment = comment.trim(),
            )

            when (val result = createCommentUC.createComment(request)) {
                is Output.Success -> {
                    updateUiStateOnMain { uiState ->
                        uiState.copy(
                            createComment = ResultState.Success(result.data),
                            dailyLimit = ResultState.Success(true)
                        )
                    }
                }

                is Output.Failure -> {
                    val limitReached = generateSequence(result.error) { it.cause }
                        .any { it is DailyCommentLimitException }
                    updateUiStateOnMain { uiState ->
                        uiState.copy(
                            dailyLimit = if (limitReached) ResultState.Success(true) else uiState.dailyLimit,
                            createComment = ResultState.Error(
                                message = if (limitReached) DailyCommentLimitException().message.orEmpty()
                                else ERROR_CREATE_COMMENT
                            )
                        )
                    }
                }
            }
        } finally {
            commentMutex.unlock()
        }
    }

    private suspend fun checkDailyLimit() {
        val creationState = uiState.createComment
        when (val result = getCommentUC.hasCommentedToday()) {
            is Output.Success -> updateUiStateOnMain {
                if (it.createComment == creationState) {
                    it.copy(dailyLimit = ResultState.Success(result.data))
                } else it
            }
            is Output.Failure -> updateUiStateOnMain {
                it.copy(dailyLimit = ResultState.Error(AppText.get(UiTextR.string.ui_we_could_not_verify_your_daily_participation_62f85)))
            }
        }
    }

    private suspend fun incrementLike(
        type: String,
        commentId: String,
        userId: String,
        increment: Boolean,
    ) {
        updateUiStateOnMain { it.copy(incrementLike = ResultState.Loading) }

        when (
            val result = patchIncrementLike.incrementLike(
                type = type,
                commentId = commentId,
                userId = userId,
                increment = increment
            )
        ) {
            is Output.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(incrementLike = ResultState.Success(result.data))
                }
            }

            is Output.Failure -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        incrementLike = ResultState.Error(
                            message = result.error.message ?: ERROR_INCREMENT_LIKE
                        )
                    )
                }
            }
        }
    }

    private suspend fun fetchPost() {
        updateUiStateOnMain { it.copy(posts = ResultState.Loading) }

        when (val result = getPostUC.getPost()) {
            is Output.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(posts = ResultState.Success(result.data))
                }
            }

            is Output.Failure -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        posts = ResultState.Error(
                            message = result.error.message ?: ERROR_GET_POSTS
                        )
                    )
                }
            }
        }
    }

    private suspend fun fetchComments(isNextPage: Boolean = false) {
        if (isNextPage) {
            if (!paginationMutex.tryLock()) return
        } else {
            paginationMutex.lock()
        }
        try {
            val cursor = uiState.nextPageCursor
            if (isNextPage && cursor == null) return
            updateUiStateOnMain { it.copy(isLoadingMore = true) }

            when (
                val result = getCommentUC.getComments(
                    limit = 10,
                    lastTimestamp = if (isNextPage) cursor else null
                )
            ) {
                is Output.Success -> {
                    val oldList = if (isNextPage) {
                        (uiState.getComments as? ResultState.Success)?.response?.comments.orEmpty()
                    } else {
                        emptyList()
                    }
                    val newList = (oldList + result.data.comments).distinctBy { it.id.ifBlank { it.commentId } }
                    val newCursor = result.data.nextPageCursor

                    updateUiStateOnMain { state ->
                        state.copy(
                            getComments = ResultState.Success(
                                result.data.copy(comments = newList)
                            ),
                            nextPageCursor = newCursor,
                            isLoadingMore = false
                        )
                    }
                }

                is Output.Failure -> {
                    updateUiStateOnMain { state ->
                        state.copy(
                            isLoadingMore = false,
                            getComments = if (!isNextPage) {
                                ResultState.Error(result.error.message ?: ERROR_GET_COMMENTS)
                            } else {
                                state.getComments
                            }
                        )
                    }
                }
            }
        } finally {
            paginationMutex.unlock()
        }
    }

    private fun navigationBack() {
        SuggestionUiEvent.NavigationBack.send()
    }

    private companion object {
        val ERROR_CREATE_COMMENT get() = AppText.get(UiTextR.string.ui_we_could_not_send_your_comment_check_da278)
        val ERROR_INCREMENT_LIKE get() = AppText.get(UiTextR.string.ui_we_could_not_update_your_reaction_90a65)
        val ERROR_GET_POSTS get() = AppText.get(UiTextR.string.ui_we_could_not_load_posts_539d5)
        val ERROR_GET_COMMENTS get() = AppText.get(UiTextR.string.ui_we_could_not_load_comments_8409f)
    }
}
