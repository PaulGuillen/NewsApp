package com.devpaul.news.data.repository

import com.devpaul.core_data.DefaultOutput
import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.news.data.datasource.mapper.toDomain
import com.devpaul.news.data.datasource.remote.NewsServiceDS
import com.devpaul.news.domain.entity.CountryEntity
import com.devpaul.news.domain.entity.DeltaProjectDataEntity
import com.devpaul.news.domain.entity.GoogleEntity
import com.devpaul.news.domain.entity.RedditEntity
import com.devpaul.news.domain.repository.NewsRepository
import org.koin.core.annotation.Factory

@Factory([NewsRepository::class])
class NewsRepositoryImpl(
    private val serviceDS: NewsServiceDS,
    private val cache: ServiceCache
) : NewsRepository {

    override suspend fun countryService(): CountryEntity {
        return cache.daily("news:countries", CountryEntity::class.java) { serviceDS.countryService() }
    }

    override suspend fun googleService(
        q: String,
        hl: String,
        refresh: Boolean,
    ): DefaultOutput<GoogleEntity> {
        return cache.newsOutput("news:google:$q:$hl", "google:$q", GoogleEntity::class.java, refresh) {
            serviceDS.googleService(
                q = q,
                hl = hl,
            )
        }
    }

    override suspend fun deltaProjectService(
        q: String,
        mode: String,
        format: String,
        refresh: Boolean,
    ): DeltaProjectDataEntity {
        return cache.news("news:delta:$q:$mode:$format", "delta:$q", DeltaProjectDataEntity::class.java, refresh) {
            serviceDS.deltaProjectService(
                query = q,
                mode = mode,
                format = format,
            ).toDomain()
        }
    }

    override suspend fun redditService(country: String, refresh: Boolean): RedditEntity {
        return cache.news("news:reddit:$country", "reddit:$country", RedditEntity::class.java, refresh) {
            serviceDS.redditService(country = country).toDomain()
        }
    }
}
