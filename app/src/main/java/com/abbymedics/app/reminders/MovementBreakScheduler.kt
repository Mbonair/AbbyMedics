package com.abbymedics.app.reminders

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.R
import com.abbymedics.app.localizedText
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val MOVEMENT_CHANNEL_ID = "movement_break_reminders"
private const val MOVEMENT_WORK_NAME = "abby_movement_break_periodic_work"
private const val MOVEMENT_PREFS = "movement_break_reminder_prefs"
private const val KEY_MOVEMENT_ENABLED = "movement_break_enabled"
private const val KEY_MOVEMENT_INTERVAL = "movement_break_interval_minutes"

object MovementBreakScheduler {
    fun isEnabled(context: Context): Boolean = context.applicationContext
        .getSharedPreferences(MOVEMENT_PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_MOVEMENT_ENABLED, false)

    fun intervalMinutes(context: Context): Int = context.applicationContext
        .getSharedPreferences(MOVEMENT_PREFS, Context.MODE_PRIVATE)
        .getInt(KEY_MOVEMENT_INTERVAL, 60)
        .coerceIn(30, 90)

    fun setIntervalMinutes(context: Context, intervalMinutes: Int) {
        context.applicationContext.getSharedPreferences(MOVEMENT_PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_MOVEMENT_INTERVAL, intervalMinutes.coerceIn(30, 90)).apply()
    }

    fun setEnabled(context: Context, enabled: Boolean, intervalMinutes: Int) {
        val appContext = context.applicationContext
        val interval = intervalMinutes.coerceIn(30, 90)
        appContext.getSharedPreferences(MOVEMENT_PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MOVEMENT_ENABLED, enabled)
            .putInt(KEY_MOVEMENT_INTERVAL, interval)
            .apply()
        if (!enabled) {
            WorkManager.getInstance(appContext).cancelUniqueWork(MOVEMENT_WORK_NAME)
            return
        }

        val request = PeriodicWorkRequestBuilder<MovementBreakWorker>(interval.toLong(), TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            MOVEMENT_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

class MovementBreakWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {
    override fun doWork(): Result {
        if (!MovementBreakScheduler.isEnabled(applicationContext)) return Result.success()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hour in 8..21) showMovementBreakNotification(applicationContext)
        return Result.success()
    }

    companion object {
        @SuppressLint("MissingPermission")
        private fun showMovementBreakNotification(context: Context) {
            val notifications = NotificationManagerCompat.from(context)
            if (!notifications.areNotificationsEnabled()) return
            createChannel(context)
            val language = AppLanguagePreferences.load(context)
            val message = localizedText(
                language,
                "If you have been sitting, consider a short movement break or standing if comfortable."
            )
            val notification = NotificationCompat.Builder(context, MOVEMENT_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(localizedText(language, "Movement break • Abby Medics"))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .build()
            notifications.notify(778_900, notification)
        }

        private fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val language = AppLanguagePreferences.load(context)
            val channel = NotificationChannel(
                MOVEMENT_CHANNEL_ID,
                localizedText(language, "Movement Break Reminders"),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = localizedText(
                    language,
                    "Scheduled prompts to take a brief movement break during daytime."
                )
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
