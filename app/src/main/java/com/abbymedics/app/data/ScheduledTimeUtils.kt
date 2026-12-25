package com.abbymedics.app.data

import java.util.Calendar
import java.util.Locale

data class ClockTime(
    val hour: Int,
    val minute: Int,
    val second: Int = 0
) {
    init {
        require(hour in 0..23) { "Hour must be 0..23, got $hour" }
        require(minute in 0..59) { "Minute must be 0..59, got $minute" }
        require(second in 0..59) { "Second must be 0..59, got $second" }
    }

    fun toSecondsOfDay(): Int = hour * 3600 + minute * 60 + second

    fun toMinuteOfDay(): Int = hour * 60 + minute

    fun formatPadded24h(): String =
        String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second)

    /**
     * Preserves legacy HH:mm format when seconds == 0 so existing saved plans
     * and historical DoseRecord keys remain aligned; stores HH:mm:ss when a
     * non-zero second is explicitly selected.
     */
    fun formatStorage24h(): String = if (second == 0) {
        String.format(Locale.US, "%02d:%02d", hour, minute)
    } else {
        formatPadded24h()
    }
}

fun parseClockTime(raw: String): ClockTime? {
    val trimmed = raw.trim()
    val parts = trimmed.split(":")
    if (parts.size !in 2..3) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    val second = if (parts.size == 3) {
        parts[2].toIntOrNull() ?: return null
    } else {
        0
    }
    if (parts[0].length !in 1..2 || parts[1].length != 2) return null
    if (parts.size == 3 && parts[2].length != 2) return null
    if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) return null
    return ClockTime(hour = hour, minute = minute, second = second)
}

fun scheduledMinuteOfDay(raw: String): Int? = parseClockTime(raw)?.toMinuteOfDay()

fun scheduledSecondOfDay(raw: String): Int? = parseClockTime(raw)?.toSecondsOfDay()

fun currentClockTime(): ClockTime {
    val now = Calendar.getInstance()
    return ClockTime(
        hour = now.get(Calendar.HOUR_OF_DAY),
        minute = now.get(Calendar.MINUTE),
        second = now.get(Calendar.SECOND)
    )
}

fun currentSecondOfDay(): Int = currentClockTime().toSecondsOfDay()

fun formatDoseOrdinal(index: Int): String {
    val n = index + 1
    val suffix = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$n$suffix dose"
}

fun suggestNextDoseTime(existing: List<ClockTime>): ClockTime {
    if (existing.isEmpty()) return ClockTime(6, 0, 0)
    val existingKeys = existing.mapTo(mutableSetOf()) { it.toSecondsOfDay() }
    val stepHours = when (existing.size) {
        1 -> 12
        2 -> 8
        3 -> 6
        4 -> 4
        else -> 2
    }
    val anchor = existing.last()
    for (offsetHours in listOf(stepHours, 4, 2, 1, 3, 5, 6, 8, 12)) {
        val candidate = ClockTime(
            hour = (anchor.hour + offsetHours) % 24,
            minute = anchor.minute,
            second = anchor.second
        )
        if (candidate.toSecondsOfDay() !in existingKeys) return candidate
    }
    for (secondOffset in 1..59) {
        val total = (anchor.toSecondsOfDay() + secondOffset) % 86400
        val candidate = ClockTime(total / 3600, (total % 3600) / 60, total % 60)
        if (candidate.toSecondsOfDay() !in existingKeys) return candidate
    }
    return anchor
}

fun normalizePlanTimes(times: List<ClockTime>): List<String>? {
    if (times.isEmpty()) return null
    val uniqueSeconds = times.mapTo(mutableSetOf()) { it.toSecondsOfDay() }
    if (uniqueSeconds.size != times.size) return null
    return times.sortedBy { it.toSecondsOfDay() }.map { it.formatStorage24h() }
}
