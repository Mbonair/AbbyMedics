package com.abbymedics.app.reminders

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.abbymedics.app.data.AbbyMedicsDatabase
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DemoMedication
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.DoseRecordRepository
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.dateKeyFromMillis
import com.abbymedics.app.data.effectiveStartDateKey
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.isScheduledOn
import com.abbymedics.app.data.todayDateKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val REMINDER_PREFS = "demo_reminder_settings"
private const val REMINDERS_ENABLED = "reminders_enabled"
private const val INPUT_NOTIFICATION_ID = "notification_id"
private const val INPUT_MEDICATION_ID = "medication_id"
private const val INPUT_SCHEDULED_TIME = "scheduled_time"
private const val INPUT_DATE_KEY = "date_key"
private const val INPUT_STAGE_INDEX = "stage_index"
private const val INPUT_ADVANCE_MINUTES = "advance_minutes"
private const val COUNTDOWN_WORK_PREFIX = "abby_demo_medication_countdown"
private const val REMINDER_WORK_TAG = "abby_demo_medication_reminders"
private const val SNOOZE_WORK_PREFIX = "abby_demo_snoozed_reminder"
private const val ADVANCE_MINUTES_KEY = "reminder_advance_minutes"
private const val SCHEDULED_ALARM_KEYS = "scheduled_alarm_keys"
private const val MISSED_DOSE_TRACKING_STARTED_AT_KEY = "missed_dose_tracking_started_at"
private const val LEGACY_WORK_PREFIX = "abby_demo_reminder"
private const val DEFAULT_ADVANCE_MINUTES = 15
private const val REMINDER_REPEAT_MINUTES = 5
private val ALLOWED_ADVANCE_MINUTES = listOf(15, 30, 45, 60)
private val ALLOWED_SNOOZE_MINUTES = listOf(5L, 10L, 15L, 30L)

object DemoReminderScheduler {
    fun areEnabled(context: Context): Boolean = preferences(context)
        .getBoolean(REMINDERS_ENABLED, true)

    fun advanceMinutes(context: Context): Int = preferences(context)
        .getInt(ADVANCE_MINUTES_KEY, DEFAULT_ADVANCE_MINUTES)

    fun missedDoseTrackingStartedAt(context: Context): Long {
        val prefs = preferences(context)
        synchronized(prefs) {
            val saved = prefs.getLong(MISSED_DOSE_TRACKING_STARTED_AT_KEY, 0L)
            if (saved > 0L) return saved
            val startedAt = System.currentTimeMillis()
            prefs.edit().putLong(MISSED_DOSE_TRACKING_STARTED_AT_KEY, startedAt).commit()
            return startedAt
        }
    }

    fun updateAdvanceMinutes(
        context: Context,
        minutes: Int,
        plans: List<MedicationPlanEntity>
    ) {
        if (minutes !in ALLOWED_ADVANCE_MINUTES) return
        val appContext = context.applicationContext
        preferences(appContext).edit().putInt(ADVANCE_MINUTES_KEY, minutes).apply()
        if (areEnabled(appContext)) enable(appContext, plans)
    }

    fun enable(context: Context, plans: List<MedicationPlanEntity>) {
        val appContext = context.applicationContext
        DemoReminderNotifications.ensureNotificationChannel(appContext)
        val workManager = WorkManager.getInstance(appContext)
        val todayKey = todayDateKey()
        val activePlans = plans.filter { plan ->
            !plan.isArchived && (plan.courseEndDateKey()?.let { todayKey <= it } ?: true)
        }

        workManager.cancelAllWorkByTag(REMINDER_WORK_TAG)
        DemoMedication.SAMPLE_TIMES.forEach { time ->
            workManager.cancelUniqueWork(legacyWorkName(time))
        }
        cancelAllTrackedAlarms(appContext)
        preferences(appContext).edit().putBoolean(REMINDERS_ENABLED, true).apply()

        val now = System.currentTimeMillis()
        activePlans.forEach { plan ->
            plan.sampleTimes().forEach { scheduledTime ->
                scheduleAlarmsForOccurrence(appContext, plan, scheduledTime, now)
            }
        }
    }

