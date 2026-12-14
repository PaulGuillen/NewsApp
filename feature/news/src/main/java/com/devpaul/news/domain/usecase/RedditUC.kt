package com.devpaul.news.domain.usecase

import com.devpaul.core_data.cache.ServiceRetryException
import com.devpaul.core_domain.entity.Defaults
import com.devpaul.core_domain.entity.error.ApiException
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppText
import com.devpaul.news.domain.entity.RedditEntity
import com.devpaul.news.domain.repository.NewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Factory

@Factory
class RedditUC(
    private val newsRepository: NewsRepository,
) : suspend (RedditUC.Params) -> ResultState<RedditEntity> {

    override suspend fun invoke(params: Params): ResultState<RedditEntity> {
        return try {
            withContext(Dispatchers.IO) {
                val response = newsRepository.redditService(params.country, refresh = params.refresh)

                val sortedNewsItems =
                    response.data.children
                        .sortedByDescending { it.data.createdUtc }

                val modifiedResponse =
                    response.copy(
                        data = response.data.copy(
                            children = sortedNewsItems
                        )
                    )

                ResultState.Success(modifiedResponse)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            val message = when {
                exception is ServiceRetryException -> newsQuotaMessage(exception.retryAt)
                exception is ApiException && exception.code == 403 ->
                    AppText.get(UiTextR.string.ui_reddit_is_not_allowing_news_requests_right_08f7c)
                exception is ApiException && exception.code == 429 ->
                    AppText.get(UiTextR.string.ui_reddit_received_too_many_requests_please_try_1fb6a)
                else -> AppText.get(UiTextR.string.ui_could_not_load_reddit_news_please_try_18f60)
            }
            ResultState.Error(message)
        }
    }

    data class Params(
        val country: String,
        val refresh: Boolean = false,
    )

    sealed class Failure : Defaults.CustomError() {
        data class RedditError(val error: HttpError<String>) : Failure()
    }

    sealed class Success {
        data class RedditSuccess(val reddit: RedditEntity) : Success()
    }
}
