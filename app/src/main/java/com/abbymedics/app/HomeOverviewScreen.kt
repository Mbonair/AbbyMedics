package com.abbymedics.app

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DOSE_OUTCOME_MISSED
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.HealthTip
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.HealthTipsRepository
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.scheduledDayCodes
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.courseDayNumber
import com.abbymedics.app.data.effectiveStartDateKey
import com.abbymedics.app.data.isScheduledOn
import com.abbymedics.app.data.dateKeyFromMillis
import com.abbymedics.app.data.todayDateKey
import kotlinx.coroutines.delay

@Composable
internal fun HomeOverviewScreen(
    contentPadding: PaddingValues,
    medicationPlans: List<MedicationPlanEntity>,
    todayDoseRecords: List<DemoDoseRecord>,
    allDoseRecords: List<DemoDoseRecord>,
    onRecordDemoDose: (MedicationPlanEntity, String, String) -> Unit,
    onScheduleDemoSnooze: (MedicationPlanEntity, String, Long) -> Boolean,
    onUndoDemoDose: (DemoDoseRecord) -> Unit,
    onOpenMedicines: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val todayKey = todayDateKey()
    val currentMinute by produceState(initialValue = currentMinuteOfDay()) {
        while (true) {
            delay(60_000L)
            value = currentMinuteOfDay()
        }
    }
    val homePlans = medicationPlans.filter { !it.isArchived }
    val currentCoursePlans = homePlans.filter { it.isOnCourse(todayKey) }
    val todayScheduledPlans = currentCoursePlans.filter { it.isScheduledOn(todayKey) }
    val activePlanIds = todayScheduledPlans.map { it.id }.toSet()
    val activePlanSchedule = todayScheduledPlans.associate { it.id to it.sampleTimes().toSet() }
    val recordedForActivePlans = todayDoseRecords.filter { record ->
        record.medicationId in activePlanIds &&
            record.scheduledTime in activePlanSchedule[record.medicationId].orEmpty()
    }
    val totalSlots = todayScheduledPlans.sumOf { it.sampleTimes().size }
    val takenCount = recordedForActivePlans.count { it.outcome == DOSE_OUTCOME_TAKEN }
    val missedCount = recordedForActivePlans.count { it.outcome == DOSE_OUTCOME_MISSED }
    val notTakenCount = recordedForActivePlans.count { it.outcome == DOSE_OUTCOME_NOT_TAKEN }
    val skippedCount = recordedForActivePlans.count { it.outcome == DOSE_OUTCOME_SKIPPED }
    val nextSevenDays = buildNextSevenDaySchedule(
        medicationPlans,
        todayDoseRecords,
        appLanguage
    )
    val todayTip = HealthTipsRepository.getTodayTip(todayKey)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomeGreetingHero(
            appLanguage = appLanguage
        )
        currentCoursePlans.forEach { plan ->
            val startDate = plan.effectiveStartDateKey()
            val courseEnd = plan.courseEndDateKey()
            val isCurrentCourse = plan.isOnCourse(todayKey)
            val isScheduledToday = isCurrentCourse && plan.isScheduledOn(todayKey)
            val currentCourseDay = if (isCurrentCourse) plan.courseDayNumber(todayKey) else null
            val courseDuration = plan.courseDurationDays?.takeIf { it > 0 }
            val statusLabel = when {
                todayKey < startDate -> "UPCOMING PLAN"
                !isCurrentCourse -> "COMPLETED PLAN"
                isScheduledToday -> "TODAY'S PLAN"
                else -> "CURRENT PLAN"
            }
            val statusMessage = when {
                todayKey < startDate ->
                    "Starts on " + formatHomePlanDate(startDate, appLanguage)
                !isCurrentCourse -> "This course period has ended."
                !isScheduledToday -> "No slots are scheduled for this plan today."
                else -> ""
            }
            val completedDemoEntryCount = courseEnd
                ?.takeIf { todayKey > it }
                ?.let { endDate ->
                    allDoseRecords.count { record ->
                        record.medicationId == plan.id &&
                            record.localDateKey >= startDate &&
                            record.localDateKey <= endDate
                    }
                }
            val futureSampleSlotCount = remainingFutureSampleSlots(
                plan = plan,
                todayKey = todayKey,
                currentMinute = currentMinute,
                savedSlots = allDoseRecords
                    .asSequence()
                    .filter { it.medicationId == plan.id }
                    .map { it.localDateKey to it.scheduledTime }
                    .toSet()
            )
            key(plan.id) {
                ActiveMedicationCard(
                    medication = plan,
                    todayDoseRecords = todayDoseRecords,
                    isScheduledToday = isScheduledToday,
                    statusLabel = statusLabel,
                    statusMessage = statusMessage,
                    completedDemoEntryCount = completedDemoEntryCount,
                    courseDayNumber = currentCourseDay,
                    courseDurationDays = courseDuration,
                    futureSampleSlotCount = futureSampleSlotCount,
                    onRecordDemoDose = onRecordDemoDose,
                    onScheduleDemoSnooze = onScheduleDemoSnooze,
                    onUndoDemoDose = onUndoDemoDose,
                    onOpenMedicines = onOpenMedicines,
                    onOpenHistory = onOpenHistory
                )
            }
        }
        if (currentCoursePlans.isEmpty()) {
            NoActivePlansCard(onOpenMedicines = onOpenMedicines)
        } else {
            if (todayScheduledPlans.isNotEmpty()) {
                TodayProgressCard(
                    takenCount = takenCount,
                    missedCount = missedCount,
                    notTakenCount = notTakenCount,
                    skippedCount = skippedCount,
                    totalCount = totalSlots
                )
            }
        }

        QuickTipCard(tip = todayTip)
        HomeShortcutRow(
            onOpenMedicines = onOpenMedicines,
            onOpenHistory = onOpenHistory
        )

        if (medicationPlans.any { !it.isArchived }) {
            UpcomingWeekScheduleCard(days = nextSevenDays, currentMinute = currentMinute)
        }

        Spacer(modifier = Modifier.height(4.dp))
        AdMobBanner()
    }
}

