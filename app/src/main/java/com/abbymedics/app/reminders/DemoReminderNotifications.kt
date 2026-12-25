package com.abbymedics.app.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.AppLockPreferences
import com.abbymedics.app.MainActivity
import com.abbymedics.app.R
import com.abbymedics.app.localizedText

internal const val REMINDER_CHANNEL_ID = "demo_reminders"
internal const val EXACT_ALARM_CHANNEL_ID = "dose_exact_alarms"
internal const val ACTION_MARK_DEMO_DOSE_TAKEN =
    "com.abbymedics.app.reminders.action.MARK_DEMO_DOSE_TAKEN"
internal const val ACTION_REMIND_DEMO_DOSE_LATER =
    "com.abbymedics.app.reminders.action.REMIND_DEMO_DOSE_LATER"
internal const val ACTION_MARK_DEMO_DOSE_NOT_TAKEN =
    "com.abbymedics.app.reminders.action.MARK_DEMO_DOSE_NOT_TAKEN"
internal const val ACTION_MARK_DEMO_DOSE_SKIPPED =
    "com.abbymedics.app.reminders.action.MARK_DEMO_DOSE_SKIPPED"
internal const val EXTRA_NOTIFICATION_ID = "notification_id"
internal const val EXTRA_MEDICATION_ID = "medication_id"
internal const val EXTRA_SCHEDULED_TIME = "scheduled_time"
internal const val EXTRA_DATE_KEY = "date_key"

private data class DoseActionDetails(
    val medicationId: Long,
    val scheduledTime: String,
    val dateKey: String
)

object DemoReminderNotifications {
    fun showTest(context: Context): Boolean = show(
        context = context,
        title = "Abby Medics",
        message = "Your private reminder notification is working.",
        notificationId = 9000
    )

    fun showScheduled(
        context: Context,
        medicationId: Long,
        scheduledTime: String,
        dateKey: String,
        notificationId: Int
    ): Boolean = show(
        context = context,
        title = "Abby Medics reminder",
        message = "A reminder is ready. Open Abby Medics to view details.",
        notificationId = notificationId,
        doseActionDetails = DoseActionDetails(medicationId, scheduledTime, dateKey)
    )

    private fun show(
        context: Context,
        title: String,
        message: String,
        notificationId: Int,
        doseActionDetails: DoseActionDetails? = null
    ): Boolean {
        val appContext = context.applicationContext
        createNotificationChannel(appContext)
        val language = AppLanguagePreferences.load(appContext)
        val localizedTitle = localizedText(language, title)
        val localizedMessage = localizedText(language, message)
        val notifications = NotificationManagerCompat.from(appContext)
        if (!notifications.areNotificationsEnabled()) return false

        val publicNotification = NotificationCompat.Builder(appContext, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Abby Medics")
            .setContentText(localizedText(language, "Open the app to view your reminder."))
            .build()
        val builder = NotificationCompat.Builder(appContext, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localizedTitle)
            .setContentText(localizedMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(localizedMessage))
            .setContentIntent(openAppPendingIntent(appContext, notificationId))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPublicVersion(publicNotification)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)

        // Keep one-tap actions behind the existing app lock.
        if (doseActionDetails != null && !AppLockPreferences.load(appContext)) {
            builder
                .addAction(
                    NotificationCompat.Action.Builder(
                        R.drawable.ic_notification,
                        localizedText(language, "Mark taken"),
                        doseActionPendingIntent(
                            appContext,
                            notificationId,
                            ACTION_MARK_DEMO_DOSE_TAKEN,
                            doseActionDetails,
                            1
                        )
                    ).build()
                )
                .addAction(
                    NotificationCompat.Action.Builder(
                        R.drawable.ic_notification,
                        localizedText(language, "Remind me in 5 minutes"),
                        doseActionPendingIntent(
                            appContext,
                            notificationId,
                            ACTION_REMIND_DEMO_DOSE_LATER,
                            doseActionDetails,
                            2
                        )
                    ).build()
                )
                .addAction(
                    NotificationCompat.Action.Builder(
                        R.drawable.ic_notification,
                        localizedText(language, "Skip this sample slot"),
                        doseActionPendingIntent(
                            appContext,
                            notificationId,
                            ACTION_MARK_DEMO_DOSE_SKIPPED,
                            doseActionDetails,
                            4
                        )
                    ).build()
                )
                .addAction(
                    NotificationCompat.Action.Builder(
                        R.drawable.ic_notification,
                        localizedText(language, "Couldn't take it"),
                        doseActionPendingIntent(
                            appContext,
                            notificationId,
                            ACTION_MARK_DEMO_DOSE_NOT_TAKEN,
                            doseActionDetails,
                            3
                        )
                    ).build()
                )
        }

        notifications.notify(notificationId, builder.build())
        return true
    }

    private fun doseActionPendingIntent(
        context: Context,
        notificationId: Int,
        action: String,
        details: DoseActionDetails,
        actionCode: Int
    ): PendingIntent {
        val intent = Intent(context, DemoReminderActionReceiver::class.java).apply {
            this.action = action
            data = Uri.parse(
                "abby-medics-demo://reminder/" + notificationId + "/" + actionCode + "/" +
                    Uri.encode(details.dateKey) + "/" + Uri.encode(details.scheduledTime)
            )
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_MEDICATION_ID, details.medicationId)
            putExtra(EXTRA_SCHEDULED_TIME, details.scheduledTime)
            putExtra(EXTRA_DATE_KEY, details.dateKey)
        }
        return PendingIntent.getBroadcast(
            context,
            notificationId * 31 + actionCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openAppPendingIntent(context: Context, notificationId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun ensureNotificationChannel(context: Context) {
        createNotificationChannel(context.applicationContext)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val language = AppLanguagePreferences.load(context)
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                localizedText(language, "Medication Dose Reminders"),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = localizedText(
                    language,
                    "Automated dosage reminders, pre-alerts and exact-time alarms for Abby Medics"
                )
                enableVibration(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(reminderChannel)

            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val alarmAudioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val exactAlarmChannel = NotificationChannel(
                EXACT_ALARM_CHANNEL_ID,
                localizedText(language, "Medication Dose Alarms"),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = localizedText(
                    language,
                    "Exact-time full-screen alarms when a scheduled medication dose is due"
                )
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 600, 300, 600)
                setSound(alarmUri, alarmAudioAttrs)
                setBypassDnd(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(exactAlarmChannel)
        }
    }
}