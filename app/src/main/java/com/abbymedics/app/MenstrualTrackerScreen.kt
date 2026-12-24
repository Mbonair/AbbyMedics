package com.abbymedics.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbymedics.app.data.MenstrualLogEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Calendar colors show entered dates and rough cycle estimates only.
private val ColorPeriod = Color(0xFFC62828)
private val ColorMidCycleEstimate = Color(0xFFFFB300)
private val ColorPredicted = Color(0xFF7B1FA2)

@Composable
internal fun MenstrualTrackerScreen(
    contentPadding: PaddingValues,
    menstrualLogs: List<MenstrualLogEntity>,
    onSaveLog: (MenstrualLogEntity) -> Unit,
    onDeleteLog: (MenstrualLogEntity) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var calendarMonthOffset by rememberSaveable { mutableStateOf(0) }

    val latestLog = menstrualLogs.firstOrNull()

    // Form states
    var startDateKey by rememberSaveable(latestLog) { mutableStateOf(latestLog?.startDateKey ?: todayDateKey()) }
    var cycleLengthText by rememberSaveable(latestLog) { mutableStateOf(latestLog?.cycleLengthDays?.toString() ?: "28") }
    var periodLengthText by rememberSaveable(latestLog) { mutableStateOf(latestLog?.periodLengthDays?.toString() ?: "5") }
    var flowIntensity by rememberSaveable(latestLog) { mutableStateOf(latestLog?.flowIntensity ?: "Medium") }
    var symptoms by rememberSaveable(latestLog) { mutableStateOf(latestLog?.symptoms ?: "") }
    var notes by rememberSaveable(latestLog) { mutableStateOf(latestLog?.notes ?: "") }

    val todayKey = todayDateKey()
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val lastPeriodDate = latestLog?.startDateKey?.let(::parseCycleDateKey)
    val cycleLength = latestLog?.cycleLengthDays?.takeIf { it in 1..366 }
    val periodLength = latestLog?.periodLengthDays?.takeIf { length ->
        cycleLength != null && length in 1..cycleLength
    }
    val canEstimate = latestLog != null &&
        lastPeriodDate != null &&
        latestLog.startDateKey <= todayKey &&
        cycleLength != null &&
        periodLength != null
    val currentCycleDay = if (canEstimate) {
        daysBetweenCycleDateKeys(requireNotNull(latestLog).startDateKey, todayKey)?.plus(1)
    } else null
    val expectedNextPeriodDate = if (canEstimate) {
        addCycleDays(requireNotNull(latestLog).startDateKey, requireNotNull(cycleLength))
    } else null
    val midCycleEstimateStart = if (canEstimate) {
        (requireNotNull(cycleLength) - 18).coerceAtLeast(requireNotNull(periodLength) + 1)
    } else null
    val midCycleEstimateEnd = if (canEstimate) {
        (requireNotNull(cycleLength) - 12).coerceAtMost(requireNotNull(cycleLength))
    } else null

    val currentPhaseName = if (!canEstimate || currentCycleDay == null) {
        null
    } else {
        val enteredCycleLength = requireNotNull(cycleLength)
        val enteredPeriodLength = requireNotNull(periodLength)
        val estimatedWindowStart = requireNotNull(midCycleEstimateStart)
        val estimatedWindowEnd = requireNotNull(midCycleEstimateEnd)
        when {
            currentCycleDay in 1..enteredPeriodLength -> "Menstrual phase"
            currentCycleDay in estimatedWindowStart..estimatedWindowEnd -> "Mid-cycle phase"
            currentCycleDay <= enteredCycleLength -> "Later-cycle phase"
            else -> "Past the entered cycle-length estimate"
        }
    }

    val cycleLengthInput = cycleLengthText.trim().toIntOrNull()
    val periodLengthInput = periodLengthText.trim().toIntOrNull()
    val validationErrors = buildList {
        if (parseCycleDateKey(startDateKey) == null) {
            add("Enter a real date in YYYY-MM-DD format.")
        } else if (startDateKey > todayKey) {
            add("The period start date can't be in the future.")
        }
        if (cycleLengthInput == null || cycleLengthInput !in 1..366) {
            add("Cycle length must be a whole number from 1 to 366 days.")
        }
        if (periodLengthInput == null || periodLengthInput !in 1..366) {
            add("Period duration must be a whole number from 1 to 366 days.")
        } else if (cycleLengthInput != null && cycleLengthInput in 1..366 && periodLengthInput > cycleLengthInput) {
            add("Period duration can't be longer than the entered cycle length.")
        }
    }

    if (showAddDialog) {
        AlertDialog(
            modifier = Modifier.imePadding(),
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (latestLog == null) "Log Period Start Date" else "Update Cycle Settings") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startDateKey,
                        onValueChange = { startDateKey = it },
                        label = { Text("Period start date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        textStyle = CycleEntryTextStyle(),
                        colors = CycleEntryFieldColors()
                    )
                    OutlinedTextField(
                        value = cycleLengthText,
                        onValueChange = { cycleLengthText = it },
                        label = { Text("Cycle length to record (days)") },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        textStyle = CycleEntryTextStyle(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = CycleEntryFieldColors()
                    )
                    OutlinedTextField(
                        value = periodLengthText,
                        onValueChange = { periodLengthText = it },
                        label = { Text("Period duration (days)") },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        textStyle = CycleEntryTextStyle(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = CycleEntryFieldColors()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Flow intensity",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Light", "Medium", "Heavy").forEach { level ->
                                FilterChip(
                                    selected = flowIntensity == level,
                                    onClick = { flowIntensity = level },
                                    label = {
                                        Text(
                                            if (level == "Light") "Light flow" else level,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = symptoms,
                        onValueChange = { symptoms = it },
                        label = { Text("Symptoms (e.g., cramps, bloating, mood)") },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        textStyle = CycleEntryTextStyle(),
                        minLines = 2,
                        colors = CycleEntryFieldColors()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        textStyle = CycleEntryTextStyle(),
                        minLines = 3,
                        colors = CycleEntryFieldColors()
                    )
                    if (validationErrors.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            validationErrors.forEach { error ->
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    Text(
                        "These entry limits catch invalid values; they do not define a healthy cycle or a contraception method.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = validationErrors.isEmpty(),
                    onClick = {
                        val existingLogId = menstrualLogs
                            .firstOrNull { it.startDateKey == startDateKey }
                            ?.id ?: 0L
                        onSaveLog(
                            MenstrualLogEntity(
                                id = existingLogId,
                                startDateKey = startDateKey,
                                cycleLengthDays = cycleLengthInput!!,
                                periodLengthDays = periodLengthInput!!,
                                flowIntensity = flowIntensity,
                                symptoms = symptoms,
                                notes = notes
                            )
                        )
                        showAddDialog = false
                    }
                ) { Text("Save Settings") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Menstrual & Cycle Tracker",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Record period dates and review simple cycle estimates based on the information you enter.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        item { CycleEstimateNotice() }

        // Cycle Status Card & Progress Wheel/Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CYCLE STATUS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(onClick = { showAddDialog = true }) {
                            Text(if (latestLog == null) "Log Period" else "Edit Cycle")
                        }
                    }

                    if (latestLog != null && canEstimate && currentCycleDay != null) {
                        val enteredCycleLength = requireNotNull(cycleLength)
                        val daysPastEstimate = (currentCycleDay - enteredCycleLength).coerceAtLeast(0)
                        Text(
                            text = if (daysPastEstimate > 0) {
                                "Entered date estimate passed by $daysPastEstimate days"
                            } else {
                                "Cycle day $currentCycleDay (estimate)"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Estimated phase: $currentPhaseName",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Based on the entered start date and cycle length.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val progress = (currentCycleDay.toFloat() / enteredCycleLength).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Last entered start: ${latestLog.startDateKey}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Next date (estimate): $expectedNextPeriodDate", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    } else if (latestLog != null) {
                        Text(
                            text = "A cycle estimate isn't available. Edit the saved date and length values to correct them.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "No period recorded yet. Tap 'Log Period' to set up your cycle dates.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Color Legend Card
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Calendar Color Legend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendBadge(color = ColorPeriod, label = "Entered period duration", modifier = Modifier.weight(1f))
                            LegendBadge(color = ColorMidCycleEstimate, label = "Estimated mid-cycle phase", modifier = Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendBadge(color = ColorPredicted, label = "Expected period (estimate)", modifier = Modifier.weight(1f))
                            LegendBadge(color = MaterialTheme.colorScheme.surfaceVariant, label = "Other dates", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Actual Monthly Interactive Calendar Grid
        item {
            val displayCal = Calendar.getInstance().apply {
                add(Calendar.MONTH, calendarMonthOffset)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val monthYearTitle = SimpleDateFormat("MMMM yyyy", Locale.US).format(displayCal.time)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Month Navigation Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { calendarMonthOffset-- }) {
                            Text("‹ Prev Month")
                        }
                        Text(
                            text = monthYearTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { calendarMonthOffset++ }) {
                            Text("Next Month ›")
                        }
                    }

                    // Weekday Headers
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dayLabel ->
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Days Grid
                    val maxDaysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    var firstDayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) - 2
                    if (firstDayOfWeek < 0) firstDayOfWeek += 7

                    val dayCells = buildList {
                        repeat(firstDayOfWeek) { add(null) }
                        for (d in 1..maxDaysInMonth) { add(d) }
                    }

                    dayCells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            week.forEach { dayNum ->
                                if (dayNum != null) {
                                    val cellCal = (displayCal.clone() as Calendar).apply {
                                        set(Calendar.DAY_OF_MONTH, dayNum)
                                    }
                                    val cellDateStr = sdf.format(cellCal.time)
                                    val isToday = cellDateStr == todayKey

                                    val cellColor = if (canEstimate) {
                                        val savedLog = requireNotNull(latestLog)
                                        val dayDiff = daysBetweenCycleDateKeys(savedLog.startDateKey, cellDateStr)
                                        val cycleDays = requireNotNull(cycleLength)
                                        val enteredPeriodDays = requireNotNull(periodLength)
                                        val windowStart = requireNotNull(midCycleEstimateStart)
                                        val windowEnd = requireNotNull(midCycleEstimateEnd)
                                        if (dayDiff != null && dayDiff > 0) {
                                            val cycleIndex = (dayDiff - 1) / cycleDays
                                            val dayInCycle = ((dayDiff - 1) % cycleDays) + 1
                                            when {
                                                dayInCycle in 1..enteredPeriodDays ->
                                                    if (cycleIndex == 0) ColorPeriod else ColorPredicted
                                                dayInCycle in windowStart..windowEnd -> ColorMidCycleEstimate
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    } else MaterialTheme.colorScheme.surfaceVariant

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(cellColor)
                                            .then(
                                                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            color = when (cellColor) {
                                                ColorMidCycleEstimate -> Color(0xFF332500)
                                                ColorPeriod, ColorPredicted -> Color.White
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(38.dp))
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                }
            }
        }

        // Cycle Length Trends & Analytics Graph
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Entered cycle length values", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (menstrualLogs.isNotEmpty()) {
                        Text("Values entered in recent logs:", style = MaterialTheme.typography.bodyMedium)
                        menstrualLogs.take(5).forEachIndexed { idx, log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Log #${idx + 1} (${log.startDateKey}):", style = MaterialTheme.typography.bodySmall)
                                Text("${log.cycleLengthDays} days (${log.periodLengthDays} days period)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        val recordedLengths = menstrualLogs.take(5)
                            .map { it.cycleLengthDays }
                            .filter { it in 1..366 }
                        if (recordedLengths.size >= 2) {
                            Text(
                                text = "Entered values range from ${recordedLengths.minOrNull()} to ${recordedLengths.maxOrNull()} days across ${recordedLengths.size} logs. This is a summary of saved entries, not a regularity assessment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                "Save at least two valid entries to compare the numbers entered. No cycle regularity status is calculated.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text("Log your period start dates to view historical cycle length trends.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Past Log History
        item {
            Text("Logged Period History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        if (menstrualLogs.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("No period logs saved", style = MaterialTheme.typography.titleMedium)
                        Text("Your past period logs will appear here.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(menstrualLogs) { log ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Period Start: ${log.startDateKey}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onDeleteLog(log) }) {
                                Text("Delete", color = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(text = "Entered cycle length: ${log.cycleLengthDays} days | Entered period duration: ${log.periodLengthDays} days", style = MaterialTheme.typography.bodyMedium)
                        if (log.symptoms.isNotBlank()) {
                            Text(text = "Symptoms: ${log.symptoms}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (log.notes.isNotBlank()) {
                            Text(text = "Notes: ${log.notes}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CycleEntryFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurface,
    errorTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    errorContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    errorCursorColor = MaterialTheme.colorScheme.error,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
    errorBorderColor = MaterialTheme.colorScheme.error,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    errorLabelColor = MaterialTheme.colorScheme.error,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun CycleEntryTextStyle(): TextStyle = MaterialTheme.typography.bodyLarge.copy(
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.onSurface
)

@Composable
private fun CycleEstimateNotice() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Calendar estimates are for tracking only", fontWeight = FontWeight.Bold)
            Text(
                "They do not identify safe days, ovulation, or pregnancy risk and must not be used to avoid pregnancy. This tracker does not implement the CDC Standard Days Method. CDC guidance describes that separate method for cycles of 26–32 days and days 8–19; those rules are not applied here. Timing can vary even when cycles seem regular.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun LegendBadge(color: Color, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, maxLines = 2)
    }
}

private fun todayDateKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

private fun parseCycleDateKey(dateKey: String): Date? {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    val parsed = runCatching { formatter.parse(dateKey) }.getOrNull() ?: return null
    return parsed.takeIf { formatter.format(it) == dateKey }
}

private fun daysBetweenCycleDateKeys(startDateKey: String, endDateKey: String): Int? {
    val start = parseCycleDateKey(startDateKey) ?: return null
    val end = parseCycleDateKey(endDateKey) ?: return null
    return ((end.time - start.time) / 86_400_000L).toInt()
}

private fun addCycleDays(startDateKey: String, days: Int): String? {
    val start = parseCycleDateKey(startDateKey) ?: return null
    val calendar = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"), Locale.US).apply {
        time = start
        add(Calendar.DAY_OF_YEAR, days)
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }.format(calendar.time)
}
