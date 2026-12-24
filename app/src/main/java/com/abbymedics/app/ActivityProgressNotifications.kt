package com.abbymedics.app

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Locale

internal object ActivityProgressNotifications {
    private const val CHANNEL_ID = "activity_step_progress"
    private const val NOTIFICATION_ID = 778_901

    @SuppressLint("MissingPermission")
    fun postStepProgress(context: Context, steps: Int, goal: Int) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        createChannel(context)

        val language = AppLanguagePreferences.load(context)
        val remaining = (goal - steps).coerceAtLeast(0)
        val formattedSteps = String.format(Locale.getDefault(), "%,d", steps)
        val rawMessage = if (remaining == 0) {
            "$formattedSteps steps. Your personal daily goal is reached."
        } else {
            "$formattedSteps steps covered; ${String.format(Locale.getDefault(), "%,d", remaining)} to your goal."
        }
        val message = localizedText(language, rawMessage)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localizedText(language, "Daily step progress • Abby Medics"))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val language = AppLanguagePreferences.load(context)
        val channel = NotificationChannel(
            CHANNEL_ID,
            localizedText(language, "Daily Step Progress"),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = localizedText(language, "Progress notifications at each 1,000-step milestone.")
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
