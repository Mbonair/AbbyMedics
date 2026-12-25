package com.abbymedics.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DOSE_OUTCOME_MISSED
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.currentSecondOfDay
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.scheduledSecondOfDay
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun ActiveMedicationCard(
    medication: MedicationPlanEntity,
    todayDoseRecords: List<DemoDoseRecord>,
    isScheduledToday: Boolean,
    statusLabel: String,
    statusMessage: String,
    completedDemoEntryCount: Int?,
    courseDayNumber: Int?,
    courseDurationDays: Int?,
    futureSampleSlotCount: Int?,
    onRecordDemoDose: (MedicationPlanEntity, String, String) -> Unit,
    onScheduleDemoSnooze: (MedicationPlanEntity, String, Long) -> Boolean,
    onUndoDemoDose: (DemoDoseRecord) -> Unit,
    onOpenMedicines: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val scheduledTimes = medication.sampleTimes().sortedBy { scheduledSecondOfDay(it) ?: Int.MAX_VALUE }
    val pendingTime = if (isScheduledToday) {
        scheduledTimes.firstOrNull { time ->
            todayDoseRecords.none { it.medicationId == medication.id && it.scheduledTime == time }
        }
    } else null
    var nowSecondOfDay by remember { mutableIntStateOf(currentSecondOfDay()) }
    LaunchedEffect(pendingTime) {
        if (pendingTime != null) {
            while (true) {
                nowSecondOfDay = currentSecondOfDay()
                delay(1000.milliseconds)
            }
        }
    }
    var showVisualGuide by remember(medication.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val userProfile = remember { UserProfilePreferences.load(context) }

    if (showVisualGuide) {
        MedicationVisualGuideDialog(
            medicationName = medication.name,
            strength = medication.strength,
            dosageInstructions = medication.exampleDoseText.ifBlank { medication.exampleForm },
            administrationRoute = medication.exampleRoute.ifBlank { medication.exampleForm },
            scheduledTime = pendingTime.orEmpty(),
            canRecordDose = pendingTime != null,
            userProfile = userProfile,
            onMarkTaken = {
                pendingTime?.let { onRecordDemoDose(medication, it, DOSE_OUTCOME_TAKEN) }
                showVisualGuide = false
            },
            onRecordNotTaken = {
                pendingTime?.let { onRecordDemoDose(medication, it, DOSE_OUTCOME_NOT_TAKEN) }
                showVisualGuide = false
            },
            onSkip = {
                pendingTime?.let { onRecordDemoDose(medication, it, DOSE_OUTCOME_SKIPPED) }
                showVisualGuide = false
            },
            onDismiss = { showVisualGuide = false }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header: TODAY'S PLAN & Next Dose Due Now Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💊", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Live Next Dose Countdown Badge (hours : minutes : seconds remaining)
                NextDoseCountdownBadge(
                    pendingTime = pendingTime,
                    isScheduledToday = isScheduledToday,
                    nowSecondOfDay = nowSecondOfDay
                )
            }

            // Plan Name & Active Patient Plan Badge
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = medication.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Active Patient Plan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Details Grid (Strength, Dosage amount, Form, Route)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MedicationDetailTile("Strength", medication.strength.ifBlank { "200 mg" }, Modifier.weight(1f))
                MedicationDetailTile("Dosage amount", medication.exampleDoseText.ifBlank { "2 tablets" }, Modifier.weight(1f))
                MedicationDetailTile("Form", medication.exampleForm.ifBlank { "Coated tablets" }, Modifier.weight(1f))
                MedicationDetailTile("Route", medication.exampleRoute.ifBlank { "Oral route" }, Modifier.weight(1f))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Course Progress Section (with 5-step nodes)
            if (courseDayNumber != null && courseDurationDays != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Course progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Day $courseDayNumber of $courseDurationDays", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    // Stepper nodes (1 to 5)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (step in 1..minOf(courseDurationDays, 5)) {
                            val isCompleted = step <= courseDayNumber
                            Surface(
                                shape = CircleShape,
                                color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = step.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (step < minOf(courseDurationDays, 5)) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .background(
                                            color = if (step < courseDayNumber) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }

                    Text("Shows elapsed treatment schedule days only.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Future scheduled doses card
            futureSampleSlotCount?.let { count ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("$count remaining", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Counts future unrecorded times in this treatment plan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            MedicationGuideEntry(onClick = { showVisualGuide = true })

            // Scheduled Doses Slots & Adherence Action Buttons
            if (isScheduledToday) {
                scheduledTimes.forEach { scheduledTime ->
                    val record = todayDoseRecords.firstOrNull {
                        it.medicationId == medication.id && it.scheduledTime == scheduledTime
                    }
                    DoseSlotRow(
                        scheduledTime = scheduledTime,
                        record = record,
                        onRemindLater = { delayMinutes ->
                            onScheduleDemoSnooze(medication, scheduledTime, delayMinutes)
                        },
                        onRecord = { outcome ->
                            onRecordDemoDose(medication, scheduledTime, outcome)
                        },
                        onUndoRecord = { record?.let { onUndoDemoDose(it) } },
                        onOpenHistory = onOpenHistory
                    )
                }
            } else {
                Text(
                    statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onOpenMedicines,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text("View medication plans", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MedicationGuideEntry(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "View Visual Guide & Administration",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "View guidance for this medication plan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MedicationDetailTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, fontWeight = FontWeight.Medium)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2)
    }
}

private fun formatHomeScheduledTime(time: String): String {
    val parsed = com.abbymedics.app.data.parseClockTime(time) ?: return time
    val suffix = if (parsed.hour < 12) "AM" else "PM"
    val displayHour = when (val twelveHour = parsed.hour % 12) { 0 -> 12; else -> twelveHour }
    return if (parsed.second == 0) {
        "%02d:%02d %s".format(Locale.US, displayHour, parsed.minute, suffix)
    } else {
        "%02d:%02d:%02d %s".format(Locale.US, displayHour, parsed.minute, parsed.second, suffix)
    }
}

private fun formatCountdownDuration(totalSeconds: Int): String {
    val absSeconds = abs(totalSeconds)
    val hours = absSeconds / 3600
    val minutes = (absSeconds % 3600) / 60
    val seconds = absSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

@Composable
private fun NextDoseCountdownBadge(
    pendingTime: String?,
    isScheduledToday: Boolean,
    nowSecondOfDay: Int
) {
    if (pendingTime == null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (isScheduledToday) "Today's plan" else "Next dose",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = if (isScheduledToday) "All done" else "Rest day",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        return
    }

    val targetSecond = scheduledSecondOfDay(pendingTime)
    val diffSeconds = targetSecond?.let { it - nowSecondOfDay }
    val isApproaching = diffSeconds != null && diffSeconds in 1..900
    val isDueNow = diffSeconds != null && diffSeconds in -59..0
    val isOverdue = diffSeconds != null && diffSeconds < -59

    val containerColor = when {
        isDueNow || isOverdue -> MaterialTheme.colorScheme.errorContainer
        isApproaching -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    }
    val accentColor = when {
        isDueNow || isOverdue -> MaterialTheme.colorScheme.error
        isApproaching -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val onAccentColor = when {
        isDueNow || isOverdue -> MaterialTheme.colorScheme.onError
        isApproaching -> MaterialTheme.colorScheme.onTertiary
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val topLabel = when {
        isOverdue -> "Due • ${formatHomeScheduledTime(pendingTime)}"
        isDueNow -> "Due now • ${formatHomeScheduledTime(pendingTime)}"
        else -> "Next • ${formatHomeScheduledTime(pendingTime)}"
    }
    val countdownText = when {
        diffSeconds == null -> formatHomeScheduledTime(pendingTime)
        isDueNow -> "00:00:00"
        isOverdue -> "+${formatCountdownDuration(diffSeconds)}"
        else -> formatCountdownDuration(diffSeconds)
    }
    val chipText = when {
        isOverdue -> "Overdue"
        isDueNow -> "Due now"
        else -> "Left"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = topLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = accentColor
            ) {
                Text(
                    text = chipText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = onAccentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    maxLines = 1
                )
            }
        }
    }
}

private fun homeMinuteOfDay(time: String): Int? =
    com.abbymedics.app.data.scheduledMinuteOfDay(time)

private fun homeCurrentMinuteOfDay(): Int {
    val now = java.util.Calendar.getInstance()
    return now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
}

@Composable
private fun DoseSlotRow(
    scheduledTime: String,
    record: DemoDoseRecord?,
    onRemindLater: (Long) -> Boolean,
    onRecord: (String) -> Unit,
    onUndoRecord: () -> Unit,
    onOpenHistory: () -> Unit
) {
    var showUndoConfirmation by remember { mutableStateOf(false) }
    var showNotTakenConfirmation by remember { mutableStateOf(false) }
    var showSkipConfirmation by remember { mutableStateOf(false) }
    var showSnoozeOptions by remember { mutableStateOf(false) }
    var snoozeStatus by remember(scheduledTime) { mutableStateOf<String?>(null) }

    if (showUndoConfirmation) {
        AlertDialog(
            onDismissRequest = { showUndoConfirmation = false },
            title = { Text("Remove adherence record?") },
            text = { Text("This removes the adherence record for $scheduledTime from today and history.") },
            confirmButton = {
                TextButton(onClick = { onUndoRecord(); showUndoConfirmation = false }) { Text("Remove entry") }
            },
            dismissButton = {
                TextButton(onClick = { showUndoConfirmation = false }) { Text("Keep entry") }
            }
        )
    }

    if (showNotTakenConfirmation) {
        AlertDialog(
            onDismissRequest = { showNotTakenConfirmation = false },
            title = { Text("Record this dose as not taken?") },
            text = { Text("This records the adherence outcome.") },
            confirmButton = {
                TextButton(onClick = { onRecord(DOSE_OUTCOME_NOT_TAKEN); showNotTakenConfirmation = false }) { Text("Record not taken") }
            },
            dismissButton = {
                TextButton(onClick = { showNotTakenConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    if (showSkipConfirmation) {
        AlertDialog(
            onDismissRequest = { showSkipConfirmation = false },
            title = { Text("Skip this scheduled dose?") },
            text = { Text("This records the adherence status as skipped.") },
            confirmButton = {
                TextButton(onClick = { onRecord(DOSE_OUTCOME_SKIPPED); showSkipConfirmation = false }) { Text("Save as skipped") }
            },
            dismissButton = {
                TextButton(onClick = { showSkipConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    if (showSnoozeOptions) {
        AlertDialog(
            onDismissRequest = { showSnoozeOptions = false },
            title = { Text("Remind me later") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Choose when to receive the next reminder.")
                    listOf(5L, 10L, 15L, 30L).forEach { delayMinutes ->
                        OutlinedButton(
                            onClick = {
                                snoozeStatus = if (onRemindLater(delayMinutes)) {
                                    "Reminder scheduled successfully."
                                } else {
                                    "Turn on Abby Medics notifications in Android Settings."
                                }
                                showSnoozeOptions = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$delayMinutes minutes")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSnoozeOptions = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Scheduled Dose Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Scheduled dose",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatHomeScheduledTime(scheduledTime),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = record?.let {
                        val outcomeLabel = when (it.outcome) {
                            DOSE_OUTCOME_MISSED -> "Missed — no response before next dose"
                            DOSE_OUTCOME_NOT_TAKEN -> "Marked not taken"
                            DOSE_OUTCOME_SKIPPED -> "Marked skipped"
                            else -> "Marked taken"
                        }
                        "$outcomeLabel • ${formatDoseTime(it.recordedAtMillis)}"
                    } ?: "Not recorded yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (record != null) {
                OutlinedButton(
                    onClick = {
                        if (record.outcome == DOSE_OUTCOME_MISSED) onOpenHistory()
                        else showUndoConfirmation = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (record.outcome == DOSE_OUTCOME_MISSED) "Review in History" else "Undo",
                        color = if (record.outcome == DOSE_OUTCOME_MISSED) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (record == null) {
            // 2x2 Adherence Action Buttons Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Button 1: Mark as taken (Deep teal pill)
                    Button(
                        onClick = { onRecord(DOSE_OUTCOME_TAKEN) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text("Mark as taken", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    // Button 2: Record not taken
                    OutlinedButton(
                        onClick = { showNotTakenConfirmation = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Record not taken", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Button 3: Remind me later
                    OutlinedButton(
                        onClick = { showSnoozeOptions = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Remind me later", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    // Button 4: Skip this dose
                    OutlinedButton(
                        onClick = { showSkipConfirmation = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Skip this dose", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            snoozeStatus?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
