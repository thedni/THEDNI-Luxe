package com.v2ray.ang.ui.mobile.main.component

import com.v2ray.ang.ui.mobile.main.MainStatus
import java.util.Locale

private const val FIRST_INDICATOR = 0x1F1E6
private const val LAST_INDICATOR = 0x1F1FF
private const val FULL_BAR_DELAY_MILLIS = 1500f
private const val MIN_BAR = 0.12f

private val COUNTRY_KEYWORDS: Map<String, List<String>> = mapOf(
    "FI" to listOf("finland", "helsinki", "فنلاند", "هلسینکی"),
    "CA" to listOf("canada", "toronto", "montreal", "کانادا"),
    "DE" to listOf("germany", "deutschland", "frankfurt", "آلمان", "فرانکفورت"),
    "NL" to listOf("netherlands", "holland", "amsterdam", "هلند", "آمستردام"),
    "FR" to listOf("france", "paris", "فرانسه", "پاریس"),
    "TR" to listOf("turkey", "turkiye", "istanbul", "ترکیه", "استانبول"),
    "US" to listOf("united states", "usa", "america", "new york", "آمریکا", "امریکا"),
    "GB" to listOf("united kingdom", "england", "britain", "london", "uk", "انگلیس", "انگلستان", "لندن"),
    "IR" to listOf("iran", "tehran", "ایران", "تهران"),
    "AE" to listOf("emirates", "uae", "dubai", "امارات", "دبی"),
    "JP" to listOf("japan", "tokyo", "ژاپن", "توکیو"),
    "SG" to listOf("singapore", "سنگاپور"),
    "SE" to listOf("sweden", "stockholm", "سوئد"),
    "CH" to listOf("switzerland", "zurich", "سوئیس"),
    "RU" to listOf("russia", "moscow", "روسیه", "مسکو"),
    "IT" to listOf("italy", "milan", "ایتالیا"),
    "ES" to listOf("spain", "madrid", "اسپانیا"),
    "AT" to listOf("austria", "vienna", "اتریش"),
    "PL" to listOf("poland", "warsaw", "لهستان"),
    "IN" to listOf("india", "mumbai", "هندوستان"),
    "HK" to listOf("hong kong", "هنگ کنگ"),
    "AU" to listOf("australia", "sydney", "استرالیا"),
)

/** ISO country code guessed from a config name: a flag emoji first, then a country or city name. */
internal fun countryCodeFromRemarks(remarks: String?): String? {
    if (remarks.isNullOrBlank()) return null
    flagEmojiCode(remarks)?.let { return it }
    val text = remarks.replace('ي', 'ی').replace('ك', 'ک')
    return COUNTRY_KEYWORDS
        .mapNotNull { (code, words) ->
            words.mapNotNull { keywordPosition(text, it) }.minOrNull()?.let { code to it }
        }
        .minByOrNull { it.second }
        ?.first
}

private fun flagEmojiCode(text: String): String? {
    val points = text.codePoints().toArray()
    for (i in 0 until points.size - 1) {
        val first = points[i]
        val second = points[i + 1]
        if (first in FIRST_INDICATOR..LAST_INDICATOR && second in FIRST_INDICATOR..LAST_INDICATOR) {
            return "${'A' + (first - FIRST_INDICATOR)}${'A' + (second - FIRST_INDICATOR)}"
        }
    }
    return null
}

private fun keywordPosition(text: String, word: String): Int? {
    var from = 0
    while (true) {
        val at = text.indexOf(word, from, ignoreCase = true)
        if (at < 0) return null
        val latin = word.first() in 'a'..'z'
        val end = at + word.length
        // Latin names must stand alone, so "uk" does not match "ukraine".
        if (!latin || (text.getOrNull(at - 1)?.isLetter() != true && text.getOrNull(end)?.isLetter() != true)) {
            return at
        }
        from = at + 1
    }
}

/** The exit-IP lookup returns an ISO code or an English country name, depending on the service. */
internal fun countryCodeFromEndpoint(country: String?): String? {
    val value = country?.trim().orEmpty()
    val upper = value.uppercase(Locale.ROOT)
    return if (upper.length == 2 && upper in Locale.getISOCountries()) upper else countryCodeFromRemarks(value)
}

/** After a connection test the exit IP is authoritative; before it, the config name is the hint. */
internal fun displayedCountryCode(isRunning: Boolean, status: MainStatus, serverName: String?): String? {
    val exit = if (isRunning && status is MainStatus.ConnectionTest) {
        countryCodeFromEndpoint(status.result.country)
    } else {
        null
    }
    return exit ?: countryCodeFromRemarks(serverName)
}

internal fun flagEmoji(code: String): String =
    code.uppercase(Locale.ROOT)
        .map { String(Character.toChars(FIRST_INDICATOR + (it - 'A'))) }
        .joinToString("")

internal enum class PingLevel { Untested, Good, Medium, High, Failed }

private const val GOOD_PING_MILLIS = 200L
private const val MEDIUM_PING_MILLIS = 500L

/** Green below 200 ms, yellow below 500 ms, red from 500 ms; a negative value means no response. */
internal fun pingLevel(delayMillis: Long): PingLevel = when {
    delayMillis == 0L -> PingLevel.Untested
    delayMillis < 0L -> PingLevel.Failed
    delayMillis < GOOD_PING_MILLIS -> PingLevel.Good
    delayMillis < MEDIUM_PING_MILLIS -> PingLevel.Medium
    else -> PingLevel.High
}

/** Longer bar means a faster server; an untested server has no bar and a failed one a short stub. */
internal fun pingBarFraction(delayMillis: Long): Float = when {
    delayMillis == 0L -> 0f
    delayMillis < 0L -> MIN_BAR
    else -> (1f - delayMillis / FULL_BAR_DELAY_MILLIS).coerceIn(MIN_BAR, 1f)
}
