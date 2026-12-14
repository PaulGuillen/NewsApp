package com.devpaul.home.data.repository

import com.devpaul.core_data.DefaultOutput
import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.home.data.datasource.remote.HomeServiceDS
import com.devpaul.home.domain.entity.DollarQuoteEntity
import com.devpaul.home.domain.entity.GratitudeEntity
import com.devpaul.home.domain.entity.HolidayAlertEntity
import com.devpaul.home.domain.entity.SeasonEntity
import com.devpaul.home.domain.entity.SectionEntity
import com.devpaul.home.domain.entity.SunatExchangeRateEntity
import com.devpaul.home.domain.entity.UITEntity
import com.devpaul.home.domain.repository.HomeRepository
import org.koin.core.annotation.Factory

@Factory([HomeRepository::class])
class HomeRepositoryImpl(
    private val serviceDS: HomeServiceDS,
    private val cache: ServiceCache
) : HomeRepository {

    override suspend fun dollarQuoteService(): DefaultOutput<DollarQuoteEntity> {
        return cache.dailyOutput("home:dollar", DollarQuoteEntity::class.java) { serviceDS.dollarQuoteService() }
    }

    override suspend fun uitService(): DefaultOutput<UITEntity> {
        return cache.dailyOutput("home:uit", UITEntity::class.java) { serviceDS.uitService() }
    }

    override suspend fun seasonService(): DefaultOutput<SeasonEntity> {
        return cache.dailyOutput("home:season", SeasonEntity::class.java) { serviceDS.seasonService() }
    }

    override suspend fun holidayAlertService(): DefaultOutput<HolidayAlertEntity> {
        return cache.dailyOutput("home:holiday", HolidayAlertEntity::class.java) { serviceDS.holidayAlertService() }
    }

    override suspend fun sunatExchangeRateService(): DefaultOutput<SunatExchangeRateEntity> {
        return cache.dailyOutput("home:sunat", SunatExchangeRateEntity::class.java) { serviceDS.sunatExchangeRateService() }
    }

    override suspend fun sectionService(): SectionEntity {
        return cache.daily("home:sections", SectionEntity::class.java) { serviceDS.sectionService() }
    }

    override suspend fun gratitudeService(): GratitudeEntity {
        return cache.daily("home:gratitude", GratitudeEntity::class.java) { serviceDS.gratitudeService() }
    }
}
