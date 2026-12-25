package com.abbymedics.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DoseRecordRepository(
    private val doseRecordDao: DemoDoseRecordDao
) {
    val doseRecords: Flow<List<DemoDoseRecord>> = doseRecordDao.observeAll()

    suspend fun clearDemoHistory() {
        doseRecordDao.deleteAll()
    }

    suspend fun undoDemoDose(record: DemoDoseRecord) {
        doseRecordDao.delete(record.medicationId, record.localDateKey, record.scheduledTime)
    }

    suspend fun changeDemoDoseOutcome(record: DemoDoseRecord, outcome: String) {
        if (
            outcome != DOSE_OUTCOME_TAKEN &&
            outcome != DOSE_OUTCOME_NOT_TAKEN &&
            outcome != DOSE_OUTCOME_SKIPPED
        ) return
        doseRecordDao.updateOutcome(
            medicationId = record.medicationId,
            localDateKey = record.localDateKey,
            scheduledTime = record.scheduledTime,
            outcome = outcome,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun recordDemoDose(
        medication: MedicationPlanEntity,
        scheduledTime: String,
        outcome: String = DOSE_OUTCOME_TAKEN
    ) {
        if (
            outcome != DOSE_OUTCOME_TAKEN &&
            outcome != DOSE_OUTCOME_NOT_TAKEN &&
            outcome != DOSE_OUTCOME_SKIPPED
        ) return
        val recordedAt = System.currentTimeMillis()
        doseRecordDao.insert(
            DemoDoseRecord(
                medicationId = medication.id,
                localDateKey = SimpleDateFormat(DATE_KEY_PATTERN, Locale.US)
                    .format(Date(recordedAt)),
                scheduledTime = scheduledTime,
                medicationName = medication.name,
                recordedAtMillis = recordedAt,
                outcome = outcome
            )
        )
    }

    /**
     * Saves an app-inferred "no response" outcome once the following scheduled dose is
     * approaching. This deliberately does not describe the dose as skipped or prove that it
     * was not taken. [trackingStartedAtMillis] prevents this feature from backfilling blank
     * dates from before the app first ran with automatic missed-dose tracking.
     */
    suspend fun autoMarkOverdueDoses(
        plans: List<MedicationPlanEntity>,
        nowMillis: Long,
        trackingStartedAtMillis: Long,
        reminderLeadMinutes: Int
    ) {
        if (trackingStartedAtMillis <= 0L) return
        val existingKeys = doseRecordDao.observeAll().first()
            .mapTo(mutableSetOf()) { DoseSlotKey(it.medicationId, it.localDateKey, it.scheduledTime) }
        val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val openCourseRangeEnd = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, FUTURE_SCHEDULE_LOOKAHEAD_DAYS)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstTrackedDate = dateKeyFromMillis(trackingStartedAtMillis)
        val leadMillis = reminderLeadMinutes.coerceIn(5, 60) * MILLIS_PER_MINUTE

        plans.filterNot { it.isArchived }.forEach { plan ->
            val startKey = maxOf(plan.effectiveStartDateKey(), firstTrackedDate)
            val courseEndKey = plan.courseEndDateKey()
            if (courseEndKey != null && courseEndKey < startKey) return@forEach

            val courseEndCalendar = courseEndKey?.let(::localDateCalendar)
            val rangeEndCalendar = when {
                courseEndCalendar == null -> openCourseRangeEnd
                courseEndCalendar.before(openCourseRangeEnd) -> courseEndCalendar
                else -> openCourseRangeEnd
            }
            val rangeEndKey = dateKeyFromMillis(rangeEndCalendar.timeInMillis)
            if (startKey > rangeEndKey) return@forEach
            val rangeStart = localDateCalendar(startKey) ?: return@forEach
            val occurrences = mutableListOf<ScheduledDoseOccurrence>()

            var day = (rangeStart.clone() as Calendar)
            while (dateKeyFromMillis(day.timeInMillis) <= rangeEndKey) {
                val dateKey = dateKeyFromMillis(day.timeInMillis)
                if (plan.isOnCourse(dateKey) && plan.isScheduledOn(dateKey)) {
                    plan.sampleTimes().forEach { scheduledTime ->
                        scheduledAtMillis(dateKey, scheduledTime)?.let { dueAt ->
                            if (dueAt >= trackingStartedAtMillis) {
                                occurrences += ScheduledDoseOccurrence(dateKey, scheduledTime, dueAt)
                            }
                        }
                    }
                }
                day = (day.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            }
            occurrences.sortBy { it.dueAtMillis }

            val courseIsFullyIncluded = courseEndKey != null && rangeEndKey == courseEndKey
            val courseCompletionMillis = if (courseIsFullyIncluded) {
                (courseEndCalendar!!.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } else null

            occurrences.forEachIndexed { index, occurrence ->
                if (occurrence.dueAtMillis >= nowMillis) return@forEachIndexed
                val key = DoseSlotKey(plan.id, occurrence.dateKey, occurrence.scheduledTime)
                if (key in existingKeys) return@forEachIndexed

                val nextOccurrence = occurrences.getOrNull(index + 1)
                val readyToMark = if (nextOccurrence != null) {
                    nowMillis >= nextOccurrence.dueAtMillis - leadMillis
                } else {
                    courseCompletionMillis?.let { nowMillis >= it } == true
                }
                if (!readyToMark) return@forEachIndexed

                val inserted = doseRecordDao.insert(
                    DemoDoseRecord(
                        medicationId = plan.id,
                        localDateKey = occurrence.dateKey,
                        scheduledTime = occurrence.scheduledTime,
                        medicationName = plan.name,
                        recordedAtMillis = nowMillis,
                        outcome = DOSE_OUTCOME_MISSED,
                        outcomeUpdatedAtMillis = nowMillis
                    )
                )
                if (inserted != -1L) existingKeys += key
            }
        }
    }

    companion object {
        private const val DATE_KEY_PATTERN = "yyyy-MM-dd"
        private const val FUTURE_SCHEDULE_LOOKAHEAD_DAYS = 8
        private const val MILLIS_PER_MINUTE = 60_000L

        private data class DoseSlotKey(
            val medicationId: Long,
            val dateKey: String,
            val scheduledTime: String
        )

        private data class ScheduledDoseOccurrence(
            val dateKey: String,
            val scheduledTime: String,
            val dueAtMillis: Long
        )

        private fun localDateCalendar(dateKey: String): Calendar? {
            val date = runCatching {
                SimpleDateFormat(DATE_KEY_PATTERN, Locale.US).apply { isLenient = false }.parse(dateKey)
            }.getOrNull() ?: return null
            return Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }

        private fun scheduledAtMillis(dateKey: String, time: String): Long? {
            val date = localDateCalendar(dateKey) ?: return null
            val parsed = parseClockTime(time) ?: return null
            return (date.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, parsed.hour)
                set(Calendar.MINUTE, parsed.minute)
                set(Calendar.SECOND, parsed.second)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
    }
}
