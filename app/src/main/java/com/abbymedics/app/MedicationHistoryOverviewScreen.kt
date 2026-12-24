package com.abbymedics.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DOSE_OUTCOME_MISSED
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.effectiveStartDateKey
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.todayDateKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val historyTakenColor = Color(0xFF18845B)
private val historyMissedColor = Color(0xFFC74440)
private val historyNotTakenColor = Color(0xFFE08A18)
private val historySkippedColor = Color(0xFF61758B)

private data class MedicationHistoryGroup(
    val medicationId: Long,
    val medicationName: String,
    val plan: MedicationPlanEntity?,
    val records: List<DemoDoseRecord>
)

@Composable
internal fun MedicationHistoryOverviewScreen(
    contentPadding: PaddingValues,
    doseRecords: List<DemoDoseRecord>,
    medicationPlans: List<MedicationPlanEntity>,
    onChangeDemoDoseOutcome: (DemoDoseRecord, String) -> Unit,
    onOpenCalendar: () -> Unit
) {
    var expandedMedicationId by rememberSaveable { mutableStateOf<Long?>(null) }
    val groups = remember(doseRecords, medicationPlans) {
        val recordsByMedicationId = doseRecords.groupBy { it.medicationId }
        val planIds = medicationPlans.mapTo(mutableSetOf()) { it.id }
        val planGroups = medicationPlans.map { plan ->
            MedicationHistoryGroup(
                medicationId = plan.id,
                medicationName = plan.name,
                plan = plan,
                records = recordsByMedicationId[plan.id].orEmpty()
                    .sortedWith(compareByDescending<DemoDoseRecord> { it.localDateKey }
                        .thenByDescending { it.scheduledTime })
            )
        }
        val recordsWithoutPlan = recordsByMedicationId
            .filterKeys { it !in planIds }
            .map { (id, records) ->
                MedicationHistoryGroup(
                    medicationId = id,
                    medicationName = records.firstOrNull()?.medicationName ?: "Medicine",
                    plan = null,
                    records = records.sortedWith(
                        compareByDescending<DemoDoseRecord> { it.localDateKey }
                            .thenByDescending { it.scheduledTime }
                    )
                )
            }
        (planGroups + recordsWithoutPlan).sortedByDescending { group ->
            group.records.firstOrNull()?.localDateKey
                ?: group.plan?.effectiveStartDateKey()
                ?: ""
        }
    }
    val allOutcomes = doseRecords.outcomeCounts()
    val allResolved = allOutcomes.total
    val recordedAdherence = if (allResolved == 0) 0f else allOutcomes.taken.toFloat() / allResolved

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Medication history",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "All saved plans and dose records on this device, grouped by medicine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OverallMedicationHistoryCard(
                planCount = groups.size,
                outcomeCounts = allOutcomes,
                adherenceFraction = recordedAdherence
            )
        }

        item {
            Text(
                text = "Medicine records (${groups.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (groups.isEmpty()) {
            item { EmptyMedicationHistoryCard() }
        } else {
            groups.forEach { group ->
                val expanded = expandedMedicationId == group.medicationId
                item(key = "med-history-${group.medicationId}") {
                    MedicationHistoryPlanCard(
                        group = group,
                        expanded = expanded,
                        onToggle = {
                            expandedMedicationId = if (expanded) null else group.medicationId
                        }
                    )
                }
                if (expanded) {
                    if (group.records.isEmpty()) {
                        item(key = "med-history-empty-${group.medicationId}") {
                            Text(
                                text = "No dose outcomes have been recorded for this plan yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 12.dp, end = 12.dp)
                            )
                        }
                    } else {
                        items(
                            items = group.records,
                            key = { "dose-${group.medicationId}-${it.localDateKey}-${it.scheduledTime}" }
                        ) { record ->
                            DoseHistoryEntryCard(
                                record = record,
                                onChangeOutcome = onChangeDemoDoseOutcome
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "How to read these records",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "“Missed — no response” means the app had no dose status before the next scheduled dose. It cannot confirm whether a dose was physically taken. A skipped dose is shown only when someone explicitly recorded it as skipped.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "These are recorded outcomes, not proof of ingestion or treatment success. Missed-dose tracking starts from the first run of this version; earlier blank dates are left unknown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenCalendar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Open 30-day calendar details")
            }
        }
    }
}

private data class DoseOutcomeCounts(
    val taken: Int,
    val missed: Int,
    val notTaken: Int,
    val skipped: Int
) {
    val total: Int get() = taken + missed + notTaken + skipped
}

private fun List<DemoDoseRecord>.outcomeCounts() = DoseOutcomeCounts(
    taken = count { it.outcome == DOSE_OUTCOME_TAKEN },
    missed = count { it.outcome == DOSE_OUTCOME_MISSED },
    notTaken = count { it.outcome == DOSE_OUTCOME_NOT_TAKEN },
    skipped = count { it.outcome == DOSE_OUTCOME_SKIPPED }
)

@Composable
private fun OverallMedicationHistoryCard(
    planCount: Int,
    outcomeCounts: DoseOutcomeCounts,
    adherenceFraction: Float
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recorded adherence",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (outcomeCounts.total == 0) "No dose outcomes saved yet"
                        else "${outcomeCounts.taken} taken of ${outcomeCounts.total} recorded outcomes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (outcomeCounts.total == 0) "—" else "${(adherenceFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = historyTakenColor
                )
            }

            StackedDoseOutcomeBar(outcomeCounts)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutcomeLegendPill("Taken", outcomeCounts.taken, historyTakenColor, Modifier.weight(1f))
                OutcomeLegendPill("Missed*", outcomeCounts.missed, historyMissedColor, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutcomeLegendPill("Not taken", outcomeCounts.notTaken, historyNotTakenColor, Modifier.weight(1f))
                OutcomeLegendPill("Skipped", outcomeCounts.skipped, historySkippedColor, Modifier.weight(1f))
            }
            Text(
                text = "$planCount medicine ${if (planCount == 1) "entry" else "entries"} in history",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StackedDoseOutcomeBar(counts: DoseOutcomeCounts) {
    val total = counts.total
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (total > 0) {
            listOf(
                counts.taken to historyTakenColor,
                counts.missed to historyMissedColor,
                counts.notTaken to historyNotTakenColor,
                counts.skipped to historySkippedColor
            ).forEach { (count, color) ->
                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .weight(count.toFloat())
                            .fillMaxHeight()
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun OutcomeLegendPill(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(shape = CircleShape, color = color, modifier = Modifier.size(9.dp)) {}
            Text(
                text = "$label · $count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MedicationHistoryPlanCard(
    group: MedicationHistoryGroup,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val counts = group.records.outcomeCounts()
    val plan = group.plan
    val today = todayDateKey()
    val status = when {
        plan == null -> "Plan details unavailable"
        plan.isArchived -> "Archived"
        plan.courseEndDateKey()?.let { it < today } == true -> "Planned period ended"
        else -> "Current plan"
    }
    val startDate = plan?.effectiveStartDateKey()?.let(::formatHistoryDateKey)
    val endDate = plan?.courseEndDateKey()?.let(::formatHistoryDateKey)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("💊", style = MaterialTheme.typography.titleSmall) }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.medicationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (startDate == null) status else "$status · Started $startDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (expanded) "⌃" else "⌄",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (plan != null) {
                val periodText = if (endDate == null) "Plan period: $startDate · no planned end date"
                else "Plan period: $startDate – $endDate"
                Text(periodText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val doseDetails = listOf(
                    plan.strength,
                    plan.exampleDoseText,
                    plan.exampleForm,
                    plan.exampleRoute
                ).filter(String::isNotBlank).joinToString(" · ")
                if (doseDetails.isNotBlank()) {
                    Text(doseDetails, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
                if (plan.sampleTimes().isNotEmpty()) {
                    Text(
                        text = "Scheduled times: ${plan.sampleTimes().joinToString(" · ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                plan.diagnosedCondition.takeIf(String::isNotBlank)?.let { condition ->
                    Text("Condition entered: $condition", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (group.records.isEmpty()) {
                Text("No dose outcomes recorded", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                StackedDoseOutcomeBar(counts)
                Text(
                    text = "${counts.total} dose outcomes · ${counts.taken} taken · ${counts.missed} missed · ${counts.notTaken} not taken · ${counts.skipped} skipped",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DoseHistoryEntryCard(
    record: DemoDoseRecord,
    onChangeOutcome: (DemoDoseRecord, String) -> Unit
) {
    var showCorrectionDialog by rememberSaveable(record.medicationId, record.localDateKey, record.scheduledTime) {
        mutableStateOf(false)
    }
    val (badgeColor, badgeText) = when (record.outcome) {
        DOSE_OUTCOME_TAKEN -> historyTakenColor to "Taken"
        DOSE_OUTCOME_MISSED -> historyMissedColor to "Missed · no response"
        DOSE_OUTCOME_NOT_TAKEN -> historyNotTakenColor to "Not taken"
        else -> historySkippedColor to "Skipped"
    }
    val scheduledDate = formatHistoryDateKey(record.localDateKey)
    val recordedAt = formatExactRecordTime(record.recordedAtMillis)
    val updatedAt = record.outcomeUpdatedAtMillis?.let(::formatExactRecordTime)
    val eventText = when {
        updatedAt != null -> "Outcome updated at $updatedAt (local time)"
        record.outcome == DOSE_OUTCOME_MISSED -> "Automatically marked at $recordedAt (local time). No status was recorded before the next scheduled dose."
        else -> "Marked at $recordedAt (local time)"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$scheduledDate · ${record.scheduledTime}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text("Scheduled dose", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(50.dp), color = badgeColor.copy(alpha = 0.14f)) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Text(eventText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { showCorrectionDialog = true }, contentPadding = PaddingValues(horizontal = 0.dp)) {
                Text("Correct this record")
            }
        }
    }

    if (showCorrectionDialog) {
        AlertDialog(
            onDismissRequest = { showCorrectionDialog = false },
            title = { Text("Correct dose record") },
            text = {
                Text("Choose the status that best matches what you remember. The app will save when this correction was made.")
            },
            confirmButton = {},
            dismissButton = {
                Column {
                    listOf(
                        DOSE_OUTCOME_TAKEN to "Taken",
                        DOSE_OUTCOME_NOT_TAKEN to "Not taken",
                        DOSE_OUTCOME_SKIPPED to "Skipped intentionally"
                    ).forEach { (outcome, label) ->
                        TextButton(onClick = {
                            onChangeOutcome(record, outcome)
                            showCorrectionDialog = false
                        }) { Text(label) }
                    }
                    TextButton(onClick = { showCorrectionDialog = false }) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
private fun EmptyMedicationHistoryCard() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("No medication plans or dose records yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("When you add a medication plan and record dose outcomes, they will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatHistoryDateKey(value: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val date = runCatching { parser.parse(value) }.getOrNull() ?: return value
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(date)
}

private fun formatExactRecordTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(millis))
