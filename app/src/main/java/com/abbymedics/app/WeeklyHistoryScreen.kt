package com.abbymedics.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DOSE_OUTCOME_MISSED
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.MedicationPlanEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val ALL_PLANS_FILTER = "all"
private const val OUTCOME_FILTER_ALL = "all"
private const val OUTCOME_FILTER_TAKEN = "taken"
private const val OUTCOME_FILTER_MISSED = "missed"
private const val OUTCOME_FILTER_NOT_TAKEN = "not_taken"
private const val OUTCOME_FILTER_SKIPPED = "skipped"

@Composable
internal fun WeeklyHistoryScreen(
    contentPadding: PaddingValues,
    doseRecords: List<DemoDoseRecord>,
    medicationPlans: List<MedicationPlanEntity>,
    onChangeDemoDoseOutcome: (DemoDoseRecord, String) -> Unit,
    onDeleteDemoDose: (DemoDoseRecord) -> Unit
) {
    var showCalendarView by rememberSaveable { mutableStateOf(false) }
    if (!showCalendarView) {
        MedicationHistoryOverviewScreen(
            contentPadding = contentPadding,
            doseRecords = doseRecords,
            medicationPlans = medicationPlans,
            onChangeDemoDoseOutcome = onChangeDemoDoseOutcome,
            onOpenCalendar = { showCalendarView = true }
        )
        return
    }

    val appLanguage = LocalAppLanguage.current
    var windowOffset by rememberSaveable { mutableStateOf(0) }
    var selectedDateKey by rememberSaveable { mutableStateOf(historyDateKey(Date())) }
    var selectedPlanId by rememberSaveable { mutableStateOf(ALL_PLANS_FILTER) }
    var selectedOutcomeFilter by rememberSaveable { mutableStateOf(OUTCOME_FILTER_ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val selectedPlan = medicationPlans.firstOrNull { it.id.toString() == selectedPlanId }
    val filterAllPlans = selectedPlanId == ALL_PLANS_FILTER || selectedPlan == null

    val filteredDoseRecords = remember(
        doseRecords,
        selectedPlanId,
        selectedPlan,
        selectedOutcomeFilter,
        searchQuery
    ) {
        doseRecords.filter { record ->
            val planMatches = filterAllPlans || record.medicationId.toString() == selectedPlanId
            val outcomeMatches = when (selectedOutcomeFilter) {
                OUTCOME_FILTER_TAKEN -> record.outcome == DOSE_OUTCOME_TAKEN
                OUTCOME_FILTER_MISSED -> record.outcome == DOSE_OUTCOME_MISSED
                OUTCOME_FILTER_NOT_TAKEN -> record.outcome == DOSE_OUTCOME_NOT_TAKEN
                OUTCOME_FILTER_SKIPPED -> record.outcome == DOSE_OUTCOME_SKIPPED
                else -> true
            }
            val query = searchQuery.trim()
            val searchMatches = query.isEmpty() ||
                record.medicationName.contains(query, ignoreCase = true) ||
                record.scheduledTime.contains(query, ignoreCase = true)
            planMatches && outcomeMatches && searchMatches
        }
    }

    val days = remember(windowOffset, filteredDoseRecords) {
        buildHistoryWindow(windowOffset, filteredDoseRecords)
    }
    val selectedDay = days.firstOrNull { it.dateKey == selectedDateKey } ?: days.last()
    val takenEntries = days.sumOf { day -> day.records.count { it.outcome == DOSE_OUTCOME_TAKEN } }
    val missedEntries = days.sumOf { day -> day.records.count { it.outcome == DOSE_OUTCOME_MISSED } }
    val notTakenEntries = days.sumOf { day -> day.records.count { it.outcome == DOSE_OUTCOME_NOT_TAKEN } }
    val skippedEntries = days.sumOf { day -> day.records.count { it.outcome == DOSE_OUTCOME_SKIPPED } }
    val daysWithEntries = days.count { it.records.isNotEmpty() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header 1: 30-day Dose History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "30-day Dose History",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This calendar summarizes your saved daily dose outcomes and adherence records over the last 30 days.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HistoryCalendarHeroIllustration(modifier = Modifier.padding(start = 8.dp))
            }
        }

        item {
            OutlinedButton(
                onClick = { showCalendarView = false },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Back to all medication history")
            }
        }

        // Keep Going Tip Banner
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📊", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Keep going!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tracking your medication helps you build healthier habits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Filter 1: Show History For
        item {
            HistoryPlanFilterCard(
                plans = medicationPlans,
                selectedPlan = if (filterAllPlans) null else selectedPlan,
                onSelectPlan = { selectedPlanId = it }
            )
        }

        // Filter 2: Show Outcomes
        item {
            HistoryOutcomeFilterCard(
                selectedOutcome = selectedOutcomeFilter,
                onSelectOutcome = { selectedOutcomeFilter = it }
            )
        }

        // Filter 3: Search History
        item {
            HistorySearchCard(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
        }

        // 30-day Window Navigation Card
        item {
            HistoryWindowNavigationCard(
                rangeLabel = formatHistoryRange(days, appLanguage),
                isCurrentWindow = windowOffset == 0,
                onPrevious = {
                    windowOffset -= 1
                    selectedDateKey = buildHistoryWindow(windowOffset, filteredDoseRecords).last().dateKey
                },
                onNext = {
                    if (windowOffset < 0) {
                        windowOffset += 1
                        selectedDateKey = buildHistoryWindow(windowOffset, filteredDoseRecords).last().dateKey
                    }
                }
            )
        }

        // Filter Tip Banner
        item {
            HistoryTipBanner(
                tipText = "You can filter by treatment plan or outcome to find specific records faster."
            )
        }

        // Hero Header 2: Adherence Timeline & Degree Review
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Adherence Timeline & Degree Review",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your medication adherence summary at a glance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AdherenceHeroIllustration(modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Degree Status Adherence Gauge Card
        item {
            AdherenceDegreeTimelineCard(
                taken = takenEntries,
                missed = missedEntries,
                notTaken = notTakenEntries,
                skipped = skippedEntries
            )
        }

        // Sample Activity Card
        item {
            HistorySummaryCard(
                takenEntries = takenEntries,
                missedEntries = missedEntries,
                notTakenEntries = notTakenEntries,
                skippedEntries = skippedEntries,
                daysWithEntries = daysWithEntries
            )
        }

        // Interactive Calendar Card
        item {
            HistoryCalendarCard(
                days = days,
                selectedDateKey = selectedDay.dateKey,
                onSelectDay = { selectedDateKey = it }
            )
        }

        // Selected Day Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        text = formatHistoryDay(selectedDay, appLanguage),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "View your saved adherence entries for this day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Selected Day Entries or Empty View
        if (selectedDay.records.isEmpty()) {
            item {
                EmptyHistoryDayCard(
                    filtersActive = !filterAllPlans ||
                        selectedOutcomeFilter != OUTCOME_FILTER_ALL || searchQuery.isNotBlank()
                )
            }
        } else {
            item {
                HistorySelectedDaySummaryCard(records = selectedDay.records)
            }
            items(
                items = selectedDay.records,
                key = {
                    "record-" + it.localDateKey + "-" + it.medicationId + "-" + it.scheduledTime
                }
            ) { record ->
                HistoryRecordCard(
                    record = record,
                    onChangeOutcome = onChangeDemoDoseOutcome,
                    onDelete = onDeleteDemoDose
                )
            }
        }

        // Footer Privacy Note Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Note: Entries are stored on this device. They are sample app activity and are not synced.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Calendar Tip Card
        item {
            HistoryTipBanner(
                tipText = "You can tap a different day in the calendar to view its entries."
            )
        }
    }
}

@Composable
private fun HistoryPlanFilterCard(
    plans: List<MedicationPlanEntity>,
    selectedPlan: MedicationPlanEntity?,
    onSelectPlan: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📚", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Show history for",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedPlan?.name ?: "All treatment plans",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All treatment plans", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectPlan(ALL_PLANS_FILTER)
                            expanded = false
                        }
                    )
                    plans.forEach { plan ->
                        DropdownMenuItem(
                            text = { Text(plan.name, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onSelectPlan(plan.id.toString())
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryOutcomeFilterCard(
    selectedOutcome: String,
    onSelectOutcome: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val label = when (selectedOutcome) {
        OUTCOME_FILTER_TAKEN -> "Taken only"
        OUTCOME_FILTER_MISSED -> "Missed automatically only"
        OUTCOME_FILTER_NOT_TAKEN -> "Not taken only"
        OUTCOME_FILTER_SKIPPED -> "Skipped only"
        else -> "All outcomes"
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📊", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Show outcomes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All outcomes", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectOutcome(OUTCOME_FILTER_ALL)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Taken only", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectOutcome(OUTCOME_FILTER_TAKEN)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Missed automatically only", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectOutcome(OUTCOME_FILTER_MISSED)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Not taken only", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectOutcome(OUTCOME_FILTER_NOT_TAKEN)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Skipped only", fontWeight = FontWeight.Bold) },
                        onClick = {
                            onSelectOutcome(OUTCOME_FILTER_SKIPPED)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorySearchCard(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Search history",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search by medicine name or sample time", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                singleLine = true
            )
        }
    }
}

@Composable
private fun HistoryWindowNavigationCard(
    rangeLabel: String,
    isCurrentWindow: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isCurrentWindow) "Current 30-day window" else "Past 30-day window",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = rangeLabel,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("‹ Previous", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onNext,
                    enabled = !isCurrentWindow,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Next ›", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdherenceDegreeTimelineCard(
    taken: Int,
    missed: Int,
    notTaken: Int,
    skipped: Int
) {
    val total = taken + missed + notTaken + skipped
    val adherenceRate = if (total > 0) (taken.toFloat() / total * 100f) else 0f

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🛡️", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = if (total == 0) "Degree Status: No Data Recorded" else "Degree Status: Active Review",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular Adherence Gauge
                Box(
                    modifier = Modifier.size(70.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.outlineVariant
                    val progressColor = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidthPx = 8.dp.toPx()
                        val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)
                        val topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)

                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidthPx)
                        )
                        drawArc(
                            color = progressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (adherenceRate / 100f).coerceIn(0.05f, 1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "%.0f%%".format(Locale.US, adherenceRate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Adherence Rate",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "%.1f%% (%d of %d doses taken)".format(Locale.US, adherenceRate, taken, total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { (adherenceRate / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            Text(
                        text = "Recorded outcomes only. A missed label means no response was saved before the next scheduled dose.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HistorySummaryCard(
    takenEntries: Int,
    missedEntries: Int,
    notTakenEntries: Int,
    skippedEntries: Int,
    daysWithEntries: Int
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("📈", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Text(
                    text = "Dose outcome summary",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ActivityLegendRow(color = MaterialTheme.colorScheme.secondary, label = "$takenEntries marked taken")
                ActivityLegendRow(color = Color(0xFFC74440), label = "$missedEntries automatically marked missed (no response)")
                ActivityLegendRow(color = Color(0xFFE08A18), label = "$notTakenEntries marked not taken")
                ActivityLegendRow(color = MaterialTheme.colorScheme.onSurfaceVariant, label = "$skippedEntries marked skipped")
                ActivityLegendRow(color = MaterialTheme.colorScheme.primary, label = "$daysWithEntries of 30 days had saved entries")
            }

            Text(
                text = "This summarizes saved dose outcomes and does not confirm ingestion or treatment success.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityLegendRow(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier.size(10.dp)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HistoryCalendarCard(
    days: List<HistoryDay>,
    selectedDateKey: String,
    onSelectDay: (String) -> Unit
) {
    val firstDay = Calendar.getInstance().apply { time = days.first().date }
    val leadingEmptyCells = (firstDay.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    val calendarCells: List<HistoryDay?> = List(leadingEmptyCells) { null } + days
    val rows = calendarCells.chunked(7)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tap a day to view its adherence entries",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Weekday Headers
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Days Grid
            rows.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        HistoryCalendarDay(
                            day = day,
                            selected = day?.dateKey == selectedDateKey,
                            modifier = Modifier.weight(1f),
                            onSelectDay = onSelectDay
                        )
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Legend below grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🟢 Taken", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(16.dp))
                Text("🔴 Not taken", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(16.dp))
                Text("🔘 Skipped", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HistoryCalendarDay(
    day: HistoryDay?,
    selected: Boolean,
    modifier: Modifier,
    onSelectDay: (String) -> Unit
) {
    if (day == null) {
        Spacer(modifier = modifier.height(44.dp))
        return
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .clickable { onSelectDay(day.dateKey) },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            modifier = Modifier.size(36.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = SimpleDateFormat("d", Locale.getDefault()).format(day.date),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                val hasTaken = day.records.any { it.outcome == DOSE_OUTCOME_TAKEN }
                val hasMissed = day.records.any { it.outcome == DOSE_OUTCOME_MISSED }
                val hasNotTaken = day.records.any { it.outcome == DOSE_OUTCOME_NOT_TAKEN }
                val hasSkipped = day.records.any { it.outcome == DOSE_OUTCOME_SKIPPED }

                if (hasTaken || hasMissed || hasNotTaken || hasSkipped) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasTaken) Text("•", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall)
                        if (hasMissed) Text("•", color = if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFFC74440), style = MaterialTheme.typography.labelSmall)
                        if (hasNotTaken) Text("•", color = if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFFE08A18), style = MaterialTheme.typography.labelSmall)
                        if (hasSkipped) Text("•", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryDayCard(filtersActive: Boolean) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(70.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("📋", style = MaterialTheme.typography.headlineMedium)
            }

            Text(
                text = if (filtersActive) "No entries match these filters for this day."
                else "No adherence entries saved on this day",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (filtersActive) "Choose another date or clear a filter."
                else "Choose another day or record a dose on Home to see it here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HistorySelectedDaySummaryCard(records: List<DemoDoseRecord>) {
    val takenCount = records.count { it.outcome == DOSE_OUTCOME_TAKEN }
    val missedCount = records.count { it.outcome == DOSE_OUTCOME_MISSED }
    val notTakenCount = records.count { it.outcome == DOSE_OUTCOME_NOT_TAKEN }
    val skippedCount = records.count { it.outcome == DOSE_OUTCOME_SKIPPED }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "This day's outcomes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("🟢 $takenCount taken", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("🔴 $missedCount missed automatically (no response)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("🟠 $notTakenCount marked not taken", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("🔘 $skippedCount skipped", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(
    record: DemoDoseRecord,
    onChangeOutcome: (DemoDoseRecord, String) -> Unit,
    onDelete: (DemoDoseRecord) -> Unit
) {
    var showCorrectionDialog by rememberSaveable(record.medicationId, record.localDateKey, record.scheduledTime) {
        mutableStateOf(false)
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💊", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = record.medicationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val (badgeBg, badgeTextColor, badgeText) = when (record.outcome) {
                    DOSE_OUTCOME_TAKEN -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, "🟢 Taken")
                    DOSE_OUTCOME_MISSED -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, "🔴 Missed · no response")
                    DOSE_OUTCOME_NOT_TAKEN -> Triple(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.tertiary, "🟠 Not taken")
                    else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "🔘 Skipped")
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Scheduled: ${record.localDateKey} at ${record.scheduledTime}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showCorrectionDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Change outcome", color = MaterialTheme.colorScheme.primary)
                }

                OutlinedButton(
                    onClick = { onDelete(record) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Delete entry", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showCorrectionDialog) {
        AlertDialog(
            onDismissRequest = { showCorrectionDialog = false },
            title = { Text("Correct dose record") },
            text = { Text("Choose the status that best matches what you remember. The app saves when the correction is made.") },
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
private fun HistoryTipBanner(tipText: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("💡", style = MaterialTheme.typography.titleMedium)
            Column {
                Text("Tip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(tipText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HistoryCalendarHeroIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 120.dp, height = 110.dp),
        contentAlignment = Alignment.Center
    ) {
        val primaryContainer = MaterialTheme.colorScheme.primaryContainer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = primaryContainer,
                radius = size.minDimension / 2.1f,
                center = Offset(size.width * 0.55f, size.height * 0.5f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 2.dp,
            modifier = Modifier.size(width = 54.dp, height = 58.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📅", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun AdherenceHeroIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 120.dp, height = 110.dp),
        contentAlignment = Alignment.Center
    ) {
        val primaryContainer = MaterialTheme.colorScheme.primaryContainer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = primaryContainer,
                radius = size.minDimension / 2.1f,
                center = Offset(size.width * 0.55f, size.height * 0.5f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 2.dp,
            modifier = Modifier.size(width = 52.dp, height = 62.dp)
        ) {
            Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                )
                Text("📋", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeeklyHistoryScreenPreview() {
    WeeklyHistoryScreen(
        contentPadding = PaddingValues(0.dp),
        doseRecords = emptyList(),
        medicationPlans = emptyList(),
        onChangeDemoDoseOutcome = { _, _ -> },
        onDeleteDemoDose = {}
    )
}
