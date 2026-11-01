package com.abbymedics.app

import com.abbymedics.app.data.DemoDoseRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal data class HistoryDay(
    val dateKey: String,
    val date: Date,
    val isToday: Boolean,
    val isFuture: Boolean,
    val records: List<DemoDoseRecord>
)

internal fun buildHistoryWindow(
    windowOffset: Int,
    doseRecords: List<DemoDoseRecord>
): List<HistoryDay> {
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayKey = historyDateKey(today.time)
    val end = (today.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, windowOffset * HISTORY_WINDOW_DAYS)
    }
    val start = (end.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, -(HISTORY_WINDOW_DAYS - 1))
    }
    val recordsByDate = doseRecords.groupBy { it.localDateKey }

    return (0 until HISTORY_WINDOW_DAYS).map { dayOffset ->
        val date = (start.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }.time
        val dateKey = historyDateKey(date)
        HistoryDay(
            dateKey = dateKey,
            date = date,
            isToday = dateKey == todayKey,
            isFuture = dateKey > todayKey,
            records = recordsByDate[dateKey]
                .orEmpty()
                .sortedByDescending { it.recordedAtMillis }
        )
    }
}

internal const val HISTORY_WINDOW_DAYS = 30

internal fun historyDateKey(date: Date): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

internal fun formatHistoryRange(days: List<HistoryDay>, language: AppLanguage): String {
    if (days.isEmpty()) return ""
    val locale = historyLocale(language)
    val start = SimpleDateFormat("d MMM", locale).format(days.first().date)
    val end = SimpleDateFormat("d MMM yyyy", locale).format(days.last().date)
    return "$start – $end"
}

internal fun formatHistoryDay(day: HistoryDay, language: AppLanguage): String {
    val date = SimpleDateFormat("EEEE, d MMM yyyy", historyLocale(language)).format(day.date)
    return if (day.isToday) "Today · $date" else date
}

private fun historyLocale(language: AppLanguage): Locale =
    if (language == AppLanguage.SWAHILI) Locale.forLanguageTag("sw") else Locale.getDefault()