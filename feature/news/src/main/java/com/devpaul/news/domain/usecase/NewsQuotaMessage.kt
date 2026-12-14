package com.devpaul.news.domain.usecase

import com.devpaul.core_platform.R
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.localization.retryDelayText

fun newsQuotaMessage(retryAt: Long): String = AppText.get(
    R.string.cache_quota_message,
    retryDelayText(retryAt),
)
