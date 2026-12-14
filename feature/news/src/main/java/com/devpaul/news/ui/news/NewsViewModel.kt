package com.devpaul.news.ui.news

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.core_data.cache.ServiceRetryException
import com.devpaul.core_data.util.Constant
import com.devpaul.core_domain.entity.Defaults
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import com.devpaul.news.domain.entity.CountryItemEntity
import com.devpaul.news.domain.entity.DeltaProjectDataEntity
import com.devpaul.news.domain.entity.GoogleEntity
import com.devpaul.news.domain.entity.RedditEntity
import com.devpaul.news.domain.usecase.CountryUC
import com.devpaul.news.domain.usecase.DeltaProjectUC
import com.devpaul.news.domain.usecase.GoogleUC
import com.devpaul.news.domain.usecase.RedditUC
import com.devpaul.news.domain.usecase.newsQuotaMessage
import com.devpaul.shared.ui.components.organisms.sourceselector.Source
import kotlinx.coroutines.delay
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class NewsViewModel(
    private val cache: ServiceCache,
    private val countryUC: CountryUC,
    private val googleUC: GoogleUC,
    private val deltaProjectUC: DeltaProjectUC,
    private val redditUC: RedditUC,
    private val dataStoreUseCase: DataStoreUseCase,
) : StatefulViewModel<NewsUiState, NewsUiIntent, NewsUiEvent>(
    defaultUIState = {
        NewsUiState()
    }
) {

    private val _selectedUrl = mutableStateOf<String?>(null)
    val selectedUrl: State<String?> get() = _selectedUrl
    private var coachMarkChecked = false
    private var googleLoadVersion = 0L

    init {
        NewsUiIntent.GetCountries.execute()
    }

    override suspend fun onUiIntent(intent: NewsUiIntent) {
        when (intent) {
            is NewsUiIntent.GetCountries -> fetchCountry()
            is NewsUiIntent.SelectCountry -> selectCountry(intent.country, intent.userInitiated)
            is NewsUiIntent.SelectSource -> selectSource(intent.source)
            is NewsUiIntent.RetrySelectedSource -> retrySelectedSource()
            is NewsUiIntent.ShowCoachMark -> updateUiStateOnMain { it.copy(showCoachMark = true, coachMarkStepIndex = 0) }
            is NewsUiIntent.NextCoachMark -> nextCoachMark()
            is NewsUiIntent.SkipCoachMark -> skipCoachMark()
            is NewsUiIntent.CoachMarkCountryCompleted -> nextCoachMark()
            is NewsUiIntent.CoachMarkSourceCompleted -> skipCoachMark()
        }
    }

    private suspend fun fetchCountry() {
        updateUiStateOnMain { it.copy(country = ResultState.Loading) }

        when (val result = countryUC.countryService()) {
            is Output.Success -> {
                updateUiStateOnMain {
                    it.copy(country = ResultState.Success(result.data))
                }

                if (coachMarkChecked) return
                coachMarkChecked = true

                val alreadyShown = dataStoreUseCase.getBoolean(Constant.NEWS_COACHMARK_SHOWN_KEY) == true

                if (!alreadyShown) {
                    updateUiStateOnMain {
                        it.copy(
                            showCoachMark = true,
                            coachMarkStepIndex = 0,
                        )
                    }
                }
            }

            is Output.Failure -> {
                updateUiStateOnMain {
                    it.copy(
                        country = ResultState.Error(message = result.error.message ?: ERROR_COUNTRY)
                    )
                }
            }
        }
    }

    private suspend fun selectCountry(country: CountryItemEntity, userInitiated: Boolean) {
        if (uiState.selectedCountry?.id == country.id) {
            if (userInitiated && uiState.showCoachMark && uiState.coachMarkStepIndex == 0) nextCoachMark()
            return
        }
        updateUiStateOnMain {
            it.copy(
                selectedCountry = country,
                selectedSource = Source.GOOGLE,
                google = ResultState.Loading,
                reddit = ResultState.Idle,
                deltaProject = ResultState.Idle
            )
        }

        if (userInitiated && uiState.showCoachMark && uiState.coachMarkStepIndex == 0) {
            onUiIntent(NewsUiIntent.CoachMarkCountryCompleted)
        }

        fetchGoogleNews(country)
    }

    private suspend fun selectSource(source: Source) {
        if (source != Source.GOOGLE) return
        updateUiStateOnMain {
            it.copy(selectedSource = source)
        }

        val country = uiState.selectedCountry ?: return

        when (source) {
            Source.GOOGLE -> {
                if (uiState.google !is ResultState.Success) {
                    fetchGoogleNews(country)
                }
            }

            Source.REDDIT -> {
                if (uiState.reddit !is ResultState.Success) {
                    fetchRedditNews(country)
                }
            }

            Source.DELTA -> {
                if (uiState.deltaProject !is ResultState.Success) {
                    fetchDeltaNews(country)
                }
            }
        }

        if (uiState.showCoachMark && uiState.coachMarkStepIndex == 1) {
            onUiIntent(NewsUiIntent.CoachMarkSourceCompleted)
        }
    }

    private suspend fun retrySelectedSource() {
        if (uiState.isNewsDetailLoading) return
        val country = uiState.selectedCountry ?: return
        val source = uiState.selectedSource
        updateUiStateOnMain { it.copy(isNewsDetailLoading = true,
            refreshingCountryId = country.id, refreshingSource = source) }
        try {
            when (source) {
                Source.GOOGLE -> fetchGoogleNews(country, refresh = true)
                Source.REDDIT -> fetchRedditNews(country, refresh = true)
                Source.DELTA -> fetchDeltaNews(country, refresh = true)
            }
        } finally {
            updateUiStateOnMain { it.copy(isNewsDetailLoading = false,
                refreshingCountryId = null, refreshingSource = null) }
        }
    }

    private suspend fun fetchGoogleNews(country: CountryItemEntity, refresh: Boolean = false) {
        val loadVersion = ++googleLoadVersion
        val startedAt = System.nanoTime()
        updateUiStateOnMain { it.copy(loadingNewsCountryId = country.id) }
        try {
            if (!refresh) cache.peek("news:google:${country.category}:$GOOGLE_LANG", GoogleEntity::class.java)?.let { saved ->
                if (googleLoadVersion != loadVersion || uiState.selectedCountry?.id != country.id) return
                updateUiStateOnMain { it.copy(google = ResultState.Success(saved)) }
            }
            updateUiStateOnMain { if (it.google is ResultState.Success) it else it.copy(google = ResultState.Loading) }
            val result = googleUC(
                GoogleUC.Params(
                    q = country.category,
                    hl = GOOGLE_LANG,
                    refresh = refresh,
                )
            )
            if (googleLoadVersion != loadVersion || uiState.selectedCountry?.id != country.id) return
            result.onSuccessful {
                    when (it) {
                        is GoogleUC.Success.GoogleSuccess -> {
                            updateUiStateOnMain { uiState ->
                                uiState.copy(google = ResultState.Success(it.google))
                            }
                        }
                    }
                }
                .onFailure { failure ->
                    val message = when (failure) {
                        is Defaults.UnknownError -> (failure.throwable as? ServiceRetryException)?.let {
                            newsQuotaMessage(it.retryAt)
                        } ?: ERROR_GOOGLE
                        is GoogleUC.Failure.GoogleError ->
                            failure.error.apiErrorResponse?.message ?: ERROR_GOOGLE
                        else -> ERROR_GOOGLE
                    }
                    updateUiStateOnMain { uiState ->
                        uiState.copy(google = ResultState.Error(message))
                    }
                }
        } finally {
            if (googleLoadVersion == loadVersion) {
                // Keep a cached load visible for a short moment to avoid a one-frame flash.
                val elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000L
                delay((300L - elapsedMillis).coerceAtLeast(0L))
                if (googleLoadVersion == loadVersion) {
                    updateUiStateOnMain { it.copy(loadingNewsCountryId = null) }
                }
            }
        }
    }

    private suspend fun fetchDeltaNews(country: CountryItemEntity, refresh: Boolean = false) {
        if (!refresh) cache.peek("news:delta:${country.category}:$DELTA_MODE:$DELTA_FORMAT", DeltaProjectDataEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(deltaProject = ResultState.Success(saved)) }
        }
        updateUiStateOnMain {
            if (it.deltaProject is ResultState.Success) it else it.copy(deltaProject = ResultState.Loading)
        }

        val result = deltaProjectUC(
            params = DeltaProjectUC.Params(
                q = country.category,
                mode = DELTA_MODE,
                format = DELTA_FORMAT,
                refresh = refresh,
            )
        )

        if (uiState.selectedCountry?.id != country.id) return
        when (result) {

            is ResultState.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        deltaProject = ResultState.Success(result.response)
                    )
                }
            }

            is ResultState.Error -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        deltaProject = ResultState.Error(result.message)
                    )
                }
            }

            else -> {}
        }
    }

    private suspend fun fetchRedditNews(country: CountryItemEntity, refresh: Boolean = false) {
        if (!refresh) cache.peek("news:reddit:${country.category}", RedditEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(reddit = ResultState.Success(saved)) }
        }
        updateUiStateOnMain { if (it.reddit is ResultState.Success) it else it.copy(reddit = ResultState.Loading) }
        val result = redditUC(
            RedditUC.Params(
                country = country.category,
                refresh = refresh,
            )
        )
        if (uiState.selectedCountry?.id != country.id) return
        when (result) {
            is ResultState.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(reddit = ResultState.Success(result.response))
                }
            }

            is ResultState.Error -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(reddit = ResultState.Error(result.message))
                }
            }

            else -> {}
        }
    }

    fun selectUrl(url: String) {
        _selectedUrl.value = url
    }

    suspend fun nextCoachMark() {
        if (!uiState.showCoachMark) return
        skipCoachMark()
    }

    suspend fun skipCoachMark() {
        dataStoreUseCase.setValue(Constant.NEWS_COACHMARK_SHOWN_KEY, true)
        updateUiStateOnMain { it.copy(showCoachMark = false) }
    }

    companion object {
        const val PAGE_SIZE = 10
        const val GOOGLE_LANG = "es"
        const val DELTA_MODE = "ArtList"
        const val DELTA_FORMAT = "json"
        val ERROR_COUNTRY get() = AppText.get(UiTextR.string.ui_could_not_load_sections_7951d)
        val ERROR_GOOGLE get() = AppText.get(UiTextR.string.ui_could_not_load_google_news_cd497)
    }
}
