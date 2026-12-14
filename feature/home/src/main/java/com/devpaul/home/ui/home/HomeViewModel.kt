package com.devpaul.home.ui.home

import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.core_domain.entity.Output
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.lifecycle.StatefulViewModel
import com.devpaul.core_platform.localization.AppText
import com.devpaul.home.domain.entity.DollarQuoteEntity
import com.devpaul.home.domain.entity.HolidayAlertEntity
import com.devpaul.home.domain.entity.SeasonEntity
import com.devpaul.home.domain.entity.SectionEntity
import com.devpaul.home.domain.entity.SunatExchangeRateEntity
import com.devpaul.home.domain.entity.UITEntity
import com.devpaul.home.domain.usecase.DollarQuoteUC
import com.devpaul.home.domain.usecase.HolidayAlertUC
import com.devpaul.home.domain.usecase.SeasonUC
import com.devpaul.home.domain.usecase.SectionUC
import com.devpaul.home.domain.usecase.SunatExchangeRateUC
import com.devpaul.home.domain.usecase.UITValueUC
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val cache: ServiceCache,
    private val dollarQuoteUC: DollarQuoteUC,
    private val uitValueUC: UITValueUC,
    private val sectionUC: SectionUC,
    private val holidayAlertUC: HolidayAlertUC,
    private val seasonUC: SeasonUC,
    private val sunatExchangeRateUC: SunatExchangeRateUC,
) : StatefulViewModel<HomeUiState, HomeUiIntent, HomeUiEvent>(
    defaultUIState = {
        HomeUiState()
    }
) {
    init {
        HomeUiIntent.GetHomeServices.execute()
    }

    override suspend fun onUiIntent(intent: HomeUiIntent) {
        when (intent) {
            is HomeUiIntent.GetHomeServices -> {
                restoreSavedHome()
                launchConcurrentRequests(
                    { fetchDollarQuote() },
                    { fetchUit() },
                    { fetchSeason() },
                    { fetchHolidayAlert() },
                    { fetchSunatExchangeRate() },
                    { fetchSection() }
                )
            }

            is HomeUiIntent.GetDollarQuote -> launchIO { fetchDollarQuote() }
            is HomeUiIntent.GetUITValue -> launchIO { fetchUit() }
            is HomeUiIntent.GetSections -> launchIO { fetchSection() }
            is HomeUiIntent.ShowEmergencySheet -> showEmergencySheet()
            is HomeUiIntent.HideEmergencySheet -> hideEmergencySheet()
            is HomeUiIntent.DialEmergency -> dialEmergency(intent.number)
        }
    }

    private suspend fun restoreSavedHome() {
        cache.peek("home:dollar", DollarQuoteEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(dollarQuote = ResultState.Success(saved)) }
        }
        cache.peek("home:uit", UITEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(uitValue = ResultState.Success(saved)) }
        }
        cache.peek("home:season", SeasonEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(season = ResultState.Success(saved)) }
        }
        cache.peek("home:holiday", HolidayAlertEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(holidayAlert = ResultState.Success(saved)) }
        }
        cache.peek("home:sunat", SunatExchangeRateEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(sunatExchangeRate = ResultState.Success(saved)) }
        }
        cache.peek("home:sections", SectionEntity::class.java)?.let { saved ->
            updateUiStateOnMain { it.copy(section = ResultState.Success(saved)) }
        }
    }

    private suspend fun fetchDollarQuote() {
        updateUiStateOnMain { if (it.dollarQuote is ResultState.Success) it else it.copy(dollarQuote = ResultState.Loading) }
        val result = dollarQuoteUC()
        result.handleNetworkDefault()
            .onSuccessful {
                when (it) {
                    is DollarQuoteUC.Success.DollarQuoteSuccess -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(dollarQuote = ResultState.Success(it.dollarQuote))
                        }
                    }
                }
            }
            .onFailure<DollarQuoteUC.Failure> {
                when (it) {
                    is DollarQuoteUC.Failure.DollarQuoteError -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(
                                dollarQuote = ResultState.Error(
                                    message = it.error.apiErrorResponse?.message
                                        ?: AppText.get(UiTextR.string.ui_could_not_load_the_dollar_value_9ad51)
                                )
                            )
                        }
                    }
                }
            }
    }

    private suspend fun fetchHolidayAlert() {
        updateUiStateOnMain { if (it.holidayAlert is ResultState.Success) it else it.copy(holidayAlert = ResultState.Loading) }
        val result = holidayAlertUC()
        result.handleNetworkDefault()
            .onSuccessful {
                when (it) {
                    is HolidayAlertUC.Success.HolidayAlertSuccess -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(holidayAlert = ResultState.Success(it.holidayAlert))
                        }
                    }
                }
            }
            .onFailure<HolidayAlertUC.Failure> {
                when (it) {
                    is HolidayAlertUC.Failure.HolidayAlertError -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(
                                holidayAlert = ResultState.Error(
                                    message = it.error.apiErrorResponse?.message
                                        ?: AppText.get(UiTextR.string.ui_could_not_load_the_holiday_alert_51a04)
                                )
                            )
                        }
                    }
                }
            }
    }

    private suspend fun fetchSunatExchangeRate() {
        updateUiStateOnMain { if (it.sunatExchangeRate is ResultState.Success) it else it.copy(sunatExchangeRate = ResultState.Loading) }
        val result = sunatExchangeRateUC()
        result.handleNetworkDefault()
            .onSuccessful {
                when (it) {
                    is SunatExchangeRateUC.Success.SunatExchangeRateSuccess -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(sunatExchangeRate = ResultState.Success(it.exchangeRate))
                        }
                    }
                }
            }
            .onFailure<SunatExchangeRateUC.Failure> {
                when (it) {
                    is SunatExchangeRateUC.Failure.SunatExchangeRateError -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(
                                sunatExchangeRate = ResultState.Error(
                                    message = it.error.apiErrorResponse?.message
                                        ?: AppText.get(UiTextR.string.ui_could_not_load_sunat_exchange_rates_b6d8e)
                                )
                            )
                        }
                    }
                }
            }
    }

    private suspend fun fetchUit() {
        updateUiStateOnMain { if (it.uitValue is ResultState.Success) it else it.copy(uitValue = ResultState.Loading) }
        val result = uitValueUC()
        result.handleNetworkDefault()
            .onSuccessful {
                when (it) {
                    is UITValueUC.Success.UITSuccess -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(uitValue = ResultState.Success(it.uit))
                        }
                    }
                }
            }
            .onFailure<UITValueUC.Failure> {
                when (it) {
                    is UITValueUC.Failure.UITError -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(
                                uitValue = ResultState.Error(
                                    message = it.error.apiErrorResponse?.message
                                        ?: AppText.get(UiTextR.string.ui_could_not_load_the_uit_value_eb626)
                                )
                            )
                        }
                    }
                }
            }
    }

    private suspend fun fetchSeason() {
        updateUiStateOnMain { if (it.season is ResultState.Success) it else it.copy(season = ResultState.Loading) }
        val result = seasonUC()
        result.handleNetworkDefault()
            .onSuccessful {
                when (it) {
                    is SeasonUC.Success.SeasonSuccess -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(season = ResultState.Success(it.season))
                        }
                    }
                }
            }
            .onFailure<SeasonUC.Failure> {
                when (it) {
                    is SeasonUC.Failure.SeasonError -> {
                        updateUiStateOnMain { uiState ->
                            uiState.copy(
                                season = ResultState.Error(
                                    message = it.error.apiErrorResponse?.message
                                        ?: AppText.get(UiTextR.string.ui_could_not_load_seasons_5ec9a)
                                )
                            )
                        }
                    }
                }
            }
    }

    private suspend fun fetchSection() {
        updateUiStateOnMain { if (it.section is ResultState.Success) it else it.copy(section = ResultState.Loading) }

        when (val result = sectionUC.sectionService()) {
            is Output.Success -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(section = ResultState.Success(result.data))
                }
            }

            is Output.Failure -> {
                updateUiStateOnMain { uiState ->
                    uiState.copy(
                        section = ResultState.Error(
                            message = result.error.message ?: AppText.get(UiTextR.string.ui_could_not_load_sections_7951d)
                        )
                    )
                }
            }
        }
    }

    private suspend fun showEmergencySheet() {
        updateUiStateOnMain { it.copy(showEmergencySheet = true) }
    }

    private suspend fun hideEmergencySheet() {
        updateUiStateOnMain { it.copy(showEmergencySheet = false) }
    }

    private fun dialEmergency(number: String) {
        HomeUiEvent.DialNumber(number).send()
    }
}
