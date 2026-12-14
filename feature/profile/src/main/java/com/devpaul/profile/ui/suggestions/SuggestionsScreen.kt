package com.devpaul.profile.ui.suggestions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import com.devpaul.core_data.util.Constant
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppText
import com.devpaul.profile.domain.entity.DailyCommentPolicy
import com.devpaul.profile.ui.components.rememberProfileUiColors
import com.devpaul.profile.ui.suggestions.components.CommentScreen
import com.devpaul.profile.ui.suggestions.components.PostScreen
import com.devpaul.shared.ui.components.atoms.base.ScreenLoading
import com.devpaul.shared.ui.components.atoms.base.image.ProfileImagePicker
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.BaseScreenWithState
import java.time.Instant
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

@Composable
fun SuggestionsScreen(navController: NavHostController) {
    val viewModel: SuggestionViewModel = koinViewModel()

    LaunchedEffect(Unit) {
        while (true) {
            delay(DailyCommentPolicy.millisUntilNextDay(Instant.now()) + 1000)
            viewModel.executeUiIntent(SuggestionUiIntent.CheckDailyLimit)
        }
    }

    BaseScreenWithState(
        lifecycle = { event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.executeUiIntent(SuggestionUiIntent.CheckDailyLimit)
            }
        },
        viewModel = viewModel,
        onInit = { _, _ -> viewModel.getProfileData() },
        onUiEvent = { event, _ ->
            when (event) {
                is SuggestionUiEvent.NavigationBack -> navController.popBackStack()
            }
        },
        navController = navController,
    ) { _, uiState, onIntent, showSnackBar, _ ->
        SuggestionContent(
            uiState = uiState,
            showSnackBar = showSnackBar,
            onIntent = onIntent,
        )
    }
}

@Composable
fun SuggestionContent(
    uiState: SuggestionUiState,
    showSnackBar: (String) -> Unit,
    onIntent: (SuggestionUiIntent) -> Unit,
) {
    val colors = rememberProfileUiColors()
    var commentText by rememberSaveable { mutableStateOf("") }
    val createCommentState = uiState.createComment

    LaunchedEffect(createCommentState) {
        if (createCommentState is ResultState.Success) {
            commentText = ""
            onIntent(SuggestionUiIntent.GetComments(isNextPage = false))
        }
    }

    when (createCommentState) {
        is ResultState.Loading -> ScreenLoading()
        else -> Unit
    }

    BaseContentLayout(
        isBodyScrollable = false,
        body = {
            Surface(color = colors.background) {
                CommentsBody(
                    uiState = uiState,
                    onIntent = onIntent
                )
            }
        },
        footer = {
            CommentsFooter(
                uiState = uiState,
                commentText = commentText,
                onCommentChange = { commentText = it },
                onRetryDailyLimit = { onIntent(SuggestionUiIntent.CheckDailyLimit) },
                onSendClick = {
                    if (commentText.isNotBlank()) {
                        onIntent(
                            SuggestionUiIntent.CreateComment(
                                userId = uiState.profile?.id ?: "",
                                name = uiState.profile?.name ?: "",
                                lastname = uiState.profile?.lastname ?: "",
                                image = uiState.profile?.image ?: "",
                                comment = commentText
                            )
                        )
                    }
                }
            )
        }
    )
}

@Composable
fun CommentsBody(
    uiState: SuggestionUiState,
    onIntent: (SuggestionUiIntent) -> Unit
) {
    val colors = rememberProfileUiColors()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PostScreen(
            post = uiState.posts,
            userId = uiState.profile?.id.orEmpty(),
            onLikeClick = { post, increment ->
                onIntent(
                    SuggestionUiIntent.PatchIncrementLike(
                        type = "post",
                        commentId = post.postId.orEmpty(),
                        userId = uiState.profile?.id.orEmpty(),
                        increment = increment
                    )
                )
            },
            onBackClick = {
                onIntent(SuggestionUiIntent.NavigateBack)
            }
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = colors.outline
        )

        CommentScreen(
            comment = uiState.getComments,
            isLoadingMore = uiState.isLoadingMore,
            onLoadMore = {
                onIntent(SuggestionUiIntent.GetComments(isNextPage = true))
            }
        )
    }
}

@Composable
fun CommentsFooter(
    uiState: SuggestionUiState,
    commentText: String,
    onCommentChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onRetryDailyLimit: () -> Unit = {},
) {
    val colors = rememberProfileUiColors()
    val canParticipate = (uiState.dailyLimit as? ResultState.Success)?.response == false &&
        uiState.createComment !is ResultState.Loading && uiState.profile != null

    Column(modifier = Modifier.padding(8.dp)) {
        Text(
            text = when (val dailyLimit = uiState.dailyLimit) {
                is ResultState.Success -> if (dailyLimit.response) {
                    AppText.get(UiTextR.string.ui_thank_you_for_participating_you_can_write_341c5)
                } else AppText.get(UiTextR.string.ui_one_suggestion_or_comment_per_day_per_00360)
                is ResultState.Error -> dailyLimit.message
                else -> AppText.get(UiTextR.string.ui_checking_today_s_participation_88510)
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryText,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (uiState.dailyLimit is ResultState.Error) {
            androidx.compose.material3.TextButton(onClick = { onRetryDailyLimit() }) {
                Text(AppText.get(UiTextR.string.retry))
            }
        }
        (uiState.createComment as? ResultState.Error)?.let { error ->
            Text(error.message, color = MaterialTheme.colorScheme.error)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.outline),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                val profile = uiState.profile ?: return@Row

                ProfileImagePicker(
                    defaultImageUrl = Constant.URL_IMAGE,
                    base64Image = profile.image,
                    modifier = Modifier.size(42.dp),
                    isCircular = true,
                    showDialogOnClick = false,
                    onImageSelected = { _, _ -> }
                )

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    enabled = canParticipate,
                    maxLines = 4,
                    value = commentText,
                    onValueChange = { if (it.length <= DailyCommentPolicy.MAX_LENGTH) onCommentChange(it) },
                    placeholder = { Text(AppText.get(UiTextR.string.ui_share_your_suggestion_59e36)) },
                    supportingText = { Text("${commentText.length}/${DailyCommentPolicy.MAX_LENGTH}") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = colors.primaryText,
                        unfocusedTextColor = colors.primaryText,
                        cursorColor = colors.accent,
                        focusedPlaceholderColor = colors.secondaryText,
                        unfocusedPlaceholderColor = colors.secondaryText
                    )
                )

                IconButton(
                    onClick = onSendClick,
                    enabled = canParticipate && commentText.isNotBlank()
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = AppText.get(UiTextR.string.ui_send_a91a9),
                        tint = colors.accent
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SuggestionsScreenPreview() {
    SuggestionContent(
        uiState = SuggestionUiState(),
        showSnackBar = {},
        onIntent = {}
    )
}
