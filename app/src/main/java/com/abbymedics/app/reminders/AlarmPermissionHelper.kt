package com.abbymedics.app.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.abbymedics.app.Text
import com.abbymedics.app.ui.theme.AbbyMedicsTheme

data class AlarmPermissionStatus(
    val notificationsGranted: Boolean,
    val exactAlarmsGranted: Boolean,
    val fullScreenIntentGranted: Boolean,
    val drawOverlaysGranted: Boolean,
    val batteryUnrestricted: Boolean
) {
    val allCriticalGranted: Boolean
        get() = notificationsGranted && exactAlarmsGranted && fullScreenIntentGranted && drawOverlaysGranted

    val isFullyReady: Boolean
        get() = allCriticalGranted && batteryUnrestricted

    val missingCount: Int
        get() = listOf(
            notificationsGranted,
            exactAlarmsGranted,
            fullScreenIntentGranted,
            drawOverlaysGranted,
            batteryUnrestricted
        ).count { !it }
}

object AlarmPermissionHelper {
    fun checkStatus(context: Context): AlarmPermissionStatus {
        val appContext = context.applicationContext
        val notificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val alarmManager =
            appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val powerManager =
            appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager

        val notificationsGranted = NotificationManagerCompat.from(appContext).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    appContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED)

        val exactAlarmsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }

        val fullScreenIntentGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notificationManager?.canUseFullScreenIntent() == true
        } else {
            true
        }

        val drawOverlaysGranted = Settings.canDrawOverlays(appContext)
        val batteryUnrestricted = powerManager?.isIgnoringBatteryOptimizations(appContext.packageName) == true

        return AlarmPermissionStatus(
            notificationsGranted = notificationsGranted,
            exactAlarmsGranted = exactAlarmsGranted,
            fullScreenIntentGranted = fullScreenIntentGranted,
            drawOverlaysGranted = drawOverlaysGranted,
            batteryUnrestricted = batteryUnrestricted
        )
    }

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            "package:${context.packageName}".toUri()
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { openAppDetailsSettings(context) }
    }

    fun openFullScreenIntentSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                "package:${context.packageName}".toUri()
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
                .onFailure { openAppDetailsSettings(context) }
        } else {
            openNotificationSettings(context)
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                "package:${context.packageName}".toUri()
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
                .onFailure { openAppDetailsSettings(context) }
        } else {
            openAppDetailsSettings(context)
        }
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${context.packageName}".toUri()
            }
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { openAppDetailsSettings(context) }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { openAppDetailsSettings(context) }
    }

    private fun openAppDetailsSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:${context.packageName}".toUri()
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}

@Composable
internal fun AlarmPermissionsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(AlarmPermissionHelper.checkStatus(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = AlarmPermissionHelper.checkStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        status = AlarmPermissionHelper.checkStatus(context)
        if (!status.notificationsGranted) {
            AlarmPermissionHelper.openNotificationSettings(context)
        }
    }

    AlarmPermissionsCardContent(
        status = status,
        onEnableOverlays = { AlarmPermissionHelper.openOverlayPermissionSettings(context) },
        onEnableFullScreen = { AlarmPermissionHelper.openFullScreenIntentSettings(context) },
        onEnableNotifications = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                AlarmPermissionHelper.openNotificationSettings(context)
            }
        },
        onEnableExactAlarms = { AlarmPermissionHelper.openExactAlarmSettings(context) },
        onEnableBatteryUnrestricted = { AlarmPermissionHelper.openBatteryOptimizationSettings(context) },
        modifier = modifier
    )
}

@Composable
private fun AlarmPermissionsCardContent(
    status: AlarmPermissionStatus,
    onEnableOverlays: () -> Unit,
    onEnableFullScreen: () -> Unit,
    onEnableNotifications: () -> Unit,
    onEnableExactAlarms: () -> Unit,
    onEnableBatteryUnrestricted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (status.allCriticalGranted) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    }
    val borderColor = if (status.allCriticalGranted) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (status.allCriticalGranted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (status.allCriticalGranted) {
                                Icons.Default.Check
                            } else {
                                Icons.Default.Warning
                            },
                            contentDescription = null,
                            tint = if (status.allCriticalGranted) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onError
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            status.isFullyReady -> "Clock-style alarms ready"
                            status.allCriticalGranted -> "Full-screen alarms enabled"
                            else -> "Allow full-screen alarms on top of other apps"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            status.isFullyReady ->
                                "Pre-dose countdowns and exact-time alarms can wake and pop up over any app."
                            status.allCriticalGranted ->
                                "1 optional battery setting below prevents Android from silencing idle alarms."
                            else ->
                                "${status.missingCount} phone ${if (status.missingCount == 1) "setting needs" else "settings need"} approval so alarms don't stay silent."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!status.isFullyReady) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PermissionStatusRow(
                        title = "Display over other apps",
                        subtitle = "Lets alarms pop up while using other apps",
                        granted = status.drawOverlaysGranted,
                        onEnable = onEnableOverlays
                    )
                    PermissionStatusRow(
                        title = "Full-screen alarm screen",
                        subtitle = "Wakes the lock screen like the Clock app",
                        granted = status.fullScreenIntentGranted,
                        onEnable = onEnableFullScreen
                    )
                    PermissionStatusRow(
                        title = "Notifications & sound",
                        subtitle = "Required for alarm sound and buttons",
                        granted = status.notificationsGranted,
                        onEnable = onEnableNotifications
                    )
                    PermissionStatusRow(
                        title = "Alarms & reminders",
                        subtitle = "Allows exact timing on your phone clock",
                        granted = status.exactAlarmsGranted,
                        onEnable = onEnableExactAlarms
                    )
                    PermissionStatusRow(
                        title = "Unrestricted battery",
                        subtitle = "Stops Android from silencing idle alarms",
                        granted = status.batteryUnrestricted,
                        onEnable = onEnableBatteryUnrestricted
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onEnable: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(
            width = 1.dp,
            color = if (granted) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        color = if (granted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (granted) Icons.Default.Check else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (granted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.size(13.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (granted) {
                Text(
                    text = "Allowed",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Button(
                    onClick = onEnable,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Allow",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(name = "Alarm Permissions (Settings)", showBackground = true)
@Composable
private fun AlarmPermissionsSettingsPreview() {
    AbbyMedicsTheme {
        AlarmPermissionsCardContent(
            status = AlarmPermissionStatus(
                notificationsGranted = true,
                exactAlarmsGranted = true,
                fullScreenIntentGranted = true,
                drawOverlaysGranted = true,
                batteryUnrestricted = false
            ),
            onEnableOverlays = {},
            onEnableFullScreen = {},
            onEnableNotifications = {},
            onEnableExactAlarms = {},
            onEnableBatteryUnrestricted = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
