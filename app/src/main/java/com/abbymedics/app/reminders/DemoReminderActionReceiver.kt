package com.abbymedics.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.AppLockPreferences
import com.abbymedics.app.localizedText
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DemoReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L)
        val scheduledTime = intent.getStringExtra(EXTRA_SCHEDULED_TIME).orEmpty()
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY).orEmpty()
        val requestedAction = intent.action
        NotificationManagerCompat.from(appContext).cancel(notificationId)

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            val language = AppLanguagePreferences.load(appContext)
            var feedback = "The demo dose could not be updated. Open the app to check."
            try {
                if (AppLockPreferences.load(appContext)) {
                    feedback = "Unlock Abby Medics to use notification actions."
                } else {
                    val succeeded = when (requestedAction) {
                        ACTION_MARK_DEMO_DOSE_TAKEN,
                        ACTION_MARK_DEMO_DOSE_NOT_TAKEN,
                        ACTION_MARK_DEMO_DOSE_SKIPPED ->
                            DemoReminderScheduler.recordDoseFromNotification(
                                appContext,
                                medicationId,
                                dateKey,
                                scheduledTime,
                                outcome = when (requestedAction) {
                                    ACTION_MARK_DEMO_DOSE_TAKEN -> DOSE_OUTCOME_TAKEN
                                    ACTION_MARK_DEMO_DOSE_NOT_TAKEN -> DOSE_OUTCOME_NOT_TAKEN
                                    else -> DOSE_OUTCOME_SKIPPED
                                }
                            )

                        ACTION_REMIND_DEMO_DOSE_LATER ->
                            DemoReminderScheduler.snoozeFromNotification(
                                appContext,
                                medicationId,
                                dateKey,
                                scheduledTime
                            )

                        else -> false
                    }
                    feedback = when (requestedAction) {
                        ACTION_MARK_DEMO_DOSE_TAKEN ->
                            if (succeeded) {
                                "Demo dose recorded in local history."
                            } else {
                                "The demo dose could not be updated. Open the app to check."
                            }

                        ACTION_MARK_DEMO_DOSE_NOT_TAKEN ->
                            if (succeeded) {
                                "Demo outcome saved as not taken."
                            } else {
                                "The demo dose could not be updated. Open the app to check."
                            }

                        ACTION_MARK_DEMO_DOSE_SKIPPED ->
                            if (succeeded) {
                                "Demo slot saved as skipped."
                            } else {
                                "The demo dose could not be updated. Open the app to check."
                            }

                        ACTION_REMIND_DEMO_DOSE_LATER ->
                            if (succeeded) {
                                "Reminder set for 5 minutes."
                            } else {
                                "Could not schedule the reminder. Check notification settings."
                            }

                        else -> "The demo dose could not be updated. Open the app to check."
                    }
                }
            } catch (_: Exception) {
                feedback = "The demo dose could not be updated. Open the app to check."
            } finally {
                val localizedFeedback = localizedText(language, feedback)
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(appContext, localizedFeedback, Toast.LENGTH_SHORT).show()
                }
                pendingResult.finish()
            }
        }
    }
}