    fun scheduleSnooze(
        context: Context,
        plan: MedicationPlanEntity,
        scheduledTime: String,
        delayMinutes: Long
    ): Boolean {
        val appContext = context.applicationContext
        if (delayMinutes !in ALLOWED_SNOOZE_MINUTES) return false
        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) return false
        val dateKey = todayDateKey()
        val notificationId = (plan.id * 31 + scheduledTime.hashCode() + dateKey.hashCode()).toInt()
        val workManager = WorkManager.getInstance(appContext)
        workManager.cancelAllWorkByTag(slotWorkTag(plan.id, scheduledTime, dateKey))
        val request = OneTimeWorkRequestBuilder<DemoSnoozedDoseReminderWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(
                workDataOf(
                    INPUT_NOTIFICATION_ID to notificationId,
                    INPUT_MEDICATION_ID to plan.id,
                    INPUT_SCHEDULED_TIME to scheduledTime,
                    INPUT_DATE_KEY to dateKey
                )
            )
            .addTag(REMINDER_WORK_TAG)
            .addTag(slotWorkTag(plan.id, scheduledTime, dateKey))
            .build()

        workManager.enqueueUniqueWork(
            snoozeWorkName(plan.id, scheduledTime, dateKey),
            ExistingWorkPolicy.REPLACE,
            request
        )
        return true
    }

    suspend fun recordDoseFromNotification(
        context: Context,
        medicationId: Long,
        dateKey: String,
        scheduledTime: String,
        outcome: String
    ): Boolean {
        val appContext = context.applicationContext
        if (
            outcome != DOSE_OUTCOME_TAKEN &&
            outcome != DOSE_OUTCOME_NOT_TAKEN &&
            outcome != DOSE_OUTCOME_SKIPPED
        ) return false
        val plan = findPlan(appContext, medicationId) ?: return false
        if (!isCurrentDemoSlot(plan, dateKey, scheduledTime)) return false

        val recordedAtMillis = System.currentTimeMillis()
        val insertedId = AbbyMedicsDatabase.getInstance(appContext).doseRecordDao().insert(
            DemoDoseRecord(
                medicationId = plan.id,
                localDateKey = dateKey,
                scheduledTime = scheduledTime,
                medicationName = plan.name,
                recordedAtMillis = recordedAtMillis,
                outcome = outcome
            )
        )
        if (insertedId == -1L) return false

        WorkManager.getInstance(appContext)
            .cancelAllWorkByTag(slotWorkTag(plan.id, scheduledTime, dateKey))
        return true
    }

    suspend fun snoozeFromNotification(
        context: Context,
        medicationId: Long,
        dateKey: String,
        scheduledTime: String
    ): Boolean {
        val appContext = context.applicationContext
        val plan = findPlan(appContext, medicationId) ?: return false
        if (!isCurrentDemoSlot(plan, dateKey, scheduledTime)) return false
        if (isDoseRecorded(appContext, medicationId, dateKey, scheduledTime)) return false
        return scheduleSnooze(appContext, plan, scheduledTime, delayMinutes = 5L)
    }

    fun disable(context: Context) {
        val appContext = context.applicationContext
        preferences(appContext).edit().putBoolean(REMINDERS_ENABLED, false).apply()
        val workManager = WorkManager.getInstance(appContext)
        workManager.cancelAllWorkByTag(REMINDER_WORK_TAG)
        DemoMedication.SAMPLE_TIMES.forEach { time ->
            workManager.cancelUniqueWork(legacyWorkName(time))
        }
        cancelAllTrackedAlarms(appContext)
    }

    internal fun recordScheduledAlarmKey(context: Context, key: String) {
        val prefs = preferences(context)
        synchronized(prefs) {
            val existing = prefs.getStringSet(SCHEDULED_ALARM_KEYS, emptySet())
                ?.toMutableSet() ?: mutableSetOf()
            existing.add(key)
            prefs.edit().putStringSet(SCHEDULED_ALARM_KEYS, existing).apply()
        }
    }

    private fun cancelAllTrackedAlarms(context: Context) {
        val prefs = preferences(context)
        val savedKeys = synchronized(prefs) {
            val copy = prefs.getStringSet(SCHEDULED_ALARM_KEYS, emptySet())?.toSet().orEmpty()
            prefs.edit().remove(SCHEDULED_ALARM_KEYS).apply()
            copy
        }
        savedKeys.forEach { key ->
            AlarmReceiver.cancelScheduledAlarm(context, key)
        }
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(REMINDER_PREFS, Context.MODE_PRIVATE)

    private fun legacyWorkName(scheduledTime: String) =
        "${LEGACY_WORK_PREFIX}_${scheduledTime.replace(":", "")}" 

    private fun snoozeWorkName(medicationId: Long, scheduledTime: String, dateKey: String) =
        "${SNOOZE_WORK_PREFIX}_${medicationId}_${scheduledTime.replace(":", "")}_${dateKey.replace("-", "")}" 
}

