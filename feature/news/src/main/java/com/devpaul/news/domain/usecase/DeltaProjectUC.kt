package com.devpaul.news.domain.usecase

import com.devpaul.core_data.cache.ServiceRetryException
import com.devpaul.core_domain.entity.Defaults
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppText
import com.devpaul.news.domain.entity.Article
import com.devpaul.news.domain.entity.DeltaProjectDataEntity
import com.devpaul.news.domain.repository.NewsRepository
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Factory

@Factory
class DeltaProjectUC(
    private val newsRepository: NewsRepository,
) : suspend (DeltaProjectUC.Params) -> ResultState<DeltaProjectDataEntity> {

    override suspend fun invoke(params: Params): ResultState<DeltaProjectDataEntity> {
        return try {
            withContext(Dispatchers.IO) {
                val response = newsRepository.deltaProjectService(
                    q = params.q,
                    mode = params.mode,
                    format = params.format,
                    refresh = params.refresh,
                )

                val validArticles = filterValidArticles(response.articles)
                val sortedArticles = sortArticlesByDate(validArticles)

                if (sortedArticles.isNotEmpty()) {
                    ResultState.Success(
                        DeltaProjectDataEntity(sortedArticles)
                    )
                } else {
                    ResultState.Error(AppText.get(UiTextR.string.ui_no_valid_articles_were_found_c11ae))
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (limited: ServiceRetryException) {
            ResultState.Error(newsQuotaMessage(limited.retryAt))
        } catch (exception: Exception) {
            ResultState.Error(AppText.get(UiTextR.string.ui_could_not_load_delta_news_please_try_f44bc))
        }
    }

    data class Params(
        val q: String,
        val mode: String,
        val format: String,
        val refresh: Boolean = false,
    )

    sealed class Failure : Defaults.CustomError() {
        data class DeltaProjectError(val error: HttpError<String>) : Failure()
    }

    sealed class Success {
        data class DeltaProjectSuccess(val deltaProject: DeltaProjectDataEntity) : Success()
    }

    private fun filterValidArticles(articles: List<Article>): List<Article> {
        return articles.filter { it.isValid() }
    }

    private fun Article.isValid(): Boolean {
        return title.isNotBlank() ||
                socialImage.isNotBlank() ||
                seenDate.isNotBlank() ||
                domain.isNotBlank()
    }

    private fun sortArticlesByDate(articles: List<Article>): List<Article> {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssX")
        return articles.sortedByDescending {
            ZonedDateTime.parse(it.seenDate, dateFormatter)
        }
    }
}
