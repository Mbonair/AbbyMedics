package com.abbymedics.app

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.StgConditionCatalog
import com.abbymedics.app.data.StgConditionTopic
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DOSE_OUTCOME_MISSED
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.PLAN_ORIGIN_PATIENT_ENTERED
import com.abbymedics.app.data.PLAN_REVIEW_UNVERIFIED
import com.abbymedics.app.data.scheduledDayCodes
import com.abbymedics.app.data.courseDayNumber
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.effectiveStartDateKey
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.isScheduledOn
import com.abbymedics.app.data.ClockTime
import com.abbymedics.app.data.normalizePlanTimes
import com.abbymedics.app.data.parseClockTime
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.scheduledSecondOfDay
import com.abbymedics.app.data.suggestNextDoseTime
import com.abbymedics.app.data.todayDateKey
import com.abbymedics.app.reminders.DemoReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val WEEKDAY_OPTIONS = listOf(
    "MON" to "Mon",
    "TUE" to "Tue",
    "WED" to "Wed",
    "THU" to "Thu",
    "FRI" to "Fri",
    "SAT" to "Sat",
    "SUN" to "Sun"
)

private const val PLAN_FILTER_ALL = "all"
private const val PLAN_FILTER_CURRENT = "current"
private const val PLAN_FILTER_UPCOMING = "upcoming"
private const val PLAN_FILTER_COMPLETED = "completed"
private const val PLAN_FILTER_ARCHIVED = "archived"

