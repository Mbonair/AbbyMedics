package com.abbymedics.app.reminders

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.abbymedics.app.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.todayDateKey

@Composable
fun DemoReminderCard(medications: List<MedicationPlanEntity>) {
    val context = LocalContext.current
    val todayKey = todayDateKey()
    val activePlans = medications.filter {
        !it.isArchived && (it.courseEndDateKey()?.let { end -> todayKey <= end } ?: true)
    }
    var remindersEnabled by remember(context) {
        mutableStateOf(DemoReminderScheduler.areEnabled(context))
    }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingAction
        pendingAction = null
        if (granted) action?.invoke()
        else status = "Notifications permission was not granted. You can change it in Android Settings."
    }

    fun requestPermissionThen(action: () -> Unit) {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    LaunchedEffect(remindersEnabled, activePlans) {
        if (remindersEnabled) {
            if (activePlans.isEmpty()) {
                DemoReminderScheduler.disable(context)
                remindersEnabled = false
            } else {
                DemoReminderScheduler.enable(context, activePlans)
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "OPTIONAL DEMO REMINDERS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (activePlans.isEmpty()) "Add a demo plan to schedule reminders."
                else "Reminders follow each plan's sample schedule and countdown setting.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "These reminders are for testing the app. Android may deliver them later than the sample time, so they are not suitable for medication timing.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = {
                    if (remindersEnabled) {
                        DemoReminderScheduler.disable(context)
                        remindersEnabled = false
                        status = "Demo reminders are off."
                    } else if (activePlans.isEmpty()) {
                        status = "Add a demo plan before enabling reminders."
                    } else {
                        requestPermissionThen {
                            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                                DemoReminderScheduler.enable(context, activePlans)
                                remindersEnabled = true
                                status = "Demo reminders enabled for your sample schedules."
                            } else {
                                status = "Turn on Abby Medics notifications in Android Settings, then try again."
                            }
                        }
                    }
                },
                enabled = remindersEnabled || activePlans.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (remindersEnabled) "Turn off demo reminders" else "Enable demo reminders")
            }
            OutlinedButton(
                onClick = {
                    requestPermissionThen {
                        status = if (DemoReminderNotifications.showTest(context)) {
                            "Test notification sent."
                        } else {
                            "Turn on Abby Medics notifications in Android Settings to see the test."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Send test notification")
            }
            status?.let { Text(text = it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
fun DemoReminderTimingCard(medications: List<MedicationPlanEntity>) {
    val context = LocalContext.current
    val todayKey = todayDateKey()
    val eligiblePlans = medications.filter {
        !it.isArchived && (it.courseEndDateKey()?.let { end -> todayKey <= end } ?: true)
    }
    var advanceMinutes by remember(context) {
        mutableIntStateOf(DemoReminderScheduler.advanceMinutes(context))
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Countdown timing", style = MaterialTheme.typography.titleMedium)
            Text(
                "Reminders repeat every 5 minutes from the selected lead time until the sample time.",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60).forEach { minutes ->
                    FilterChip(
                        selected = advanceMinutes == minutes,
                        onClick = {
                            advanceMinutes = minutes
                            DemoReminderScheduler.updateAdvanceMinutes(
                                context,
                                minutes,
                                eligiblePlans
                            )
                        },
                        label = { Text("$minutes minutes") }
                    )
                }
            }
        }
    }
}
