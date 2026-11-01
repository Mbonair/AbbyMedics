package com.abbymedics.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val DATE_KEY_PATTERN = "yyyy-MM-dd"
private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
private val weekdayCodes = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

fun todayDateKey(): String = formatLocalDateKey(Date())

fun dateKeyFromMillis(millis: Long): String = formatLocalDateKey(Date(millis))

fun MedicationPlanEntity.effectiveStartDateKey(): String =
    startDateKey.takeIf(::isValidCourseDateKey) ?: dateKeyFromMillis(createdAtMillis)

fun MedicationPlanEntity.courseEndDateKey(): String? {
    val duration = courseDurationDays?.takeIf { it > 0 } ?: return null
    val end = parseCourseDateKey(effectiveStartDateKey()) ?: return null
    end.add(Calendar.DAY_OF_YEAR, duration - 1)
    return formatUtcDateKey(end.time)
}

fun MedicationPlanEntity.isOnCourse(dateKey: String): Boolean {
    val start = effectiveStartDateKey()
    if (dateKey < start) return false
    val end = courseEndDateKey() ?: return courseDurationDays == null
    return dateKey <= end
}

fun MedicationPlanEntity.scheduledDayCodes(): List<String> {
    val savedCodes = scheduledDaysCsv.split(',').map(String::trim).toSet()
    return weekdayCodes.filter { it in savedCodes }.ifEmpty { weekdayCodes }
}

fun MedicationPlanEntity.isScheduledOn(dateKey: String): Boolean {
    val date = parseCourseDateKey(dateKey) ?: return false
    val code = when (date.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "MON"
        Calendar.TUESDAY -> "TUE"
        Calendar.WEDNESDAY -> "WED"
        Calendar.THURSDAY -> "THU"
        Calendar.FRIDAY -> "FRI"
        Calendar.SATURDAY -> "SAT"
        Calendar.SUNDAY -> "SUN"
        else -> return false
    }
    return code in scheduledDayCodes()
}

fun MedicationPlanEntity.courseDayNumber(dateKey: String): Int? {
    if (!isOnCourse(dateKey)) return null
    val start = parseCourseDateKey(effectiveStartDateKey()) ?: return null
    val current = parseCourseDateKey(dateKey) ?: return null
    return ((current.timeInMillis - start.timeInMillis) / MILLIS_PER_DAY).toInt() + 1
}

private fun isValidCourseDateKey(value: String): Boolean =
    value.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && parseCourseDateKey(value) != null

private fun formatLocalDateKey(date: Date): String =
    SimpleDateFormat(DATE_KEY_PATTERN, Locale.US).format(date)

private fun formatUtcDateKey(date: Date): String =
    SimpleDateFormat(DATE_KEY_PATTERN, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(date)
private fun parseCourseDateKey(value: String): Calendar? {
    val formatter = SimpleDateFormat(DATE_KEY_PATTERN, Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val date = runCatching { formatter.parse(value) }.getOrNull() ?: return null
    return Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US).apply {
        time = date
    }
}
