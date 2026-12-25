package com.abbymedics.app.reminders

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.abbymedics.app.data.AbbyMedicsDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-aligns all medication alarms with the phone's clock after a reboot,
 * manual time/timezone change, app update, or exact-alarm permission grant.
 */
class AlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val exactAlarmChanged = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        val shouldReschedule = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            exactAlarmChanged
        if (!shouldReschedule) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (!DemoReminderScheduler.areEnabled(appContext)) return@launch
                DemoReminderNotifications.ensureNotificationChannel(appContext)
                val plans = AbbyMedicsDatabase.getInstance(appContext)
                    .medicationPlanDao()
                    .observeAll()
                    .first()
                DemoReminderScheduler.enable(appContext, plans)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
