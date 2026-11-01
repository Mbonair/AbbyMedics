package com.abbymedics.app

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
    }
}
