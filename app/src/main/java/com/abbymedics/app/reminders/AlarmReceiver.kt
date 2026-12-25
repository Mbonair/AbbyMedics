package com.abbymedics.app.reminders

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.abbymedics.app.AppLanguage
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.MainActivity
import com.abbymedics.app.R
import com.abbymedics.app.data.AbbyMedicsDatabase
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.isScheduledOn
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.todayDateKey
import com.abbymedics.app.localizedText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission", "WakelockTimeout")
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L)
        val medicationName = intent.getStringExtra(EXTRA_MEDICATION_NAME) ?: "Medication"
        val strength = intent.getStringExtra(EXTRA_STRENGTH) ?: ""
        val dosageInstructions = intent.getStringExtra(EXTRA_DOSAGE_INSTRUCTIONS) ?: ""
        val scheduledTime = intent.getStringExtra(EXTRA_SCHEDULED_TIME) ?: "06:00"
        val route = intent.getStringExtra(EXTRA_ROUTE) ?: "Oral"
        val isPreReminder = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)
        val isSnooze = intent.getBooleanExtra(EXTRA_IS_SNOOZE, false)
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val minutesBefore = intent.getIntExtra(EXTRA_MINUTES_BEFORE, 0)
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: todayDateKey()

        // Acquire a brief WakeLock so the CPU stays awake while waking the screen
        // and launching DoseAlarmActivity (exact same pattern used by Clock apps).
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            powerManager?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "AbbyMedics:DoseAlarmWakeLock"
            )?.apply { acquire(15_000L) }
        }.getOrNull()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                // Always ensure notification channels exist before posting (critical after reboot/kill)
                DemoReminderNotifications.ensureNotificationChannel(appContext)

                val plan = if (!isTest && medicationId > 0L) {
                    val db = AbbyMedicsDatabase.getInstance(appContext)
                    val loadedPlan = db.medicationPlanDao().observeAll().first()
                        .firstOrNull { it.id == medicationId }
                    if (loadedPlan == null) return@launch

                    val slotActive = !loadedPlan.isArchived &&
                        loadedPlan.isOnCourse(dateKey) &&
                        loadedPlan.isScheduledOn(dateKey) &&
                        scheduledTime in loadedPlan.sampleTimes()
                    val alreadyRecorded = db.doseRecordDao().observeAll().first().any {
                        it.medicationId == medicationId &&
                            it.localDateKey == dateKey &&
                            it.scheduledTime == scheduledTime
                    }
                    if (!slotActive || (alreadyRecorded && !isSnooze)) {
                        if (!isPreReminder && !isSnooze && !loadedPlan.isArchived) {
                            val dueAtMillis = scheduledAtMillis(dateKey, scheduledTime)
                                ?: System.currentTimeMillis()
                            scheduleAlarmsForOccurrence(
                                context = appContext,
                                plan = loadedPlan,
                                scheduledTime = scheduledTime,
                                afterMillis = maxOf(dueAtMillis, System.currentTimeMillis()) + 1_000L
                            )
                        }
                        return@launch
                    }
                    loadedPlan
                } else {
                    null
                }

                val language = AppLanguagePreferences.load(appContext)
                val strengthSuffix = if (strength.isNotBlank()) " ($strength)" else ""
                val notificationId = buildAlarmRequestCode(
                    medicationId = medicationId,
                    scheduledTime = scheduledTime,
                    minutesBefore = minutesBefore,
                    isSnooze = isSnooze
                )

                // Both pre-reminders (15, 10, 5 min) AND exact dose alarms use
                // the full-screen interactive DoseAlarmActivity just like a Clock app.
                val fullScreenIntent = Intent(appContext, DoseAlarmActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(EXTRA_MEDICATION_ID, medicationId)
                    putExtra(EXTRA_MEDICATION_NAME, medicationName)
                    putExtra(EXTRA_STRENGTH, strength)
                    putExtra(EXTRA_DOSAGE_INSTRUCTIONS, dosageInstructions)
                    putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
                    putExtra(EXTRA_ROUTE, route)
                    putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
                    putExtra(EXTRA_MINUTES_BEFORE, minutesBefore)
                    putExtra(EXTRA_IS_TEST, isTest)
                    putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                }

                val fullScreenPendingIntent = PendingIntent.getActivity(
                    appContext,
                    notificationId,
                    fullScreenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val title = if (isPreReminder && minutesBefore > 0) {
                    localizedText(language, "⏰ $minutesBefore minutes to your next dose, warrior!")
                } else {
                    localizedText(language, "⏰ DOSE DUE NOW • Stay strong, warrior!")
                }
                val contentText = if (isPreReminder && minutesBefore > 0) {
                    if (language == AppLanguage.SWAHILI) {
                        "Jiandae! Dozi saa $scheduledTime kwa $medicationName$strengthSuffix."
                    } else {
                        "Prepare now! Upcoming dose at $scheduledTime for $medicationName$strengthSuffix."
                    }
                } else {
                    if (language == AppLanguage.SWAHILI) {
                        "Ni muda wa kutumia $medicationName$strengthSuffix ($scheduledTime)."
                    } else {
                        "Time to take your $medicationName$strengthSuffix ($scheduledTime)."
                    }
                }
                val bigText = "$contentText $dosageInstructions".trim()

                // Post on EXACT_ALARM_CHANNEL_ID so both pre-dose countdowns and
                // exact-time alarms ring with USAGE_ALARM audio & bypass DND.
                val notifications = NotificationManagerCompat.from(appContext)
                if (notifications.areNotificationsEnabled()) {
                    val notification = NotificationCompat.Builder(appContext, EXACT_ALARM_CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(contentText)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                        .setContentIntent(fullScreenPendingIntent)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setOngoing(true)
                        .setAutoCancel(true)
                        .setFullScreenIntent(fullScreenPendingIntent, true)
                        .build()
                    notifications.notify(notificationId, notification)
                }

                // Attempt direct full-screen pop-up. When "Display over other apps"
                // (SYSTEM_ALERT_WINDOW) is granted, Android permits this immediately
                // over ANY open app just like the built-in Clock app.
                val canDrawOverlays = Settings.canDrawOverlays(appContext)
                if (canDrawOverlays || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    runCatching { appContext.startActivity(fullScreenIntent) }
                } else {
                    // Best-effort fallback when app is already visible
                    runCatching { appContext.startActivity(fullScreenIntent) }
                }

                // Reschedule the NEXT occurrence only when the exact scheduled alarm fires
                if (!isTest && !isPreReminder && !isSnooze && plan != null) {
                    val dueAtMillis = scheduledAtMillis(dateKey, scheduledTime)
                        ?: System.currentTimeMillis()
                    scheduleAlarmsForOccurrence(
                        context = appContext,
                        plan = plan,
                        scheduledTime = scheduledTime,
                        afterMillis = maxOf(dueAtMillis, System.currentTimeMillis()) + 1_000L
                    )
                }
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_MEDICATION_NAME = "medication_name"
        const val EXTRA_STRENGTH = "strength"
        const val EXTRA_DOSAGE_INSTRUCTIONS = "dosage_instructions"
        const val EXTRA_ROUTE = "route"
        const val EXTRA_IS_PRE_REMINDER = "is_pre_reminder"
        const val EXTRA_IS_SNOOZE = "is_snooze"
        const val EXTRA_IS_TEST = "is_test"
        const val EXTRA_MINUTES_BEFORE = "minutes_before"

        private const val ACTION_DOSE_ALARM = "com.abbymedics.app.reminders.ACTION_DOSE_ALARM"

        internal fun buildAlarmKey(
            medicationId: Long,
            scheduledTime: String,
            minutesBefore: Int,
            isSnooze: Boolean
        ): String = "$medicationId|$scheduledTime|$minutesBefore|${if (isSnooze) 1 else 0}"

        internal fun buildAlarmRequestCode(
            medicationId: Long,
            scheduledTime: String,
            minutesBefore: Int,
            isSnooze: Boolean
        ): Int {
            val key = buildAlarmKey(medicationId, scheduledTime, minutesBefore, isSnooze)
            return key.hashCode() and 0x7FFFFFFF
        }

        private fun buildAlarmIntent(
            context: Context,
            medicationId: Long,
            medicationName: String,
            strength: String,
            dosageInstructions: String,
            scheduledTime: String,
            route: String,
            isPreReminder: Boolean,
            minutesBefore: Int,
            dateKey: String,
            isSnooze: Boolean,
            isTest: Boolean
        ): Intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_DOSE_ALARM
            data = (
                "abby-medics://alarm/$medicationId/" +
                    "${android.net.Uri.encode(scheduledTime)}/$minutesBefore/" +
                    when {
                        isTest -> "test"
                        isSnooze -> "snooze"
                        else -> "scheduled"
                    }
                ).toUri()
            putExtra(EXTRA_MEDICATION_ID, medicationId)
            putExtra(EXTRA_MEDICATION_NAME, medicationName)
            putExtra(EXTRA_STRENGTH, strength)
            putExtra(EXTRA_DOSAGE_INSTRUCTIONS, dosageInstructions)
            putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(EXTRA_ROUTE, route)
            putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(EXTRA_IS_SNOOZE, isSnooze)
            putExtra(EXTRA_IS_TEST, isTest)
            putExtra(EXTRA_MINUTES_BEFORE, minutesBefore)
            putExtra(EXTRA_DATE_KEY, dateKey)
        }

        @SuppressLint("ScheduleExactAlarm", "MissingPermission")
        fun scheduleExactAlarm(
            context: Context,
            triggerAtMillis: Long,
            medicationId: Long,
            medicationName: String,
            strength: String,
            dosageInstructions: String,
            scheduledTime: String,
            route: String,
            isPreReminder: Boolean,
            minutesBefore: Int = 0,
            dateKey: String = todayDateKey(),
            isSnooze: Boolean = false,
            isTest: Boolean = false
        ): String? {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                ?: return null
            val alarmKey = buildAlarmKey(medicationId, scheduledTime, minutesBefore, isSnooze)
            val requestCode = buildAlarmRequestCode(medicationId, scheduledTime, minutesBefore, isSnooze)
            val intent = buildAlarmIntent(
                context = context,
                medicationId = medicationId,
                medicationName = medicationName,
                strength = strength,
                dosageInstructions = dosageInstructions,
                scheduledTime = scheduledTime,
                route = route,
                isPreReminder = isPreReminder,
                minutesBefore = minutesBefore,
                dateKey = dateKey,
                isSnooze = isSnooze,
                isTest = isTest
            )
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }

            runCatching {
                if (canExact) {
                    // Use setAlarmClock for ALL dose alarms (15, 10, 5 min countdowns AND
                    // exact dose time) so Android treats every alert like a Clock app alarm:
                    // exempt from Doze deferral, wakes CPU immediately, shows alarm clock icon.
                    val showAppIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val showPendingIntent = PendingIntent.getActivity(
                        context,
                        requestCode,
                        showAppIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
                    alarmManager.setAlarmClock(clockInfo, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            }.onFailure {
                runCatching {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            }
            return if (isTest) null else alarmKey
        }

        fun cancelScheduledAlarm(context: Context, alarmKey: String) {
            val parts = alarmKey.split("|")
            if (parts.size != 4) return
            val medicationId = parts[0].toLongOrNull() ?: return
            val scheduledTime = parts[1]
            val minutesBefore = parts[2].toIntOrNull() ?: return
            val isSnooze = parts[3] == "1"
            val requestCode = buildAlarmRequestCode(medicationId, scheduledTime, minutesBefore, isSnooze)
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_DOSE_ALARM
                data = (
                    "abby-medics://alarm/$medicationId/" +
                        "${android.net.Uri.encode(scheduledTime)}/$minutesBefore/" +
                        if (isSnooze) "snooze" else "scheduled"
                    ).toUri()
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            ) ?: return
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