private data class ReminderOccurrence(val dateKey: String, val dueAtMillis: Long)

private fun enqueueNextScheduledOccurrence(
    context: Context,
    plan: MedicationPlanEntity,
    scheduledTime: String,
    afterMillis: Long
) {
    if (!DemoReminderScheduler.areEnabled(context) || plan.isArchived) return
    val occurrence = findNextScheduledOccurrence(plan, scheduledTime, afterMillis) ?: return
    val advanceMinutes = DemoReminderScheduler.advanceMinutes(context)
    val lastStage = advanceMinutes / REMINDER_REPEAT_MINUTES
    val now = System.currentTimeMillis()

    for (stageIndex in 0..lastStage) {
        if (reminderAtMillis(occurrence.dueAtMillis, advanceMinutes, stageIndex) > now) {
            enqueueReminderStage(context, plan, scheduledTime, occurrence, advanceMinutes, stageIndex)
            return
        }
    }
    enqueueNextScheduledOccurrence(context, plan, scheduledTime, occurrence.dueAtMillis)
}

private fun enqueueReminderStage(
    context: Context,
    plan: MedicationPlanEntity,
    scheduledTime: String,
    occurrence: ReminderOccurrence,
    advanceMinutes: Int,
    stageIndex: Int
) {
    val targetAt = reminderAtMillis(occurrence.dueAtMillis, advanceMinutes, stageIndex)
    val delayMillis = (targetAt - System.currentTimeMillis()).coerceAtLeast(0L)
    val notificationId = (plan.id * 31 + scheduledTime.hashCode()).toInt()
    val request = OneTimeWorkRequestBuilder<DemoDoseReminderWorker>()
        .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
        .setInputData(
            workDataOf(
                INPUT_NOTIFICATION_ID to notificationId,
                INPUT_MEDICATION_ID to plan.id,
                INPUT_SCHEDULED_TIME to scheduledTime,
                INPUT_DATE_KEY to occurrence.dateKey,
                INPUT_STAGE_INDEX to stageIndex,
                INPUT_ADVANCE_MINUTES to advanceMinutes
            )
        )
        .addTag(REMINDER_WORK_TAG)
        .addTag(slotWorkTag(plan.id, scheduledTime, occurrence.dateKey))
        .build()

    WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
        reminderWorkName(plan.id, scheduledTime, occurrence.dateKey, stageIndex),
        ExistingWorkPolicy.KEEP,
        request
    )
}

internal fun scheduleAlarmsForOccurrence(
    context: Context,
    plan: MedicationPlanEntity,
    scheduledTime: String,
    afterMillis: Long
) {
    if (!DemoReminderScheduler.areEnabled(context) || plan.isArchived) return
    val occurrence = findNextScheduledOccurrence(plan, scheduledTime, afterMillis) ?: return
    val dueAtMillis = occurrence.dueAtMillis
    val now = System.currentTimeMillis()
    val advanceMinutes = DemoReminderScheduler.advanceMinutes(context)
        .coerceIn(REMINDER_REPEAT_MINUTES, 60)

    val strength = plan.strength
    val dosageInstructions = plan.exampleDoseText.ifBlank { "Take as prescribed" }
    val route = plan.exampleRoute.ifBlank { "Oral" }

    // Pre-dose reminders every 5 minutes from the user's configured lead time down to 5 minutes before
    val leadOffsets = generateSequence(advanceMinutes) { it - REMINDER_REPEAT_MINUTES }
        .takeWhile { it >= REMINDER_REPEAT_MINUTES }
        .toList()
    leadOffsets.forEach { minutesBefore ->
        val triggerAt = dueAtMillis - TimeUnit.MINUTES.toMillis(minutesBefore.toLong())
        if (triggerAt > now) {
            AlarmReceiver.scheduleExactAlarm(
                context = context,
                triggerAtMillis = triggerAt,
                medicationId = plan.id,
                medicationName = plan.name,
                strength = strength,
                dosageInstructions = dosageInstructions,
                scheduledTime = scheduledTime,
                route = route,
                isPreReminder = true,
                minutesBefore = minutesBefore,
                dateKey = occurrence.dateKey
            )?.let { key ->
                DemoReminderScheduler.recordScheduledAlarmKey(context, key)
            }
        }
    }

    // Exact dose alarm aligned to the phone's clock (supports HH:mm and HH:mm:ss)
    if (dueAtMillis > now) {
        AlarmReceiver.scheduleExactAlarm(
            context = context,
            triggerAtMillis = dueAtMillis,
            medicationId = plan.id,
            medicationName = plan.name,
            strength = strength,
            dosageInstructions = dosageInstructions,
            scheduledTime = scheduledTime,
            route = route,
            isPreReminder = false,
            minutesBefore = 0,
            dateKey = occurrence.dateKey
        )?.let { key ->
            DemoReminderScheduler.recordScheduledAlarmKey(context, key)
        }
    }
}

