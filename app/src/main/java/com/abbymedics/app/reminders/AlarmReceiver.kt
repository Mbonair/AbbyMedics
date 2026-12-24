package com.abbymedics.app.reminders

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.abbymedics.app.AppLanguage
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.R
import com.abbymedics.app.localizedText
import com.abbymedics.app.data.todayDateKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AlarmReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L)
        val medicationName = intent.getStringExtra("medication_name") ?: "Medication"
        val strength = intent.getStringExtra("strength") ?: ""
        val dosageInstructions = intent.getStringExtra("dosage_instructions") ?: ""
        val scheduledTime = intent.getStringExtra(EXTRA_SCHEDULED_TIME) ?: "07:00"
        val route = intent.getStringExtra("route") ?: "Oral"
        val isPreReminder = intent.getBooleanExtra("is_pre_reminder", false)
        val minutesBefore = intent.getIntExtra("minutes_before", 0)

        val appContext = context.applicationContext
        val language = AppLanguagePreferences.load(appContext)
        val strengthSuffix = if (strength.isNotBlank()) " ($strength)" else ""

        if (isPreReminder) {
            // Post pre-reminder alert (15m, 10m, 5m) to Android notification panel
            val notificationId = (medicationId * 31 + scheduledTime.hashCode() + minutesBefore).toInt()
            val title = localizedText(language, "⏰ $minutesBefore minutes to your next dose, warrior!")
            val message = if (language == AppLanguage.SWAHILI) {
                "Dozi inayofuata saa $scheduledTime kwa $medicationName$strengthSuffix. $dosageInstructions"
            } else {
                "Upcoming dose at $scheduledTime for $medicationName$strengthSuffix. $dosageInstructions"
            }

            val builder = NotificationCompat.Builder(appContext, "demo_reminders")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)

            val notifications = NotificationManagerCompat.from(appContext)
            if (notifications.areNotificationsEnabled()) {
                notifications.notify(notificationId, builder.build())
            }
        } else {
            // Exact Dose Time -> Launch Full-Screen DoseAlarmActivity & post alarm notification
            val fullScreenIntent = Intent(appContext, DoseAlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_MEDICATION_ID, medicationId)
                putExtra("medication_name", medicationName)
                putExtra("strength", strength)
                putExtra("dosage_instructions", dosageInstructions)
                putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
                putExtra("route", route)
            }

            runCatching {
                appContext.startActivity(fullScreenIntent)
            }

            // Post exact-time notification to notification bar as well
            val notificationId = (medicationId * 31 + scheduledTime.hashCode()).toInt()
            val dueTitle = localizedText(language, "⏰ DOSE DUE NOW • Stay strong, warrior!")
            val dueText = if (language == AppLanguage.SWAHILI) {
                "Habari! Ni muda wa kutumia $medicationName$strengthSuffix ($scheduledTime)."
            } else {
                "Good day warrior! Time to take your $medicationName$strengthSuffix ($scheduledTime)."
            }
            val dueBigText = if (language == AppLanguage.SWAHILI) {
                "Muda wa kutumia $medicationName ($scheduledTime). $dosageInstructions"
            } else {
                "Time to take $medicationName ($scheduledTime). $dosageInstructions"
            }
            val builder = NotificationCompat.Builder(appContext, "demo_reminders")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(dueTitle)
                .setContentText(dueText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(dueBigText))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(
                    PendingIntent.getActivity(
                        appContext,
                        notificationId,
                        fullScreenIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    ),
                    true
                )
                .setAutoCancel(true)

            val notifications = NotificationManagerCompat.from(appContext)
            if (notifications.areNotificationsEnabled()) {
                notifications.notify(notificationId, builder.build())
            }
        }

        // Schedule next occurrence for future days
        if (medicationId != -1L) {
            runCatching {
                val db = com.abbymedics.app.data.AbbyMedicsDatabase.getInstance(appContext)
                val plan = runBlocking {
                    db.medicationPlanDao().observeAll().first().firstOrNull { it.id == medicationId }
                }
                if (plan != null) {
                    val dueAtMillis = scheduledAtMillis(todayDateKey(), scheduledTime) ?: System.currentTimeMillis()
                    scheduleAlarmsForOccurrence(appContext, plan, scheduledTime, dueAtMillis)
                }
            }
        }
    }

    companion object {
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
            minutesBefore: Int = 0
        ) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra(EXTRA_MEDICATION_ID, medicationId)
                putExtra("medication_name", medicationName)
                putExtra("strength", strength)
                putExtra("dosage_instructions", dosageInstructions)
                putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
                putExtra("route", route)
                putExtra("is_pre_reminder", isPreReminder)
                putExtra("minutes_before", minutesBefore)
            }

            val requestCode = (medicationId * 100 + scheduledTime.hashCode() + minutesBefore).toInt()
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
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
        }
    }
}
