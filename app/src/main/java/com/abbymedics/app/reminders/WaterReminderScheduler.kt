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

private const val WATER_CHANNEL_ID = "water_hydration_reminders"
private const val WATER_WORK_NAME = "abby_water_hydration_periodic_work"
private const val WATER_PREFS = "water_reminder_prefs"
private const val KEY_WATER_ENABLED = "water_reminders_enabled"

object WaterReminderScheduler {
    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(WATER_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_WATER_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(WATER_PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_WATER_ENABLED, enabled)
            .apply()

        if (enabled) {
            enable(appContext)
        } else {
            disable(appContext)
        }
    }

    fun enable(context: Context) {
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)

        val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WATER_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun disable(context: Context) {
        val appContext = context.applicationContext
        WorkManager.getInstance(appContext).cancelUniqueWork(WATER_WORK_NAME)
    }

    fun postNotificationNow(context: Context) {
        WaterReminderWorker.showWaterNotification(context.applicationContext)
    }
}

class WaterReminderWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {
    override fun doWork(): Result {
        if (!WaterReminderScheduler.isEnabled(applicationContext)) return Result.success()

        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        // Only send water reminders between 7:00 AM (7) and 21:00 (21) inclusive
        if (hour in 7..21) {
            showWaterNotification(applicationContext)
        }

        return Result.success()
    }

    companion object {
        @SuppressLint("MissingPermission")
        fun showWaterNotification(context: Context) {
            val appContext = context.applicationContext
            createWaterChannel(appContext)
            val notifications = NotificationManagerCompat.from(appContext)
            if (!notifications.areNotificationsEnabled()) return

            val language = AppLanguagePreferences.load(appContext)
            val builder = NotificationCompat.Builder(appContext, WATER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(localizedText(language, "💧 Hydration reminder • Abby Medics"))
                .setContentText(localizedText(language, "If appropriate for you, take a moment to drink water."))
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(localizedText(language, "If appropriate for you, take a moment to drink water. Follow any fluid guidance given by your care team."))
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)

            notifications.notify(778899, builder.build())
        }

        private fun createWaterChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val language = AppLanguagePreferences.load(context)
                val channel = NotificationChannel(
                    WATER_CHANNEL_ID,
                    localizedText(language, "Hydration Reminders"),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = localizedText(
                        language,
                        "Automated daily water intake reminders from 7:00 AM to 9:00 PM"
                    )
                }
                context.getSystemService(NotificationManager::class.java)
                    .createNotificationChannel(channel)
            }
        }
    }
}