@Composable
internal fun MedicationPlanManagerScreen(
    contentPadding: PaddingValues,
    plans: List<MedicationPlanEntity>,
    doseRecords: List<DemoDoseRecord>,
    profile: UserProfile = UserProfile(),
    onSave: (MedicationPlanEntity) -> Unit,
    onArchive: (MedicationPlanEntity, Boolean) -> Unit,
    onDelete: (MedicationPlanEntity) -> Unit,
    onOpenStgPage: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var editingId by rememberSaveable { mutableStateOf(0L) }
    var selectedCoursePlanId by rememberSaveable { mutableStateOf(0L) }
    var name by rememberSaveable { mutableStateOf("") }
    var diagnosedCondition by rememberSaveable { mutableStateOf("") }
    var conditionStgCode by rememberSaveable { mutableStateOf("") }
    var conditionStgPrintedPage by rememberSaveable { mutableStateOf<Int?>(null) }
    var conditionStgPdfPage by rememberSaveable { mutableStateOf<Int?>(null) }
    var showConditionPicker by rememberSaveable { mutableStateOf(false) }
    var conditionTopics by remember { mutableStateOf<List<StgConditionTopic>>(emptyList()) }
    var conditionIndexFailed by remember { mutableStateOf(false) }
    var allergyBlockMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var strength by rememberSaveable { mutableStateOf("") }
    var exampleDoseText by rememberSaveable { mutableStateOf("") }
    var exampleForm by rememberSaveable { mutableStateOf("") }
    var exampleRoute by rememberSaveable { mutableStateOf("") }
    var doseTimesCsv by rememberSaveable { mutableStateOf("06:00:00,14:00:00,22:00:00") }
    var selectedDoseIndex by rememberSaveable { mutableIntStateOf(0) }
    var reminderLeadMinutes by remember(context) {
        mutableIntStateOf(DemoReminderScheduler.advanceMinutes(context))
    }
    var selectedWeekdaysCsv by rememberSaveable {
        mutableStateOf("MON,TUE,WED,THU,FRI,SAT,SUN")
    }
    var startDateKey by rememberSaveable { mutableStateOf(todayDateKey()) }
    var courseLengthDaysText by rememberSaveable { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var selectedPlanFilter by rememberSaveable { mutableStateOf(PLAN_FILTER_ALL) }
    var planSearchQuery by rememberSaveable { mutableStateOf("") }
    var deletingPlanId by rememberSaveable { mutableStateOf(0L) }
    var deletionStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var showStayOnTrackBanner by rememberSaveable { mutableStateOf(true) }
    var savedPlanSuccessName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) { StgConditionCatalog.load(context) }
        }.onSuccess {
            conditionTopics = it
        }.onFailure {
            conditionIndexFailed = true
        }
    }

    fun resetForm() {
        editingId = 0L
        name = ""
        diagnosedCondition = ""
        conditionStgCode = ""
        conditionStgPrintedPage = null
        conditionStgPdfPage = null
        strength = ""
        exampleDoseText = ""
        exampleForm = ""
        exampleRoute = ""
        doseTimesCsv = "06:00:00,14:00:00,22:00:00"
        selectedDoseIndex = 0
        selectedWeekdaysCsv = "MON,TUE,WED,THU,FRI,SAT,SUN"
        startDateKey = todayDateKey()
        courseLengthDaysText = ""
        status = null
        allergyBlockMessage = null
    }

    if (showConditionPicker) {
        StgConditionPickerDialog(
            topics = conditionTopics,
            initialQuery = diagnosedCondition,
            onDismiss = { showConditionPicker = false },
            onSelect = { topic ->
                diagnosedCondition = topic.title
                conditionStgCode = topic.code
                conditionStgPrintedPage = topic.printedPage
                conditionStgPdfPage = topic.pdfPage
                showConditionPicker = false
            },
            onUseCustom = { condition ->
                diagnosedCondition = condition
                conditionStgCode = ""
                conditionStgPrintedPage = null
                conditionStgPdfPage = null
                showConditionPicker = false
            }
        )
    }

    allergyBlockMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { allergyBlockMessage = null },
            title = { Text("Medication allergy safety stop") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { allergyBlockMessage = null }) { Text("I understand") }
            }
        )
    }

    savedPlanSuccessName?.let { planName ->
        AlertDialog(
            onDismissRequest = { savedPlanSuccessName = null },
            title = { Text("Medication plan saved successfully") },
            text = {
                Text(
                    "'$planName' has been successfully saved. Alarms are aligned with your phone's clock and set to alert you every 5 minutes starting $reminderLeadMinutes minutes before each dose, plus an exact-time alarm. Please follow your treatment plan on time to stay healthy and strong, warrior!"
                )
            },
            confirmButton = {
                TextButton(onClick = { savedPlanSuccessName = null }) {
                    Text("Got it, follow schedule")
                }
            }
        )
    }

    fun showStartDatePicker() {
        val initial = calendarForPlanDate(startDateKey)
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                startDateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(selected.time)
            },
            initial.get(Calendar.YEAR),
            initial.get(Calendar.MONTH),
            initial.get(Calendar.DAY_OF_MONTH)
        ).apply {
            setTitle(localizedText(appLanguage, "Choose start date"))
        }.show()
    }

    fun toggleWeekday(dayCode: String) {
        val selected = selectedWeekdaysCsv.split(',').filter(String::isNotBlank).toMutableSet()
        if (!selected.add(dayCode)) selected.remove(dayCode)
        selectedWeekdaysCsv = WEEKDAY_OPTIONS.map { it.first }
            .filter { it in selected }
            .joinToString(",")
    }

    val todayKey = todayDateKey()
    val visiblePlans = plans.filter { plan ->
        val matchesFilter = when (selectedPlanFilter) {
            PLAN_FILTER_CURRENT -> !plan.isArchived && plan.isOnCourse(todayKey)
            PLAN_FILTER_UPCOMING -> !plan.isArchived && plan.effectiveStartDateKey() > todayKey
            PLAN_FILTER_COMPLETED -> !plan.isArchived &&
                plan.courseEndDateKey()?.let { todayKey > it } == true
            PLAN_FILTER_ARCHIVED -> plan.isArchived
            else -> !plan.isArchived
        }
        val query = planSearchQuery.trim()
        val matchesQuery = query.isEmpty() ||
            plan.name.contains(query, ignoreCase = true) ||
            plan.strength.contains(query, ignoreCase = true) ||
            plan.exampleDoseText.contains(query, ignoreCase = true) ||
            plan.exampleForm.contains(query, ignoreCase = true) ||
            plan.exampleRoute.contains(query, ignoreCase = true) ||
            plan.diagnosedCondition.contains(query, ignoreCase = true)
        matchesFilter && matchesQuery
    }
    val deletingPlan = plans.firstOrNull { it.id == deletingPlanId }
    if (deletingPlan != null) {
        AlertDialog(
            onDismissRequest = { deletingPlanId = 0L },
            title = { Text("Delete medication plan?") },
            text = {
                Text("This permanently deletes '${deletingPlan.name}' and its dose history from this device.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(deletingPlan)
                        deletingPlanId = 0L
                        deletionStatus = "Medication plan and its history deleted."
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlanId = 0L }) { Text("Cancel") }
            }
        )
    }

    val selectedHistoryPlan = plans.firstOrNull { it.id == selectedCoursePlanId }
    if (selectedHistoryPlan != null) {
        CourseHistoryScreen(
            contentPadding = contentPadding,
            plan = selectedHistoryPlan,
            doseRecords = doseRecords,
            onBack = { selectedCoursePlanId = 0L }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title and Hero Illustration Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Medication plans",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Manage your prescribed medications, daily intake schedules, and course durations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                MedicineHeroIllustration(modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Stay on Track Banner
        if (showStayOnTrackBanner) {
            item {
                StayOnTrackBanner(onDismiss = { showStayOnTrackBanner = false })
            }
        }

        item {
            MedicationCombinationReviewCard(
                plans = plans,
                editingPlanId = editingId,
                enteredMedicationName = name
            )
        }

        // Add / Edit Medication Plan Form Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Row with Plus Circle Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = if (editingId == 0L) "Add a medication plan" else "Edit medication plan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    MedicationAllergySafetyNotice(profile)

                    // Field 1: Medication Name
                    MedicineFormField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Medication name",
                        placeholder = "e.g., Paracetamol",
                        leadingIconText = "💊",
                        supportingText = "Enter one medicine per plan. Use the generic name where known; add other prescribed medicines as separate plans."
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Condition diagnosed by a clinician (optional)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(
                            onClick = { showConditionPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = diagnosedCondition.ifBlank { "Search the STG condition list" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (diagnosedCondition.isBlank()) "UTI, amoebiasis, typhoid, and 1,000+ other headings" else "Tap to change condition",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "Record only a diagnosis already given by a qualified clinician. STG pages are references; Abby Medics does not choose a regimen or dose for the patient.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (conditionIndexFailed) {
                            Text(
                                text = "The offline condition list could not be loaded. You can still enter the clinician's wording manually.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (conditionStgPdfPage != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "STG ${conditionStgCode} • printed page ${conditionStgPrintedPage} • PDF page ${conditionStgPdfPage}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenStgPage(conditionStgPdfPage!!) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Review this STG page", color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(
                                        text = "Read the source guideline and follow the patient's actual prescription; this is not a personalized recommendation.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (diagnosedCondition.isNotBlank()) {
                            Text(
                                text = "This custom condition is not linked to a heading in the supplied STG index.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Field 2: Strength (optional)
                    MedicineFormField(
                        value = strength,
                        onValueChange = { strength = it },
                        label = "Strength (optional)",
                        placeholder = "e.g., 500mg",
                        leadingIconText = "📊"
                    )

                    Text(
                        text = localizedText(appLanguage, "Dosage details"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Field 3: Dosage amount
                    MedicineFormField(
                        value = exampleDoseText,
                        onValueChange = { exampleDoseText = it },
                        label = "Dosage amount",
                        placeholder = "e.g., 1 tablet",
                        leadingIconText = "⚪"
                    )

                    // Field 4: Dosage form
                    MedicineFormField(
                        value = exampleForm,
                        onValueChange = { exampleForm = it },
                        label = "Dosage form",
                        placeholder = "e.g., Capsule, Tablet, Syrup",
                        leadingIconText = "💊"
                    )

                    // Field 5: Route
                    MedicineFormField(
                        value = exampleRoute,
                        onValueChange = { exampleRoute = it },
                        label = "Route",
                        placeholder = "e.g., Oral, Topical, Inhalation",
                        leadingIconText = "↗",
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )

                    // Section: Scheduled times (24-hour format)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("⏰", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Scheduled times (24-hour format)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Field 6: Dynamic wheel clock dose time picker (Hours : Minutes : Seconds)
                    val currentDoseTimes = doseTimesCsv
                        .split(',')
                        .mapNotNull(::parseClockTime)
                        .ifEmpty { listOf(ClockTime(6, 0, 0)) }
                    ScheduledDoseTimesEditor(
                        doseTimes = currentDoseTimes,
                        selectedDoseIndex = selectedDoseIndex,
                        leadMinutes = reminderLeadMinutes,
                        onSelectDoseIndex = { selectedDoseIndex = it },
                        onUpdateDoseTime = { index, updatedTime ->
                            val updatedList = currentDoseTimes.toMutableList().apply {
                                if (index in indices) this[index] = updatedTime
                            }
                            doseTimesCsv = updatedList.joinToString(",") { it.formatPadded24h() }
                            status = null
                        },
                        onAddDose = {
                            val nextDose = suggestNextDoseTime(currentDoseTimes)
                            val updatedList = currentDoseTimes + nextDose
                            doseTimesCsv = updatedList.joinToString(",") { it.formatPadded24h() }
                            selectedDoseIndex = updatedList.lastIndex
                            status = null
                        },
                        onRemoveDose = { index ->
                            if (currentDoseTimes.size > 1 && index in currentDoseTimes.indices) {
                                val updatedList = currentDoseTimes.toMutableList().apply {
                                    removeAt(index)
                                }
                                doseTimesCsv = updatedList.joinToString(",") { it.formatPadded24h() }
                                selectedDoseIndex = selectedDoseIndex.coerceAtMost(updatedList.lastIndex)
                                status = null
                            }
                        },
                        onLeadMinutesChange = { minutes ->
                            reminderLeadMinutes = minutes
                            DemoReminderScheduler.updateAdvanceMinutes(context, minutes, plans)
                        }
                    )

                    // Schedule days (7 equal-width day pills)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Schedule days",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            WEEKDAY_OPTIONS.forEach { (dayCode, label) ->
                                val isSelected = dayCode in selectedWeekdaysCsv.split(',')
                                Surface(
                                    onClick = { toggleWeekday(dayCode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Start Date button
                    OutlinedButton(
                        onClick = ::showStartDatePicker,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Start date: " + formatPlanDate(startDateKey, appLanguage),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Course length
                    MedicineFormField(
                        value = courseLengthDaysText,
                        onValueChange = { courseLengthDaysText = it.filter(Char::isDigit).take(4) },
                        label = "Course length in days (optional)",
                        placeholder = "Leave blank for no set end date",
                        keyboardType = KeyboardType.Number,
                        supportingText = "Leave blank for a plan without a set end date."
                    )

                    status?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }

                    // Save Action Button
                    Button(
                        onClick = {
                            val rawDoseTimes = doseTimesCsv.split(',').mapNotNull(::parseClockTime)
                            val parsedTimes = normalizePlanTimes(rawDoseTimes)
                            val parsedDuration = courseLengthDaysText
                                .takeIf(String::isNotBlank)
                                ?.toIntOrNull()
                            val allergyBlock = if (name.isBlank()) null else medicationAllergySaveBlock(name, profile)
                            when {
                                name.isBlank() -> status = "Enter a medication name."
                                allergyBlock != null -> {
                                    status = null
                                    allergyBlockMessage = allergyBlock
                                }
                                parsedTimes == null -> status = "Choose a unique 24-hour time for each dose."
                                selectedWeekdaysCsv.isBlank() -> status = "Choose at least one scheduled day."
                                courseLengthDaysText.isNotBlank() &&
                                    (parsedDuration == null || parsedDuration !in 1..3650) ->
                                    status = "Enter a course length from 1 to 3650 days, or leave it empty."
                                else -> {
                                    val planName = name.trim()
                                    val existing = plans.firstOrNull { it.id == editingId }
                                    onSave(
                                        MedicationPlanEntity(
                                            id = editingId,
                                            name = planName,
                                            strength = strength.trim(),
                                            sampleTimesCsv = parsedTimes.joinToString(","),
                                            exampleDoseText = exampleDoseText.trim(),
                                            exampleForm = exampleForm.trim(),
                                            exampleRoute = exampleRoute.trim(),
                                            diagnosedCondition = diagnosedCondition.trim(),
                                            conditionStgCode = conditionStgCode,
                                            conditionStgPrintedPage = conditionStgPrintedPage,
                                            conditionStgPdfPage = conditionStgPdfPage,
                                            planOrigin = existing?.planOrigin ?: PLAN_ORIGIN_PATIENT_ENTERED,
                                            reviewStatus = existing?.reviewStatus ?: PLAN_REVIEW_UNVERIFIED,
                                            isArchived = existing?.isArchived ?: false,
                                            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
                                            startDateKey = startDateKey,
                                            courseDurationDays = parsedDuration,
                                            scheduledDaysCsv = WEEKDAY_OPTIONS.map { it.first }
                                                .filter { it in selectedWeekdaysCsv.split(',') }
                                                .joinToString(",")
                                        )
                                    )
                                    savedPlanSuccessName = planName
                                    resetForm()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (editingId == 0L) "Save medication plan" else "Save changes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (editingId != 0L) {
                        OutlinedButton(onClick = ::resetForm, modifier = Modifier.fillMaxWidth()) {
                            Text("Cancel editing")
                        }
                    }
                }
            }
        }
        deletionStatus?.let { message ->
            item { Text(message, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            PlanListControlsCard(
                selectedFilter = selectedPlanFilter,
                onSelectFilter = { selectedPlanFilter = it },
                searchQuery = planSearchQuery,
                onSearchQueryChange = { planSearchQuery = it }
            )
        }
        if (visiblePlans.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("📋", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        Text(
                            text = if (selectedPlanFilter != PLAN_FILTER_ALL || planSearchQuery.isNotBlank()) {
                                "No plans match the selected search and filter."
                            } else {
                                "No plans in this list yet. Add a medication plan above to start tracking."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        items(items = visiblePlans, key = { it.id }) { plan ->
            MedicationPlanManagementCard(
                plan = plan,
                doseRecords = doseRecords,
                onOpenStgPage = onOpenStgPage,
                onEdit = {
                    editingId = plan.id
                    name = plan.name
                    diagnosedCondition = plan.diagnosedCondition
                    conditionStgCode = plan.conditionStgCode
                    conditionStgPrintedPage = plan.conditionStgPrintedPage
                    conditionStgPdfPage = plan.conditionStgPdfPage
                    strength = plan.strength
                    exampleDoseText = plan.exampleDoseText
                    exampleForm = plan.exampleForm
                    exampleRoute = plan.exampleRoute
                    val editTimes = plan.sampleTimes().mapNotNull(::parseClockTime)
                        .ifEmpty { listOf(ClockTime(6, 0, 0)) }
                    doseTimesCsv = editTimes.joinToString(",") { it.formatPadded24h() }
                    selectedDoseIndex = 0
                    selectedWeekdaysCsv = plan.scheduledDayCodes().joinToString(",")
                    startDateKey = plan.effectiveStartDateKey()
                    courseLengthDaysText = plan.courseDurationDays?.toString().orEmpty()
                    status = null
                },
                onArchive = { onArchive(plan, !plan.isArchived) },
                onDelete = { deletingPlanId = plan.id },
                onOpenCourseHistory = { selectedCoursePlanId = plan.id }
            )
        }
    }
}

@Composable
private fun CourseHistoryScreen(
    contentPadding: PaddingValues,
    plan: MedicationPlanEntity,
    doseRecords: List<DemoDoseRecord>,
    onBack: () -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val todayKey = todayDateKey()
    val startKey = plan.effectiveStartDateKey()
    val endKey = plan.courseEndDateKey()
    val historyRows = remember(plan, doseRecords, todayKey) {
        buildCourseHistoryRows(plan, doseRecords, todayKey)
    }
    val activitySummary = remember(plan, doseRecords, todayKey) {
        buildCourseActivitySummary(plan, doseRecords, todayKey)
    }
    val selectedDays = plan.scheduledDayCodes()
    val daysDescription = if (selectedDays.size == WEEKDAY_OPTIONS.size) {
        "Every day"
    } else {
        selectedDays.mapNotNull { code ->
            WEEKDAY_OPTIONS.firstOrNull { it.first == code }?.second
        }.joinToString(" • ")
    }
    val locale = if (appLanguage == AppLanguage.SWAHILI) {
        Locale.forLanguageTag("sw")
    } else {
        Locale.getDefault()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to plans")
            }
        }
        item {
            Text(
                text = "Course history",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Active Patient Plan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    if (plan.strength.isNotBlank()) Text(plan.strength)
                    if (plan.exampleDoseText.isNotBlank()) {
                        Text("Dosage Amount: " + plan.exampleDoseText)
                    }
                    if (plan.exampleForm.isNotBlank()) Text("Dosage Form: " + plan.exampleForm)
                    if (plan.exampleRoute.isNotBlank()) Text("Administration Route: " + plan.exampleRoute)
                    Text("Scheduled Times: " + plan.sampleTimes().joinToString(" • "))
                    Text("Scheduled Days: " + daysDescription)
                    Text("Start date: " + formatPlanDate(startKey, appLanguage))
                    endKey?.let {
                        Text(
                            localizedText(appLanguage, "End date") + ": " +
                                formatPlanDate(it, appLanguage)
                        )
                    }
                }
            }
        }
        activitySummary?.let { summary ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Course activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Entries recorded: " + summary.recorded + " / " + summary.planned)
                        Text(
                            "Taken: " + summary.taken +
                                " • Missed (no response): " + summary.missed +
                                " • Not taken: " + summary.notTaken +
                                " • Skipped: " + summary.skipped +
                                " • No entry: " + summary.noEntry
                        )
                        if (summary.planned > 0) {
                            LinearProgressIndicator(
                                progress = { summary.recorded.toFloat() / summary.planned },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            "These counts summarize scheduled adherence entries.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        item {
            Text(
                "Course schedule timeline",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Text(
                "Shows scheduled dose times through today.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (historyRows.isEmpty()) {
            item {
                Text(
                    if (todayKey < startKey) {
                        "This treatment plan has not started yet."
                    } else {
                        "No scheduled dose times exist in this course period."
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            items(
                items = historyRows,
                key = {
                    it.dateKey + "-" + it.scheduledTime
                }
            ) { row ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val outcomeLabel = when (row.record?.outcome) {
                            DOSE_OUTCOME_TAKEN -> "Taken"
                            DOSE_OUTCOME_MISSED -> "Missed — no response before next scheduled dose"
                            DOSE_OUTCOME_NOT_TAKEN -> "Not taken"
                            DOSE_OUTCOME_SKIPPED -> "Skipped"
                            else -> "Not recorded yet"
                        }
                        Text(
                            outcomeLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            formatPlanDate(row.dateKey, appLanguage) +
                                " • " + row.scheduledTime
                        )
                        if (!row.isScheduledSlot && row.record != null) {
                            Text(
                                "Saved entry outside current schedule",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        row.record?.let { record ->
                            Text(
                                (if (record.outcome == DOSE_OUTCOME_MISSED) "Automatically marked at " else "Recorded at ") +
                                    SimpleDateFormat("d MMM yyyy, HH:mm", locale)
                                        .format(Date(record.recordedAtMillis)),
                                style = MaterialTheme.typography.bodySmall
                            )
                            record.outcomeUpdatedAtMillis?.let { updatedAt ->
                                Text(
                                    "Outcome changed at " +
                                        SimpleDateFormat("d MMM yyyy, HH:mm", locale)
                                            .format(Date(updatedAt)),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryValueItem(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DividerSpacer() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun PlanListControlsCard(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = when (selectedFilter) {
        PLAN_FILTER_CURRENT -> "Current courses"
        PLAN_FILTER_UPCOMING -> "Upcoming courses"
        PLAN_FILTER_COMPLETED -> "Completed courses"
        PLAN_FILTER_ARCHIVED -> "Archived plans"
        else -> "All unarchived plans"
    }
    val filterOptions = listOf(
        PLAN_FILTER_ALL to "All unarchived plans",
        PLAN_FILTER_CURRENT to "Current courses",
        PLAN_FILTER_UPCOMING to "Upcoming courses",
        PLAN_FILTER_COMPLETED to "Completed courses",
        PLAN_FILTER_ARCHIVED to "Archived plans"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    text = "Filter & Search Plans",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Filter Selector Button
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
                            text = selectedLabel,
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
                    filterOptions.forEach { (filter, label) ->
                        DropdownMenuItem(
                            text = { Text(label, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onSelectFilter(filter)
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search by plan name or strength...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
private fun MedicationPlanManagementCard(
    plan: MedicationPlanEntity,
    doseRecords: List<DemoDoseRecord>,
    onOpenStgPage: (Int) -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onOpenCourseHistory: () -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val todayKey = todayDateKey()
    val courseStart = plan.effectiveStartDateKey()
    val courseEnd = plan.courseEndDateKey()
    val duration = plan.courseDurationDays?.takeIf { it > 0 }
    val activitySummary = remember(plan, doseRecords, todayKey) {
        buildCourseActivitySummary(plan, doseRecords, todayKey)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("💊", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Column {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (plan.strength.isNotBlank()) {
                            Text(
                                text = plan.strength,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Active Plan",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (plan.diagnosedCondition.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Condition on prescription",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = plan.diagnosedCondition,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (plan.conditionStgPdfPage != null) {
                            TextButton(onClick = { onOpenStgPage(plan.conditionStgPdfPage) }) {
                                Text("Review STG p. ${plan.conditionStgPrintedPage} • PDF p. ${plan.conditionStgPdfPage}")
                            }
                        }
                    }
                }
            }

            DividerSpacer()

            // Details Row (Dosage amount, form, route)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (plan.exampleDoseText.isNotBlank()) {
                    SummaryValueItem(label = "Amount", value = plan.exampleDoseText)
                }
                if (plan.exampleForm.isNotBlank()) {
                    SummaryValueItem(label = "Form", value = plan.exampleForm)
                }
                if (plan.exampleRoute.isNotBlank()) {
                    SummaryValueItem(label = "Route", value = plan.exampleRoute)
                }
            }

            // Scheduled Times Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Scheduled Times",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    plan.sampleTimes().sortedBy { scheduledSecondOfDay(it) ?: Int.MAX_VALUE }.forEach { time ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = time,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Schedule Days
            val selectedDays = plan.scheduledDayCodes()
            val daysDescription = if (selectedDays.size == WEEKDAY_OPTIONS.size) {
                "Every day"
            } else {
                selectedDays.mapNotNull { code ->
                    WEEKDAY_OPTIONS.firstOrNull { it.first == code }?.second
                }.joinToString(" • ")
            }
            Text(
                text = "Scheduled Days: $daysDescription",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            // Course Progress Status
            when {
                todayKey < courseStart -> {
                    Text(
                        text = "Starts on " + formatPlanDate(courseStart, appLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                courseEnd != null && todayKey > courseEnd -> {
                    Text(
                        text = "Course complete • ended " + formatPlanDate(courseEnd, appLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                duration != null -> {
                    val dayNumber = plan.courseDayNumber(todayKey) ?: 1
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Course day $dayNumber of $duration",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ends " + formatPlanDate(courseEnd ?: courseStart, appLanguage),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (dayNumber.toFloat() / duration).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
                else -> {
                    Text(
                        text = "Ongoing plan • started " + formatPlanDate(courseStart, appLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (plan.isArchived) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "Archived",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            DividerSpacer()

            // Buttons Row
            OutlinedButton(
                onClick = onOpenCourseHistory,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text("View course history", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Edit", color = MaterialTheme.colorScheme.onSurface)
                }
                OutlinedButton(
                    onClick = onArchive,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (plan.isArchived) "Restore" else "Archive", color = MaterialTheme.colorScheme.onSurface)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private data class CourseHistoryRow(
    val dateKey: String,
    val scheduledTime: String,
    val record: DemoDoseRecord?,
    val isScheduledSlot: Boolean
)

private fun buildCourseHistoryRows(
    plan: MedicationPlanEntity,
    doseRecords: List<DemoDoseRecord>,
    todayKey: String
): List<CourseHistoryRow> {
    val startKey = plan.effectiveStartDateKey()
    val courseEndKey = plan.courseEndDateKey()
    val latestDateKey = minOf(courseEndKey ?: todayKey, todayKey)
    val savedEntries = doseRecords.filter { record ->
        record.medicationId == plan.id &&
            record.localDateKey >= startKey &&
            (courseEndKey == null || record.localDateKey <= courseEndKey)
    }
    val recordsBySlot = savedEntries.associateBy { it.localDateKey to it.scheduledTime }
    val scheduledSlots = mutableSetOf<Pair<String, String>>()
    val rows = mutableListOf<CourseHistoryRow>()
    val sampleTimes = plan.sampleTimes().distinct().sortedBy { scheduledSecondOfDay(it) ?: Int.MAX_VALUE }

    if (startKey <= latestDateKey && sampleTimes.isNotEmpty()) {
        val day = calendarForPlanDate(startKey)
        while (true) {
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(day.time)
            if (dateKey > latestDateKey) break
            if (plan.isScheduledOn(dateKey)) {
                sampleTimes.forEach { time ->
                    val key = dateKey to time
                    scheduledSlots += key
                    rows += CourseHistoryRow(
                        dateKey = dateKey,
                        scheduledTime = time,
                        record = recordsBySlot[key],
                        isScheduledSlot = true
                    )
                }
            }
            day.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    savedEntries.filter { (it.localDateKey to it.scheduledTime) !in scheduledSlots }
        .forEach { record ->
            rows += CourseHistoryRow(
                dateKey = record.localDateKey,
                scheduledTime = record.scheduledTime,
                record = record,
                isScheduledSlot = false
            )
        }

    return rows.sortedWith(
        compareByDescending<CourseHistoryRow> { it.dateKey }
            .thenBy { it.scheduledTime }
    )
}

private data class CourseActivitySummary(
    val planned: Int,
    val taken: Int,
    val missed: Int,
    val notTaken: Int,
    val skipped: Int
) {
    val recorded: Int get() = taken + missed + notTaken + skipped
    val noEntry: Int get() = (planned - recorded).coerceAtLeast(0)
}

private fun buildCourseActivitySummary(
    plan: MedicationPlanEntity,
    doseRecords: List<DemoDoseRecord>,
    todayKey: String
): CourseActivitySummary? {
    val startKey = plan.effectiveStartDateKey()
    if (startKey > todayKey) return null
    val endKey = minOf(plan.courseEndDateKey() ?: todayKey, todayKey)
    if (endKey < startKey) return null

    val times = plan.sampleTimes().toSet()
    if (times.isEmpty()) return null

    val day = calendarForPlanDate(startKey)
    var plannedSlots = 0
    while (true) {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(day.time)
        if (dateKey > endKey) break
        if (plan.isScheduledOn(dateKey)) plannedSlots += times.size
        day.add(Calendar.DAY_OF_YEAR, 1)
    }

    val savedEntries = doseRecords.filter { record ->
        record.medicationId == plan.id &&
            record.localDateKey >= startKey &&
            record.localDateKey <= endKey &&
            record.scheduledTime in times &&
            plan.isOnCourse(record.localDateKey) &&
            plan.isScheduledOn(record.localDateKey)
    }
    return CourseActivitySummary(
        planned = plannedSlots,
        taken = savedEntries.count { it.outcome == DOSE_OUTCOME_TAKEN },
        missed = savedEntries.count { it.outcome == DOSE_OUTCOME_MISSED },
        notTaken = savedEntries.count { it.outcome == DOSE_OUTCOME_NOT_TAKEN },
        skipped = savedEntries.count { it.outcome == DOSE_OUTCOME_SKIPPED }
    )
}

private fun calendarForPlanDate(dateKey: String): Calendar {
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
    }.getOrNull() ?: Date()
    return Calendar.getInstance().apply { time = date }
}

private fun formatPlanDate(dateKey: String, language: AppLanguage): String {
    val date = calendarForPlanDate(dateKey).time
    val locale = if (language == AppLanguage.SWAHILI) Locale.forLanguageTag("sw") else Locale.getDefault()
    return SimpleDateFormat("d MMM yyyy", locale).format(date)
}

@Composable
private fun MedicationPlanNotice() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Text(
            text = "CLINICAL MEDICATION MANAGEMENT — Record adherence to monitor patient treatment courses and schedules.",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun MedicineFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    leadingIconText: String? = null,
    leadingIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium) },
            placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon = if (leadingIconText != null || leadingIconVector != null) {
                {
                    if (leadingIconText != null) {
                        Text(leadingIconText, style = MaterialTheme.typography.titleMedium)
                    } else if (leadingIconVector != null) {
                        Icon(
                            imageVector = leadingIconVector,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            trailingIcon = trailingIcon,
            modifier = modifier.bringFocusedInputIntoView(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
        supportingText?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun MedicineHeroIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 135.dp, height = 115.dp),
        contentAlignment = Alignment.Center
    ) {
        val primaryContainer = MaterialTheme.colorScheme.primaryContainer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = primaryContainer,
                radius = size.minDimension / 2.0f,
                center = Offset(size.width * 0.55f, size.height * 0.52f)
            )
            drawCircle(
                color = primaryContainer.copy(alpha = 0.5f),
                radius = size.minDimension * 0.35f,
                center = Offset(size.width * 0.8f, size.height * 0.3f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 1.dp,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = "Take care every day ♡",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 14.dp, bottomEnd = 14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(width = 44.dp, height = 54.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(width = 38.dp, height = 44.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StayOnTrackBanner(
    onDismiss: () -> Unit
) {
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
                    Text("💡", style = MaterialTheme.typography.titleMedium)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Stay on track",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "A well-managed medication plan helps you stay healthier and achieve better results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MedicationPlanManagerScreenPreview() {
    MedicationPlanManagerScreen(
        contentPadding = PaddingValues(0.dp),
        plans = emptyList(),
        doseRecords = emptyList(),
        onSave = {},
        onArchive = { _, _ -> },
        onDelete = {}
    )
}