@Composable
private fun HomeGreetingHero(
    appLanguage: AppLanguage
) {
    val colors = MaterialTheme.colorScheme
    val isChristmas = remember { isChristmasSeason() }
    val now = Calendar.getInstance()
    val greeting = when (now.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning!"
        in 12..16 -> "Good afternoon!"
        else -> "Good evening!"
    }
    val dateLocale = if (appLanguage == AppLanguage.SWAHILI) Locale.forLanguageTag("sw") else Locale.getDefault()
    val date = SimpleDateFormat("EEE, d MMM", dateLocale).format(Date())

    val cardBorder = if (isChristmas) {
        BorderStroke(1.5.dp, Color(0xFFD32F2F).copy(alpha = 0.45f))
    } else {
        BorderStroke(1.dp, colors.outlineVariant)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        border = cardBorder,
        tonalElevation = 1.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isChristmas) {
                SnowflakesBackground(
                    modifier = Modifier.matchParentSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.22f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isChristmas) "$greeting 🎄" else greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isChristmas && appLanguage == AppLanguage.SWAHILI)
                            "Heri ya Krismasi! Endelea kufuata ratiba yako ya dawa leo."
                        else if (isChristmas)
                            "Merry Christmas! Stay on track with your medications today."
                        else
                            "Stay on track with your medications today.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = date,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSecondaryContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isChristmas) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFFD32F2F).copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🎅 Christmas",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC62828),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier.weight(0.78f).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .background(
                                if (isChristmas) Color(0xFFE8F5E9) else colors.primaryContainer.copy(alpha = 0.42f),
                                CircleShape
                            )
                    )
                    AppPngAsset(
                        fileName = "doctor_harmonized.png",
                        contentDescription = "Illustration of a doctor",
                        modifier = Modifier.fillMaxSize().padding(start = 2.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun HomeReminderDialog(
    plans: List<MedicationPlanEntity>,
    todayDoseRecords: List<DemoDoseRecord>,
    todayKey: String,
    onDismiss: () -> Unit
) {
    val rows = plans
        .filter { !it.isArchived && it.isOnCourse(todayKey) && it.isScheduledOn(todayKey) }
        .flatMap { plan ->
            plan.sampleTimes().map { time ->
                val record = todayDoseRecords.firstOrNull {
                    it.medicationId == plan.id && it.scheduledTime == time
                }
                Triple(plan.name, time, record?.outcome)
            }
        }
        .sortedBy { it.second }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Today's reminders") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Scheduled times from your medication plans. Android delivery depends on your notification settings.")
                if (rows.isEmpty()) {
                    Text("No medication times are scheduled today.")
                } else {
                    rows.forEach { (name, time, outcome) ->
                        val state = when (outcome) {
                            DOSE_OUTCOME_TAKEN -> "Recorded as taken"
                            DOSE_OUTCOME_MISSED -> "Missed — no response before the next scheduled dose"
                            DOSE_OUTCOME_NOT_TAKEN -> "Recorded as not taken"
                            DOSE_OUTCOME_SKIPPED -> "Recorded as skipped"
                            else -> "No dose entry yet"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("$time  •  $name", fontWeight = FontWeight.SemiBold)
                            Text(state, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
internal fun AppPngAsset(
    fileName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(fileName) {
        runCatching {
            context.assets.open("images/$fileName").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        val fallback = when (fileName) {
            "logo.png" -> "♥"
            "doctor.png", "doctor_harmonized.png" -> "🩺"
            else -> "💊"
        }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(fallback, fontSize = 42.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun QuickTipCard(tip: HealthTip) {
    val (isSharingTip, shareHealthTip) = rememberHealthTipShareAction()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("💡", style = MaterialTheme.typography.titleMedium)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tip.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Source: ${tip.sourceName} · Reviewed: ${tip.reviewedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                IconButton(
                    onClick = { shareHealthTip(tip) },
                    enabled = !isSharingTip
                ) {
                    if (isSharingTip) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share today's health tip",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeShortcutRow(
    onOpenMedicines: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        HomeShortcut("My Medicines", "💊", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, onOpenMedicines, Modifier.weight(1f))
        HomeShortcut("Dose History", "📅", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, onOpenHistory, Modifier.weight(1f))
        HomeShortcut("Adherence & Progress", "📊", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, onOpenHistory, Modifier.weight(1f))
        HomeShortcut("Medication Plans", "📋", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, onOpenMedicines, Modifier.weight(1f))
    }
}

@Composable
private fun HomeShortcut(title: String, emoji: String, backgroundColor: Color, textColor: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(96.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = textColor,
                maxLines = 2,
                lineHeight = 12.sp
            )
        }
    }
}


private fun formatHomePlanDate(dateKey: String, language: AppLanguage): String {
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
    }.getOrNull() ?: return dateKey
    val locale = if (language == AppLanguage.SWAHILI) {
        Locale.forLanguageTag("sw")
    } else {
        Locale.getDefault()
    }
    return SimpleDateFormat("d MMM yyyy", locale).format(date)
}

private fun remainingFutureSampleSlots(
    plan: MedicationPlanEntity,
    todayKey: String,
    currentMinute: Int,
    savedSlots: Set<Pair<String, String>>
): Int? {
    val endDateKey = plan.courseEndDateKey() ?: return null
    if (todayKey > endDateKey) return null

    val firstDateKey = maxOf(todayKey, plan.effectiveStartDateKey())
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    val firstDate = runCatching { formatter.parse(firstDateKey) }.getOrNull() ?: return null
    val endDate = runCatching { formatter.parse(endDateKey) }.getOrNull() ?: return null
    val dayCount = (endDate.time - firstDate.time) / (24L * 60L * 60L * 1000L) + 1L
    if (dayCount <= 0L) return 0

    val scheduledDays = plan.scheduledDayCodes().toSet()
    var scheduledDayCount = (dayCount / 7L) * scheduledDays.size
    val firstCalendarDay = Calendar.getInstance(
        java.util.TimeZone.getTimeZone("UTC"),
        Locale.US
    ).apply { time = firstDate }
    repeat((dayCount % 7L).toInt()) {
        val dayCode = when (firstCalendarDay.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THU"
            Calendar.FRIDAY -> "FRI"
            Calendar.SATURDAY -> "SAT"
            Calendar.SUNDAY -> "SUN"
            else -> ""
        }
        if (dayCode in scheduledDays) scheduledDayCount++
        firstCalendarDay.add(Calendar.DAY_OF_YEAR, 1)
    }

    val sampleTimes = plan.sampleTimes().distinct().filter { minuteOfDay(it) != null }
    if (sampleTimes.isEmpty()) return 0
    var remaining = scheduledDayCount * sampleTimes.size

    if (todayKey in firstDateKey..endDateKey && plan.isScheduledOn(todayKey)) {
        val laterTodayCount = sampleTimes.count { scheduledTime ->
            minuteOfDay(scheduledTime)?.let { it > currentMinute } == true
        }
        remaining -= sampleTimes.size - laterTodayCount
    }

    val sampleTimeSet = sampleTimes.toSet()
    val alreadyRecordedFutureSlots = savedSlots.count { (dateKey, scheduledTime) ->
        dateKey in firstDateKey..endDateKey &&
            scheduledTime in sampleTimeSet &&
            plan.isScheduledOn(dateKey) &&
            (dateKey > todayKey ||
                (dateKey == todayKey &&
                    minuteOfDay(scheduledTime)?.let { it > currentMinute } == true))
    }
    remaining -= alreadyRecordedFutureSlots
    return remaining.coerceAtLeast(0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}

private data class NextSampleSlot(
    val planName: String,
    val scheduledTime: String,
    val minuteOfDay: Int
)

private data class ScheduledDayPreview(
    val label: String,
    val isToday: Boolean,
    val slots: List<ScheduledSlotPreview>
)

private data class ScheduledSlotPreview(
    val planName: String,
    val scheduledTime: String,
    val recordedOutcome: String?
)

private fun buildNextSevenDaySchedule(
    medicationPlans: List<MedicationPlanEntity>,
    todayDoseRecords: List<DemoDoseRecord>,
    language: AppLanguage
): List<ScheduledDayPreview> {
    val locale = if (language == AppLanguage.SWAHILI) Locale.forLanguageTag("sw") else Locale.getDefault()
    val dayLabelFormat = SimpleDateFormat("EEE, d MMM", locale)
    return (0..6).map { dayOffset ->
        val dayCalendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val dateKey = dateKeyFromMillis(dayCalendar.timeInMillis)
        val plansForDay = medicationPlans.filter { plan ->
            !plan.isArchived && plan.isOnCourse(dateKey) && plan.isScheduledOn(dateKey)
        }
        val slots = plansForDay.flatMap { plan ->
            plan.sampleTimes().map { scheduledTime ->
                val record = if (dayOffset == 0) {
                    todayDoseRecords.firstOrNull {
                        it.medicationId == plan.id && it.scheduledTime == scheduledTime
                    }
                } else {
                    null
                }
                ScheduledSlotPreview(plan.name, scheduledTime, record?.outcome)
            }
        }.sortedBy { minuteOfDay(it.scheduledTime) ?: Int.MAX_VALUE }
        val dayLabel = dayLabelFormat.format(dayCalendar.time)
        ScheduledDayPreview(
            label = if (dayOffset == 0) localizedText(language, "Today · $dayLabel") else dayLabel,
            isToday = dayOffset == 0,
            slots = slots
        )
    }
}

@Composable
private fun UpcomingWeekScheduleCard(days: List<ScheduledDayPreview>, currentMinute: Int) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Next 7 days",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Schedule preview from your active treatment plans.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                Text(if (expanded) "Hide schedule" else "Show full schedule")
            }
            if (expanded) {
                days.forEach { day ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(day.label, style = MaterialTheme.typography.titleMedium)
                        if (day.slots.isEmpty()) {
                            Text("No dose times scheduled", style = MaterialTheme.typography.bodySmall)
                        } else {
                            day.slots.forEach { slot ->
                                Text(
                                    "${slot.scheduledTime} • ${slot.planName}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (day.isToday) {
                                    val outcomeLabel = when (slot.recordedOutcome) {
                                        DOSE_OUTCOME_TAKEN -> "Marked taken"
                                        DOSE_OUTCOME_MISSED -> "Missed — no response before the next scheduled dose"
                                        DOSE_OUTCOME_NOT_TAKEN -> "Marked not taken"
                                        DOSE_OUTCOME_SKIPPED -> "Marked skipped"
                                        else -> if (
                                            minuteOfDay(slot.scheduledTime)?.let { it < currentMinute } == true
                                        ) "Scheduled time passed • no entry yet" else "Not recorded yet"
                                    }
                                    Text(
                                        outcomeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

private fun minuteOfDay(scheduledTime: String): Int? {
    val parts = scheduledTime.split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}

private fun currentMinuteOfDay(): Int {
    val calendar = Calendar.getInstance()
    return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
}

@Composable
private fun NextSampleSlotCard(
    unrecordedSlots: List<NextSampleSlot>,
    currentMinute: Int,
    allSlotsRecorded: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Today's unrecorded dose times",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            val upcomingSlots = unrecordedSlots
                .filter { it.minuteOfDay >= currentMinute }
                .sortedBy { it.minuteOfDay }
            val pastSlots = unrecordedSlots
                .filter { it.minuteOfDay < currentMinute }
                .sortedByDescending { it.minuteOfDay }
            if (upcomingSlots.isNotEmpty()) {
                Text("Next unrecorded dose time", style = MaterialTheme.typography.labelLarge)
                val nextSlot = upcomingSlots.first()
                Text(
                    text = "${nextSlot.scheduledTime} • ${nextSlot.planName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (upcomingSlots.size > 1) {
                    Text("Later today", style = MaterialTheme.typography.labelLarge)
                    upcomingSlots.drop(1).forEach { slot ->
                        Text("${slot.scheduledTime} • ${slot.planName}")
                    }
                }
                if (pastSlots.isNotEmpty()) {
                    Text("Past unrecorded times", style = MaterialTheme.typography.labelLarge)
                    pastSlots.forEach { slot ->
                        Text("${slot.scheduledTime} • ${slot.planName}")
                        Text(
                            "Scheduled time passed • no entry yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (pastSlots.isNotEmpty()) {
                Text(
                    text = "No later dose times remain today. Past unrecorded times are listed below.",
                    style = MaterialTheme.typography.bodyMedium
                )
                pastSlots.forEach { slot ->
                    Text(
                        text = "${slot.scheduledTime} • ${slot.planName}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Scheduled time passed • no entry yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (allSlotsRecorded) {
                Text(
                    text = "Today's scheduled doses all have saved entries.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "No dose times are configured for today's active plans.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
@Composable
private fun TodayProgressCard(
    takenCount: Int,
    missedCount: Int,
    notTakenCount: Int,
    skippedCount: Int,
    totalCount: Int
) {
    val safeTotalCount = totalCount.coerceAtLeast(0)
    val safeTakenCount = takenCount.coerceIn(0, safeTotalCount)
    val safeMissedCount = missedCount.coerceIn(0, safeTotalCount)
    val safeNotTakenCount = notTakenCount.coerceIn(0, safeTotalCount)
    val safeSkippedCount = skippedCount.coerceIn(0, safeTotalCount)
    val progress = if (safeTotalCount == 0) 0f
    else safeTakenCount.toFloat() / safeTotalCount

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Today's treatment progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$safeTakenCount of $safeTotalCount scheduled doses marked taken",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "$safeMissedCount automatically marked missed (no response before next dose)",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "$safeNotTakenCount marked not taken",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "$safeSkippedCount doses marked skipped",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${(safeTotalCount - safeTakenCount - safeMissedCount - safeNotTakenCount - safeSkippedCount).coerceAtLeast(0)} doses not recorded yet",
                style = MaterialTheme.typography.bodyMedium
            )
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Text(
                text = "Summary of recorded medication adherence.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun NoActivePlansCard(onOpenMedicines: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "No active medication plans",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "Add a medication plan in Medicines to keep its schedule and dose records together.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = onOpenMedicines, modifier = Modifier.fillMaxWidth()) {
                Text("Open medicines")
            }
        }
    }
}
