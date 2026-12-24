package com.abbymedics.app.reminders

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.MainActivity
import com.abbymedics.app.R
import com.abbymedics.app.data.HealthTipsRepository
import com.abbymedics.app.localizedText
import java.util.concurrent.TimeUnit

private const val HEALTH_TIP_CHANNEL_ID = "daily_health_tips"
private const val HEALTH_TIP_WORK_NAME = "abby_daily_health_tip_work"
private const val PREFS_NAME = "daily_health_tip_notification_prefs"
private const val KEY_ENABLED = "health_tip_notifications_enabled"

object DailyHealthTipScheduler {
    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, enabled)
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

        val request = PeriodicWorkRequestBuilder<DailyHealthTipWorker>(24, TimeUnit.HOURS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            HEALTH_TIP_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun disable(context: Context) {
        val appContext = context.applicationContext
        WorkManager.getInstance(appContext).cancelUniqueWork(HEALTH_TIP_WORK_NAME)
    }

    fun postNotificationNow(context: Context) {
        DailyHealthTipWorker.showHealthTipNotification(context.applicationContext)
    }
}

class DailyHealthTipWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : Worker(appContext, workerParameters) {
    override fun doWork(): Result {
        if (DailyHealthTipScheduler.isEnabled(applicationContext)) {
            showHealthTipNotification(applicationContext)
        }
        return Result.success()
    }

    companion object {
        @SuppressLint("MissingPermission")
        fun showHealthTipNotification(context: Context) {
            val appContext = context.applicationContext
            createHealthTipChannel(appContext)
            val notifications = NotificationManagerCompat.from(appContext)
            if (!notifications.areNotificationsEnabled()) return

            val todayTip = HealthTipsRepository.getTodayTip()

            val openIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("open_tab", "health_tips")
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext,
                889900,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val language = AppLanguagePreferences.load(appContext)
            val title = localizedText(language, "💡 TODAY'S HEALTH TIP • Abby Medics")
            val message = "${todayTip.title}: ${todayTip.shortSummary}"

            val builder = NotificationCompat.Builder(appContext, HEALTH_TIP_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
                .setAutoCancel(true)

            notifications.notify(889901, builder.build())
        }

        private fun createHealthTipChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val language = AppLanguagePreferences.load(context)
                val channel = NotificationChannel(
                    HEALTH_TIP_CHANNEL_ID,
                    localizedText(language, "Daily Health Tips"),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = localizedText(
                        language,
                        "Automated daily health tip notifications for self-care and well-being"
                    )
                }
                context.getSystemService(NotificationManager::class.java)
                    .createNotificationChannel(channel)
            }
        }
    }
}
