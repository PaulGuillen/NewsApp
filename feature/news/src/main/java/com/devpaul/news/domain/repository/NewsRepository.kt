package com.devpaul.news.domain.repository

import com.devpaul.core_data.DefaultOutput
import com.devpaul.news.domain.entity.CountryEntity
import com.devpaul.news.domain.entity.DeltaProjectDataEntity
import com.devpaul.news.domain.entity.GoogleEntity
import com.devpaul.news.domain.entity.RedditEntity

interface NewsRepository {

    suspend fun countryService(): CountryEntity

    suspend fun googleService(
        q: String,
        hl: String,
        refresh: Boolean = false,
    ): DefaultOutput<GoogleEntity>

    suspend fun deltaProjectService(
        q: String,
        mode: String,
        format: String,
        refresh: Boolean = false,
    ): DeltaProjectDataEntity

    suspend fun redditService(country: String, refresh: Boolean = false): RedditEntity
}
