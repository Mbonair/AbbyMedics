package com.abbymedics.app

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String
)

sealed interface AppUpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateCheckResult
    data class UpToDate(val currentVersionName: String) : AppUpdateCheckResult
    data object Failed : AppUpdateCheckResult
}

object AppUpdateManager {
    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/Mbonair/AbbyMedics/master/version.json"
    private const val PREFS_NAME = "app_update_prefs"
    private const val KEY_AUTO_CHECK_ENABLED = "auto_update_notifications_enabled"
    private const val KEY_LAST_NOTIFIED_VERSION_CODE = "last_notified_version_code"
    private const val CHANNEL_ID = "app_updates"
    private const val NOTIFICATION_ID = 9400
    private const val PERIODIC_WORK_NAME = "abby_medics_periodic_update_check"

    fun isAutoCheckEnabled(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_CHECK_ENABLED, true)

    fun setAutoCheckEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_AUTO_CHECK_ENABLED, enabled)
        }
        if (enabled) {
            schedulePeriodicChecks(appContext)
        } else {
            WorkManager.getInstance(appContext).cancelUniqueWork(PERIODIC_WORK_NAME)
        }
    }

    fun installedVersion(context: Context): Pair<Int, String> = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
        code to (info.versionName ?: "1.0")
    }.getOrDefault(0 to "1.0")

    fun schedulePeriodicChecks(context: Context) {
        val appContext = context.applicationContext
        if (!isAutoCheckEnabled(appContext)) return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<AppUpdateCheckWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    suspend fun checkForUpdate(context: Context): AppUpdateCheckResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val (currentCode, currentName) = installedVersion(context.applicationContext)
                val connection = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        return@withContext AppUpdateCheckResult.Failed
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val remoteCode = json.getInt("versionCode")
                    val remoteName = json.getString("versionName")
                    val apkUrl = json.getString("apkUrl")
                    val notes = json.optString("releaseNotes", "New update available.")

                    if (remoteCode > currentCode) {
                        AppUpdateCheckResult.UpdateAvailable(
                            AppUpdateInfo(remoteCode, remoteName, apkUrl, notes)
                        )
                    } else {
                        AppUpdateCheckResult.UpToDate(currentName)
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrElse { AppUpdateCheckResult.Failed }
        }

    /**
     * Checks quietly in the background and posts a system notification at most
     * once per new versionCode so users are informed without popup spam.
     */
    suspend fun checkAndNotifyIfNewer(context: Context) {
        val appContext = context.applicationContext
        if (!isAutoCheckEnabled(appContext)) return
        val result = checkForUpdate(appContext)
        if (result !is AppUpdateCheckResult.UpdateAvailable) return

        val info = result.info
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastNotified = prefs.getInt(KEY_LAST_NOTIFIED_VERSION_CODE, -1)
        if (info.versionCode <= lastNotified) return

        if (showUpdateNotification(appContext, info)) {
            prefs.edit { putInt(KEY_LAST_NOTIFIED_VERSION_CODE, info.versionCode) }
        }
    }

    @SuppressLint("MissingPermission")
    private fun showUpdateNotification(context: Context, info: AppUpdateInfo): Boolean {
        ensureNotificationChannel(context)
        val notifications = NotificationManagerCompat.from(context)
        if (!notifications.areNotificationsEnabled()) return false

        val language = AppLanguagePreferences.load(context)
        val downloadIntent = Intent(Intent.ACTION_VIEW, info.apkUrl.toUri()).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            downloadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = localizedText(language, "Abby Medics v${info.versionName} is available")
        val text = info.releaseNotes.ifBlank {
            localizedText(language, "Tap to download the latest update.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notifications.notify(NOTIFICATION_ID, notification)
        return true
    }

    private fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val language = AppLanguagePreferences.load(context)
            val channel = NotificationChannel(
                CHANNEL_ID,
                localizedText(language, "App Updates"),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = localizedText(
                    language,
                    "Notifies you once when a new version of Abby Medics is ready to download."
                )
            }
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }
}

class AppUpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        AppUpdateManager.checkAndNotifyIfNewer(applicationContext)
        return Result.success()
    }
}

@Composable
internal fun AppUpdatesSettingsCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val (installedCode, installedName) = remember(context) {
        AppUpdateManager.installedVersion(context)
    }
    var autoNotifyEnabled by remember(context) {
        mutableStateOf(AppUpdateManager.isAutoCheckEnabled(context))
    }
    var isChecking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<AppUpdateCheckResult?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "App Updates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Installed version: v$installedName (Build $installedCode)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Automatic update notifications",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Notify once in your phone's notification bar when a new version is released.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoNotifyEnabled,
                    onCheckedChange = { enabled ->
                        autoNotifyEnabled = enabled
                        AppUpdateManager.setAutoCheckEnabled(context, enabled)
                    }
                )
            }

            OutlinedButton(
                onClick = {
                    if (isChecking) return@OutlinedButton
                    isChecking = true
                    checkResult = null
                    scope.launch {
                        val result = AppUpdateManager.checkForUpdate(context)
                        checkResult = result
                        isChecking = false
                    }
                },
                enabled = !isChecking,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Checking for updates...")
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check for updates")
                }
            }

            when (val result = checkResult) {
                is AppUpdateCheckResult.UpToDate -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "You're up to date (v${result.currentVersionName}).",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                is AppUpdateCheckResult.UpdateAvailable -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Update available: v${result.info.versionName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = result.info.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, result.info.apkUrl.toUri())
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Update now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                AppUpdateCheckResult.Failed -> {
                    Text(
                        text = "Couldn't check for updates. Please check your internet connection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                null -> Unit
            }
        }
    }
}
