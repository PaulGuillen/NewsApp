package com.devpaul.core_platform.localization

import com.devpaul.core_platform.R

fun retryDelayText(retryAt: Long, now: Long = System.currentTimeMillis()): String {
    val remaining = (retryAt - now).coerceAtLeast(0)
    if (remaining == 0L) return AppText.get(R.string.cache_ready_to_refresh)
    val minutes = (remaining + 59_999L) / 60_000L
    val hours = minutes / 60
    val rest = minutes % 60
    val duration = if (hours == 0L) {
        AppText.get(if (minutes == 1L) R.string.cache_one_minute else R.string.cache_minutes, minutes)
    } else {
        val hourText = AppText.get(if (hours == 1L) R.string.cache_one_hour else R.string.cache_hours, hours)
        if (rest == 0L) hourText else AppText.get(R.string.cache_hours_and_minutes, hourText,
            AppText.get(if (rest == 1L) R.string.cache_one_minute else R.string.cache_minutes, rest))
    }
    return AppText.get(R.string.cache_refresh_in, duration)
}
