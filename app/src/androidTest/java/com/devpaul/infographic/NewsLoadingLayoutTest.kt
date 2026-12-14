package com.devpaul.infographic

import android.content.res.Configuration
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.devpaul.core_data.Screen
import com.devpaul.core_platform.R as PlatformR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppLocalization
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.InfoXPeruTheme
import com.devpaul.news.data.datasource.mock.NewsMock
import com.devpaul.news.domain.entity.CountryEntity
import com.devpaul.news.domain.entity.CountryItemEntity
import com.devpaul.news.ui.news.NewsBody
import com.devpaul.news.ui.news.NewsHeader
import com.devpaul.news.ui.news.NewsUiState
import com.devpaul.news.ui.news.components.country.CountryCards
import com.devpaul.news.ui.news.components.news.NewsCard
import com.devpaul.shared.ui.components.atoms.skeleton.news.NewsItemSkeleton
import com.devpaul.shared.ui.components.atoms.skeleton.news.NewsLayoutMetrics
import com.devpaul.shared.ui.components.molecules.HomeBottomBar
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NewsLoadingLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val dark = mutableStateOf(false)
    private val scale = mutableStateOf(1f)
    private val peru = CountryItemEntity("pe", "", "Perú", "", "", "PE")
    private val countries = CountryEntity(200, "OK", listOf(
        peru, CountryItemEntity("mx", "", "México", "", "", "MX"),
        CountryItemEntity("ar", "", "Argentina", "", "", "AR"),
    ))

    private fun render(content: @Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            compose.activity.setContent {
                AppLocalization {
                    val configuration = Configuration(LocalConfiguration.current).apply {
                        uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                            if (dark.value) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                    }
                    CompositionLocalProvider(
                        LocalConfiguration provides configuration,
                        LocalDensity provides Density(LocalDensity.current.density, scale.value),
                    ) {
                        InfoXPeruTheme(darkTheme = dark.value) { Surface(content = content) }
                    }
                }
            }
        }
    }

    @Test
    fun countryLoadingKeepsLoadedSelectorBoundsWithLargeText() {
        val state = mutableStateOf<ResultState<CountryEntity>>(ResultState.Loading)
        render {
            CountryCards(Modifier.fillMaxWidth().padding(8.dp).testTag("countries"),
                state.value, peru, onCountrySelected = {})
        }
        for (night in listOf(false, true)) {
            for (fontScale in listOf(1f, 1.6f)) {
                compose.runOnIdle { dark.value = night; scale.value = fontScale; state.value = ResultState.Loading }
                val loading = compose.onNodeWithTag("countries").fetchSemanticsNode().boundsInRoot
                compose.runOnIdle { state.value = ResultState.Success(countries) }
                val ready = compose.onNodeWithTag("countries").fetchSemanticsNode().boundsInRoot
                assertEquals("Country strip height must not jump (dark=$night, scale=$fontScale)", loading.height, ready.height, 2f)
                assertEquals("Country strip width must not jump", loading.width, ready.width, 2f)
            }
        }
    }

    @Test
    fun articleSkeletonMatchesActualRowWithLargeText() {
        val loading = mutableStateOf(true)
        render {
            Column(Modifier.fillMaxWidth().testTag("article")) {
                if (loading.value) NewsItemSkeleton()
                else NewsCard(
                    modifier = Modifier.padding(horizontal = NewsLayoutMetrics.ItemOuterHorizontalPadding,
                        vertical = NewsLayoutMetrics.ItemOuterVerticalPadding),
                    context = LocalContext.current, title = "Headline\nSecond line", source = "Google",
                    category = "Economy", time = "1 min", url = "https://example.com/layout-test",
                    isSelected = false, onSelect = {},
                )
            }
        }
        for (night in listOf(false, true)) {
            for (fontScale in listOf(1f, 1.6f)) {
                compose.runOnIdle { dark.value = night; scale.value = fontScale; loading.value = true }
                val before = compose.onNodeWithTag("article").fetchSemanticsNode().boundsInRoot
                compose.runOnIdle { loading.value = false }
                val after = compose.onNodeWithTag("article").fetchSemanticsNode().boundsInRoot
                assertEquals("Article height must match its placeholder (dark=$night, scale=$fontScale)", before.height, after.height, 2f)
                assertEquals("Article width must match its placeholder", before.width, after.width, 2f)
            }
        }
    }

    @Test
    fun firstLoadHidesSourceChipsAndRefreshKeepsTheCountrySelector() {
        val state = mutableStateOf(NewsUiState())
        render {
            val nav = rememberNavController()
            val targets = remember { mutableStateMapOf<String, LayoutCoordinates>() }
            val context = LocalContext.current
            NavHost(navController = nav, startDestination = Screen.News.route) {
                composable(Screen.News.route) {
                    BaseContentLayout(
                        isBodyScrollable = false,
                        header = { NewsHeader() },
                        body = { NewsBody(context, state.value, {}, null, {}, targets) },
                        footer = { HomeBottomBar(nav) },
                    )
                }
            }
        }
        for (night in listOf(false, true)) {
            val theme = if (night) "dark" else "light"
            compose.runOnIdle { dark.value = night; state.value = NewsUiState() }
            compose.onNodeWithText("GOOGLE").assertDoesNotExist()
            compose.onNodeWithText("REDDIT").assertDoesNotExist()
            compose.onNodeWithText("DELTA").assertDoesNotExist()
            compose.onNodeWithText(AppText.get(PlatformR.string.select_country_to_see_news)).assertDoesNotExist()
            saveScreenshot("news_loading_$theme.png")
            compose.runOnIdle { state.value = NewsUiState(country = ResultState.Success(countries)) }
            compose.onNodeWithText(AppText.get(PlatformR.string.select_country_to_see_news)).assertDoesNotExist()
            compose.runOnIdle { state.value = state.value.copy(selectedCountry = peru) }
            saveScreenshot("news_countries_ready_$theme.png")
            compose.runOnIdle { state.value = state.value.copy(google = ResultState.Success(NewsMock().googleMock)) }
            compose.onNodeWithText("GOOGLE").assertDoesNotExist()
            compose.onNodeWithText("REDDIT").assertDoesNotExist()
            compose.onNodeWithText("DELTA").assertDoesNotExist()
            saveScreenshot("news_ready_$theme.png")
            compose.runOnIdle { state.value = state.value.copy(loadingNewsCountryId = peru.id) }
            compose.onNodeWithTag("news_refresh_skeleton").assertIsDisplayed()
            compose.onNodeWithText(peru.title.uppercase()).assertIsDisplayed()
            saveScreenshot("news_room_loading_$theme.png")
            compose.runOnIdle { state.value = state.value.copy(loadingNewsCountryId = null) }
            compose.onNodeWithTag("news_refresh_skeleton").assertDoesNotExist()
            compose.runOnIdle { state.value = state.value.copy(isNewsDetailLoading = true,
                refreshingCountryId = peru.id, refreshingSource = state.value.selectedSource) }
            compose.onNodeWithTag("news_refresh_skeleton").assertIsDisplayed()
            compose.onNodeWithText(peru.title.uppercase()).assertIsDisplayed()
            compose.onNodeWithText("GOOGLE").assertDoesNotExist()
            compose.onNodeWithText("REDDIT").assertDoesNotExist()
            compose.onNodeWithText("DELTA").assertDoesNotExist()
            compose.runOnIdle { state.value = state.value.copy(isNewsDetailLoading = false) }
            compose.onNodeWithTag("news_refresh_skeleton").assertDoesNotExist()

        }
    }

    private fun saveScreenshot(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "news-layout").apply { mkdirs() }
        File(directory, name).outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
