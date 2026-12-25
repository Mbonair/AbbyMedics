package com.abbymedics.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.reminders.DemoReminderCard
import com.abbymedics.app.reminders.DemoReminderTimingCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
internal fun SettingsScreen(
    contentPadding: PaddingValues,
    medicationPlans: List<MedicationPlanEntity>,
    appLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    isAppLockEnabled: Boolean,
    canEnableAppLock: Boolean,
    onAppLockChanged: (Boolean) -> Unit,
    onLockAppNow: () -> Unit,
    onClearDemoHistory: () -> Unit
) {
    var showClearHistoryDialog by rememberSaveable { mutableStateOf(false) }
    var clearHistoryStatus by rememberSaveable { mutableStateOf<String?>(null) }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear dose history?") },
            text = {
                Text("This permanently removes all dose entries from this device. Medication plans will remain.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearDemoHistory()
                        showClearHistoryDialog = false
                        clearHistoryStatus = "Dose history cleared."
                    }
                ) { Text("Clear history") }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("App language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Choose English or Kiswahili. Your choice is stored on this device.", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = appLanguage == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = appLanguage == AppLanguage.SWAHILI,
                            onClick = { onSelectLanguage(AppLanguage.SWAHILI) },
                            label = { Text("Kiswahili") }
                        )
                    }
                }
            }
        }
        item { DemoReminderCard(medications = medicationPlans) }
        item { DemoReminderTimingCard(medications = medicationPlans) }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "App lock",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Ask the phone to verify you before showing Abby Medics.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isAppLockEnabled) "Enabled" else "Disabled",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Uses the fingerprint or screen lock set up on this device.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = isAppLockEnabled,
                            onCheckedChange = onAppLockChanged,
                            enabled = canEnableAppLock || isAppLockEnabled
                        )
                    }
                    if (!canEnableAppLock && !isAppLockEnabled) {
                        Text(
                            text = "Set up a screen lock in your phone settings before enabling this.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (isAppLockEnabled) {
                        OutlinedButton(
                            onClick = onLockAppNow,
                            enabled = canEnableAppLock,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lock Abby Medics now")
                        }
                        if (!canEnableAppLock) {
                            Text(
                                "Set up a phone screen lock before using Lock now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Screen capture protection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Screenshots and screen recordings are allowed by default. You can block them from App Settings when needed.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Reminders use generic wording and do not show medicine names or dose times.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Dose history and medication plans stay in app storage and are excluded from Android backup and device transfer.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Data controls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Clear locally saved adherence records. Medication plans will remain available.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = { showClearHistoryDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear adherence history")
                    }
                    clearHistoryStatus?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            AppUpdateSection()
        }
    }
}

@Composable
fun AppUpdateSection() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    var updateStatus by rememberSaveable { mutableStateOf("You are on the latest version (v2.2.0)") }
    var isChecking by rememberSaveable { mutableStateOf(false) }
    var availableUpdate by rememberSaveable { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "App updates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Current version: v2.2.0 (Build 5)",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(
                onClick = {
                    isChecking = true
                    updateStatus = "Checking for updates..."
                    coroutineScope.launch(Dispatchers.IO) {
                        try {
                            val url = URL("https://raw.githubusercontent.com/Mbonair/AbbyMedics/master/version.json")
                            val connection = (url.openConnection() as HttpURLConnection).apply {
                                connectTimeout = 5000
                                readTimeout = 5000
                                requestMethod = "GET"
                            }
                            if (connection.responseCode == 200) {
                                val jsonStr = connection.inputStream.bufferedReader().use { it.readText() }
                                val json = JSONObject(jsonStr)
                                val remoteVersionCode = json.getInt("versionCode")
                                val remoteVersionName = json.getString("versionName")
                                val apkUrl = json.getString("apkUrl")
                                val releaseNotes = json.optString("releaseNotes", "New features and improvements.")

                                val currentVersionCode = 5 // Build 5
                                if (remoteVersionCode > currentVersionCode) {
                                    availableUpdate = UpdateInfo(remoteVersionCode, remoteVersionName, apkUrl, releaseNotes)
                                    showUpdateDialog = true
                                    updateStatus = "New update available: v$remoteVersionName"
                                } else {
                                    updateStatus = "You are up to date! (v2.2.0)"
                                }
                            } else {
                                updateStatus = "Could not reach update server."
                            }
                        } catch (e: Exception) {
                            updateStatus = "Update check failed. Check internet connection."
                        } finally {
                            isChecking = false
                        }
                    }
                },
                enabled = !isChecking,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isChecking) "Checking..." else "Check for updates")
            }
            Text(
                text = updateStatus,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    if (showUpdateDialog && availableUpdate != null) {
        val update = availableUpdate!!
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = { Text("Update Available (v${update.versionName})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("What's new:")
                    Text(update.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                    Text("Would you like to download this update now?")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUpdateDialog = false
                        try {
                            val request = DownloadManager.Request(Uri.parse(update.apkUrl)).apply {
                                setTitle("Abby Medics v${update.versionName}")
                                setDescription("Downloading new update...")
                                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "abbymedics-${update.versionName}.apk")
                                setAllowedOverMetered(true)
                                setAllowedOverRoaming(true)
                            }
                            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            downloadManager.enqueue(request)
                            updateStatus = "Downloading update... Check notifications."
                        } catch (e: Exception) {
                            updateStatus = "Download failed: ${e.localizedMessage}"
                        }
                    }
                ) { Text("Download") }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("Later")
                }
            }
        )
    }
}

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String
)
