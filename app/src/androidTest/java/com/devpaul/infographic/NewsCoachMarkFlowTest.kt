package com.devpaul.infographic

import androidx.test.platform.app.InstrumentationRegistry
import com.devpaul.core_data.DefaultOutput
import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.core_data.util.Constant
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_domain.use_case.DataStoreUseCase
import com.devpaul.news.data.datasource.mock.NewsMock
import com.devpaul.news.domain.entity.CountryEntity
import com.devpaul.news.domain.entity.CountryItemEntity
import com.devpaul.news.domain.entity.DeltaProjectDataEntity
import com.devpaul.news.domain.entity.GoogleEntity
import com.devpaul.news.domain.entity.RedditEntity
import com.devpaul.news.domain.repository.NewsRepository
import com.devpaul.news.domain.usecase.CountryUC
import com.devpaul.news.domain.usecase.DeltaProjectUC
import com.devpaul.news.domain.usecase.GoogleUC
import com.devpaul.news.domain.usecase.RedditUC
import com.devpaul.news.ui.news.NewsUiIntent
import com.devpaul.news.ui.news.NewsViewModel
import com.devpaul.shared.ui.components.organisms.sourceselector.Source
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsCoachMarkFlowTest {
    @Test fun everyCountryLoadsGoogleAndOtherSourcesAreDisabled() = runBlocking {
        val repository = FakeRepository()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = NewsViewModel(ServiceCache(context), CountryUC(repository), GoogleUC(repository),
            DeltaProjectUC(repository), RedditUC(repository), FakePreferences())
        val countries = listOf(repository.country, repository.country.copy(id = "another-country", category = "__other_test__"))
        for (country in countries) {
            model.onUiIntent(NewsUiIntent.SelectCountry(country, userInitiated = false))
            model.onUiIntent(NewsUiIntent.SelectSource(Source.REDDIT))
            model.onUiIntent(NewsUiIntent.SelectSource(Source.DELTA))
            assertEquals(Source.GOOGLE, model.uiState.selectedSource)
        }
        assertEquals(countries.map { it.category }, repository.googleRequests)
    }

    @Test fun guidePersistsOnlyAfterCompletionAndCanBeReopened() = runBlocking {
        val repository = FakeRepository()
        val preferences = FakePreferences()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = NewsViewModel(ServiceCache(context), CountryUC(repository), GoogleUC(repository),
            DeltaProjectUC(repository), RedditUC(repository), preferences)
        model.onUiIntent(NewsUiIntent.GetCountries)
        assertTrue(model.uiState.showCoachMark)
        assertFalse(preferences.completed)
        model.onUiIntent(NewsUiIntent.SelectCountry(repository.country, userInitiated = false))
        assertEquals(0, model.uiState.coachMarkStepIndex)
        assertFalse(preferences.completed)
        model.onUiIntent(NewsUiIntent.NextCoachMark)
        assertFalse(model.uiState.showCoachMark)
        assertTrue(preferences.completed)
        model.onUiIntent(NewsUiIntent.ShowCoachMark)
        assertTrue(model.uiState.showCoachMark)
        assertEquals(0, model.uiState.coachMarkStepIndex)
        model.onUiIntent(NewsUiIntent.SkipCoachMark)
        assertFalse(model.uiState.showCoachMark)
    }

    private class FakePreferences : DataStoreUseCase {
        var completed = false
        override fun getBoolean(key: String?): Boolean = completed
        override fun setValue(key: String?, value: Boolean?) {
            assertEquals(Constant.NEWS_COACHMARK_SHOWN_KEY, key)
            completed = value == true
        }
    }

    private class FakeRepository : NewsRepository {
        val googleRequests = mutableListOf<String>()
        val country = CountryItemEntity("guide-test", "", "Perú", "__guide_test__", "", "PE")
        override suspend fun countryService() = CountryEntity(200, "OK", listOf(country))
        override suspend fun googleService(q: String, hl: String, refresh: Boolean): DefaultOutput<GoogleEntity> {
            googleRequests.add(q)
            return Output.Success(NewsMock().googleMock)
        }
        override suspend fun redditService(country: String, refresh: Boolean): RedditEntity = error("Reddit must not be called")
        override suspend fun deltaProjectService(q: String, mode: String, format: String, refresh: Boolean): DeltaProjectDataEntity =
            error("Not used")
    }
}
