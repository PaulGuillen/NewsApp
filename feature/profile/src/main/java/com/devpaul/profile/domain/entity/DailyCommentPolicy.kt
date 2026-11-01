package com.devpaul.profile.domain.entity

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
    "Ya enviaste tu participación de hoy. Podrás volver a escribir mañana, según la hora de Perú."
)
