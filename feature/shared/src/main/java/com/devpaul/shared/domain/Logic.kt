package com.devpaul.shared.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.util.Base64
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Precision
import coil.size.Scale
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun uriToBase64(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    val request = ImageRequest.Builder(context)
        .data(uri)
        .size(1024)
        .scale(Scale.FIT)
        .precision(Precision.EXACT)
        .allowHardware(false)
        .memoryCachePolicy(CachePolicy.DISABLED)
        .diskCachePolicy(CachePolicy.DISABLED)
        .build()
    val result = context.imageLoader.execute(request)
    val bitmap = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
        ?: throw IOException(AppText.get(UiTextR.string.ui_could_not_read_the_image_7da07), (result as? ErrorResult)?.throwable)
    bitmapToBase64(bitmap)
}

private fun bitmapToBase64(bitmap: Bitmap, quality: Int = 40): String {
    return ByteArrayOutputStream().use { outputStream ->
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream))
        Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}

fun formatRelativeTime(seconds: Long, nanoseconds: Int): String {
    val dateTime = Instant.ofEpochSecond(seconds, nanoseconds.toLong())
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    val now = LocalDateTime.now()

    val minutes = ChronoUnit.MINUTES.between(dateTime, now)
    val hours = ChronoUnit.HOURS.between(dateTime, now)
    val days = ChronoUnit.DAYS.between(dateTime.toLocalDate(), now.toLocalDate())

    return when {
        minutes < 1 -> AppText.get(UiTextR.string.ui_just_now_be9cd)
        minutes == 1L -> "Hace 1 minuto"
        minutes < 60 -> AppText.get(UiTextR.string.ui_1_s_minutes_ago_f9172, minutes)
        hours == 1L -> "Hace 1 hora"
        hours < 24 -> AppText.get(UiTextR.string.ui_1_s_hours_ago_4bc87, hours)
        days == 1L -> AppText.get(UiTextR.string.ui_1_day_ago_2a288)
        else -> AppText.get(UiTextR.string.ui_1_s_days_ago_4d2d6, days)
    }
}

fun formatTime(date: String?): String {
    return "15 min"
}

fun formatDeltaTime(date: Any?): String {

    return when (date) {

        is String -> {
            try {
                // 🔥 Convertir a formato ISO válido
                val formatted = date.replace(
                    Regex("(\\d{4})(\\d{2})(\\d{2})T(\\d{2})(\\d{2})(\\d{2})Z"),
                    "$1-$2-$3T$4:$5:$6Z"
                )

                val instant = Instant.parse(formatted)

                getRelativeTime(instant.toEpochMilli())

            } catch (e: Exception) {
                ""
            }
        }

        is Long -> getRelativeTime(date)

        else -> ""
    }
}

fun formatGoogleTime(pubDate: String?): String {
    if (pubDate.isNullOrEmpty()) return ""

    return try {
        val zonedDateTime = ZonedDateTime.parse(
            pubDate,
            DateTimeFormatter.RFC_1123_DATE_TIME
        )

        val localDateTime = zonedDateTime.withZoneSameInstant(ZoneId.systemDefault())

        val timestamp = localDateTime.toInstant().toEpochMilli()

        getRelativeTime(timestamp)

    } catch (e: Exception) {
        ""
    }
}

fun formatRedditTime(timestamp: Long?): String {
    return timestamp?.let { getRelativeTime(it) } ?: ""
}

fun getRelativeTime(timestamp: Long): String {

    val now = System.currentTimeMillis()
    val diff = now - timestamp

    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> AppText.get(UiTextR.string.ui_now_a592b)
        minutes == 1L -> "Hace 1 minuto"
        minutes < 60 -> AppText.get(UiTextR.string.ui_1_s_min_ago_38d0f, minutes)
        hours == 1L -> "Hace 1 hora"
        hours < 24 -> AppText.get(UiTextR.string.ui_1_s_h_ago_06c3a, hours)
        days == 1L -> AppText.get(UiTextR.string.ui_1_day_ago_2a288)
        else -> AppText.get(UiTextR.string.ui_1_s_d_ago_722ea, days)
    }
}

fun String?.toLocalDate(): LocalDate? {
    if (this.isNullOrBlank()) return null
    return try {
        LocalDate.parse(this, API_DATE_FORMATTER)
    } catch (_: DateTimeParseException) {
        null
    }
}

private val NOT_REGISTERED get() = AppText.get(UiTextR.string.ui_not_provided_c35b1)

fun buildDisplayName(name: String?, lastname: String?): String {
    val parts = listOf(name.orEmpty().trim(), lastname.orEmpty().trim()).filter { it.isNotEmpty() }
    return parts.joinToString(" ").ifBlank { NOT_REGISTERED }
}

fun String?.displayOrDefault(): String = this?.takeIf { it.isNotBlank() } ?: NOT_REGISTERED

fun currentAppDate(): String = LocalDate.now().format(APP_DATE_FORMATTER)

val API_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("d-M-yyyy")

val APP_DATE_FORMATTER: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern(
        if (AppText.locale.language == "en") "MMMM d, yyyy" else "d 'de' MMMM 'de' yyyy",
        AppText.locale,
    )