private fun findNextScheduledOccurrence(
    plan: MedicationPlanEntity,
    scheduledTime: String,
    afterMillis: Long
): ReminderOccurrence? {
    val firstDay = Calendar.getInstance().apply {
        timeInMillis = afterMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    for (dayOffset in 0..3660) {
        val day = (firstDay.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val dateKey = dateKeyFromMillis(day.timeInMillis)
        if (dateKey < plan.effectiveStartDateKey()) continue
        if (!plan.isOnCourse(dateKey) || !plan.isScheduledOn(dateKey)) continue
        val dueAtMillis = scheduledAtMillis(dateKey, scheduledTime) ?: continue
        if (dueAtMillis > afterMillis) return ReminderOccurrence(dateKey, dueAtMillis)
    }
    return null
}

internal fun scheduledAtMillis(dateKey: String, scheduledTime: String): Long? {
    val dateParts = dateKey.split("-").mapNotNull(String::toIntOrNull)
    val parsedTime = com.abbymedics.app.data.parseClockTime(scheduledTime) ?: return null
    if (dateParts.size != 3) return null
    val (year, month, day) = dateParts
    if (month !in 1..12 || day !in 1..31) return null
    val calendar = Calendar.getInstance().apply {
        isLenient = false
        clear()
        set(year, month - 1, day, parsedTime.hour, parsedTime.minute, parsedTime.second)
        set(Calendar.MILLISECOND, 0)
    }
    return runCatching { calendar.timeInMillis }.getOrNull()
}

private fun reminderAtMillis(dueAtMillis: Long, advanceMinutes: Int, stageIndex: Int): Long {
    val offsetMinutes = advanceMinutes - stageIndex * REMINDER_REPEAT_MINUTES
    return dueAtMillis - TimeUnit.MINUTES.toMillis(offsetMinutes.toLong())
}

private fun reminderWorkName(
    medicationId: Long,
    scheduledTime: String,
    dateKey: String,
    stageIndex: Int
) = "${COUNTDOWN_WORK_PREFIX}_${medicationId}_${scheduledTime.replace(":", "")}_${dateKey.replace("-", "")}_$stageIndex"

private fun slotWorkTag(medicationId: Long, scheduledTime: String, dateKey: String) =
    "${COUNTDOWN_WORK_PREFIX}_${medicationId}_${scheduledTime.replace(":", "")}_${dateKey.replace("-", "")}" 

private fun isCurrentDemoSlot(
    plan: MedicationPlanEntity,
    dateKey: String,
    scheduledTime: String
): Boolean =
    dateKey == todayDateKey() &&
        !plan.isArchived &&
        plan.isOnCourse(dateKey) &&
        plan.isScheduledOn(dateKey) &&
        scheduledTime in plan.sampleTimes()

private fun findPlan(context: Context, medicationId: Long): MedicationPlanEntity? = runBlocking {
    AbbyMedicsDatabase.getInstance(context).medicationPlanDao()
        .observeAll()
        .first()
        .firstOrNull { it.id == medicationId }
}

private fun isDoseRecorded(
    context: Context,
    medicationId: Long,
    dateKey: String,
    scheduledTime: String
): Boolean = runBlocking {
    AbbyMedicsDatabase.getInstance(context).doseRecordDao()
        .observeAll()
        .first()
        .any {
            it.medicationId == medicationId &&
                it.localDateKey == dateKey &&
                it.scheduledTime == scheduledTime
        }
}

class DemoDoseReminderWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {
    override fun doWork(): Result {
        if (!DemoReminderScheduler.areEnabled(applicationContext)) return Result.success()
        val medicationId = inputData.getLong(INPUT_MEDICATION_ID, -1L)
        val notificationId = inputData.getInt(INPUT_NOTIFICATION_ID, 0)
        val scheduledTime = inputData.getString(INPUT_SCHEDULED_TIME) ?: return Result.success()
        val dateKey = inputData.getString(INPUT_DATE_KEY) ?: return Result.success()
        val stageIndex = inputData.getInt(INPUT_STAGE_INDEX, 0)
        val advanceMinutes = inputData.getInt(
            INPUT_ADVANCE_MINUTES,
            DEFAULT_ADVANCE_MINUTES
        ).coerceIn(REMINDER_REPEAT_MINUTES, 60)
        if (stageIndex == 0) {
            markOverdueDoseSlots(applicationContext)
        }
        val dueAtMillis = scheduledAtMillis(dateKey, scheduledTime) ?: return Result.success()
        val plan = findPlan(applicationContext, medicationId) ?: return Result.success()
        val now = System.currentTimeMillis()
        val planHasSlot = !plan.isArchived &&
            plan.isOnCourse(dateKey) &&
            plan.isScheduledOn(dateKey) &&
            scheduledTime in plan.sampleTimes()

        if (!planHasSlot || dateKey != todayDateKey() || isDoseRecorded(
                applicationContext,
                medicationId,
                dateKey,
                scheduledTime
            ) || now > dueAtMillis + TimeUnit.MINUTES.toMillis(1)) {
            enqueueNextScheduledOccurrence(applicationContext, plan, scheduledTime, dueAtMillis)
            return Result.success()
        }

        if (NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            DemoReminderNotifications.showScheduled(
                applicationContext,
                medicationId,
                scheduledTime,
                dateKey,
                notificationId
            )
        }

        val lastStage = advanceMinutes / REMINDER_REPEAT_MINUTES
        val nextStage = (stageIndex + 1..lastStage).firstOrNull { nextIndex ->
            reminderAtMillis(dueAtMillis, advanceMinutes, nextIndex) > System.currentTimeMillis()
        }
        if (nextStage == null) {
            enqueueNextScheduledOccurrence(applicationContext, plan, scheduledTime, dueAtMillis)
        } else {
            enqueueReminderStage(
                applicationContext,
                plan,
                scheduledTime,
                ReminderOccurrence(dateKey, dueAtMillis),
                advanceMinutes,
                nextStage
            )
        }
        return Result.success()
    }
}

private fun markOverdueDoseSlots(context: Context) = runBlocking {
    val database = AbbyMedicsDatabase.getInstance(context.applicationContext)
    val plans = database.medicationPlanDao().observeAll().first()
    DoseRecordRepository(database.doseRecordDao()).autoMarkOverdueDoses(
        plans = plans,
        nowMillis = System.currentTimeMillis(),
        trackingStartedAtMillis = DemoReminderScheduler.missedDoseTrackingStartedAt(context),
        reminderLeadMinutes = DemoReminderScheduler.advanceMinutes(context)
    )
}

class DemoSnoozedDoseReminderWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {
    override fun doWork(): Result {
        val medicationId = inputData.getLong(INPUT_MEDICATION_ID, -1L)
        val notificationId = inputData.getInt(INPUT_NOTIFICATION_ID, 0)
        val scheduledTime = inputData.getString(INPUT_SCHEDULED_TIME) ?: return Result.success()
        val dateKey = inputData.getString(INPUT_DATE_KEY) ?: return Result.success()
        val plan = findPlan(applicationContext, medicationId) ?: return Result.success()
        val dueAtMillis = scheduledAtMillis(dateKey, scheduledTime)

        val isCurrentSlot = dateKey == todayDateKey() &&
            !plan.isArchived &&
            plan.isOnCourse(dateKey) &&
            plan.isScheduledOn(dateKey) &&
            scheduledTime in plan.sampleTimes()
        val alreadyRecorded = isDoseRecorded(
            applicationContext,
            medicationId,
            dateKey,
            scheduledTime
        )
        if (isCurrentSlot && !alreadyRecorded) {
            DemoReminderNotifications.showScheduled(
                applicationContext,
                medicationId,
                scheduledTime,
                dateKey,
                notificationId
            )
        }
        if (dueAtMillis != null) {
            enqueueNextScheduledOccurrence(
                applicationContext,
                plan,
                scheduledTime,
                maxOf(dueAtMillis, System.currentTimeMillis())
            )
        }
        return Result.success()
    }
}
