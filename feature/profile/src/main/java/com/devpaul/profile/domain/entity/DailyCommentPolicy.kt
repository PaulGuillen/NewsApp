package com.devpaul.profile.domain.entity

import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

object DailyCommentPolicy {
    const val MAX_LENGTH = 1000
    val zone: ZoneId = ZoneId.of("America/Lima")

    fun dayIndex(instant: Instant): Long = instant.atZone(zone).toLocalDate().toEpochDay()

    fun documentId(userId: String, instant: Instant): String = "${userId}_${dayIndex(instant)}"

    fun millisUntilNextDay(instant: Instant): Long {
        val nextDay = instant.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
        return Duration.between(instant, nextDay).toMillis().coerceAtLeast(1)
    }
}

class DailyCommentLimitException : IllegalStateException(
    AppText.get(UiTextR.string.ui_you_already_participated_today_you_can_write_75607)
)
