package com.abbymedics.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbymedics.app.data.ClockTime
import com.abbymedics.app.data.currentClockTime
import com.abbymedics.app.data.formatDoseOrdinal
import com.abbymedics.app.data.suggestNextDoseTime
import com.abbymedics.app.ui.theme.AbbyMedicsTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

private const val WHEEL_REPEAT_MULTIPLIER = 400
private const val VISIBLE_WHEEL_ROWS = 5
private val WHEEL_ITEM_HEIGHT: Dp = 40.dp

@Composable
internal fun WheelClockTimePicker(
    time: ClockTime,
    onTimeChange: (ClockTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val selectedColor = MaterialTheme.colorScheme.primary
    val separatorColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceColor, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hours",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = "Minutes",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = "Seconds",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WHEEL_ITEM_HEIGHT * VISIBLE_WHEEL_ROWS),
            contentAlignment = Alignment.Center
        ) {
            // Subtle center selection highlight band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(WHEEL_ITEM_HEIGHT)
                    .background(
                        color = selectedColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NumberWheelColumn(
                    count = 24,
                    selectedValue = time.hour,
                    onValueChange = { newHour ->
                        if (newHour != time.hour) onTimeChange(time.copy(hour = newHour))
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = selectedColor
                )

                Text(
                    text = ":",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = separatorColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(18.dp)
                )

                NumberWheelColumn(
                    count = 60,
                    selectedValue = time.minute,
                    onValueChange = { newMinute ->
                        if (newMinute != time.minute) onTimeChange(time.copy(minute = newMinute))
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = selectedColor
                )

                Text(
                    text = ":",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = separatorColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(18.dp)
                )

                NumberWheelColumn(
                    count = 60,
                    selectedValue = time.second,
                    onValueChange = { newSecond ->
                        if (newSecond != time.second) onTimeChange(time.copy(second = newSecond))
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = selectedColor
                )
            }

            // Soft top and bottom fade so outer values recede cleanly
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(WHEEL_ITEM_HEIGHT * 1.15f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(surfaceColor, surfaceColor.copy(alpha = 0f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(WHEEL_ITEM_HEIGHT * 1.15f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(surfaceColor.copy(alpha = 0f), surfaceColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun NumberWheelColumn(
    count: Int,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    selectedColor: Color,
    modifier: Modifier = Modifier
) {
    val totalItems = count * WHEEL_REPEAT_MULTIPLIER
    val midCycleBase = (WHEEL_REPEAT_MULTIPLIER / 2) * count
    val safeSelected = ((selectedValue % count) + count) % count
    val initialIndex = midCycleBase + safeSelected

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestSelectedValue by rememberUpdatedState(safeSelected)

    val centerItemIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: listState.firstVisibleItemIndex
        }
    }

    // Keep wheel aligned if the caller updates selectedValue externally
    // (e.g., switching to a different dose slot or tapping "Use phone time").
    LaunchedEffect(safeSelected) {
        val currentMod = ((centerItemIndex % count) + count) % count
        if (currentMod != safeSelected && !listState.isScrollInProgress) {
            listState.scrollToItem(midCycleBase + safeSelected)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            ((centerItemIndex % count) + count) % count
        }
            .drop(1)
            .distinctUntilChanged()
            .collect { value ->
                if (value != latestSelectedValue) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnValueChange(value)
                }
            }
    }

    val halfPadding = WHEEL_ITEM_HEIGHT * ((VISIBLE_WHEEL_ROWS - 1) / 2)

    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        contentPadding = PaddingValues(vertical = halfPadding),
        modifier = modifier.height(WHEEL_ITEM_HEIGHT * VISIBLE_WHEEL_ROWS),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(count = totalItems, key = { it }) { index ->
            val value = index % count
            val distance = abs(index - centerItemIndex)
            val isSelected = distance == 0
            val textColor = when (distance) {
                0 -> selectedColor
                1 -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val textAlpha = when (distance) {
                0 -> 1f
                1 -> 0.58f
                else -> 0.28f
            }
            val fontSize = when (distance) {
                0 -> 26.sp
                1 -> 20.sp
                else -> 16.sp
            }
            val fontWeight = when (distance) {
                0 -> FontWeight.SemiBold
                else -> FontWeight.Normal
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .requiredHeight(WHEEL_ITEM_HEIGHT)
                    .clickable {
                        if (!isSelected) {
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.US, "%02d", value),
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    color = textColor,
                    modifier = Modifier.alpha(textAlpha),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun ScheduledDoseTimesEditor(
    doseTimes: List<ClockTime>,
    selectedDoseIndex: Int,
    leadMinutes: Int,
    onSelectDoseIndex: (Int) -> Unit,
    onUpdateDoseTime: (Int, ClockTime) -> Unit,
    onAddDose: () -> Unit,
    onRemoveDose: (Int) -> Unit,
    onLeadMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var phoneClock by remember { mutableStateOf(currentClockTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            phoneClock = currentClockTime()
            delay(1000.milliseconds)
        }
    }

    val safeIndex = selectedDoseIndex.coerceIn(0, (doseTimes.size - 1).coerceAtLeast(0))
    val activeTime = doseTimes.getOrNull(safeIndex) ?: ClockTime(6, 0, 0)
    val duplicateExists = doseTimes.map { it.toSecondsOfDay() }.toSet().size != doseTimes.size

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live phone clock alignment indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Text(
                            text = "Phone clock: ${phoneClock.formatPadded24h()}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Text(
                    text = "${doseTimes.size} ${if (doseTimes.size == 1) "dose" else "doses"}/day",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Dynamic list of dose slots (editable & variable count)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                doseTimes.forEachIndexed { index, doseTime ->
                    val isSelected = index == safeIndex
                    Surface(
                        onClick = { onSelectDoseIndex(index) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = formatDoseOrdinal(index),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = doseTime.formatPadded24h(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSelected) {
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "Editing",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (doseTimes.size > 1) {
                                    IconButton(
                                        onClick = { onRemoveDose(index) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove ${formatDoseOrdinal(index)}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick add dose + sync active dose to current phone clock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAddDose,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add dose",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                TextButton(
                    onClick = { onUpdateDoseTime(safeIndex, currentClockTime()) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Use phone time",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Wheel clock picker for the currently selected dose
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Set time for ${formatDoseOrdinal(safeIndex)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = activeTime.formatPadded24h(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    WheelClockTimePicker(
                        time = activeTime,
                        onTimeChange = { updated -> onUpdateDoseTime(safeIndex, updated) }
                    )
                }
            }

            if (duplicateExists) {
                Text(
                    text = "Each dose must have a different time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }

            // Pre-dose alarm lead time selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pre-dose alarm countdown",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(15, 30, 45, 60).forEach { minutes ->
                        val selected = leadMinutes == minutes
                        Surface(
                            onClick = { onLeadMinutesChange(minutes) },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$minutes min",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Alarms align with your phone's clock and alert you every 5 minutes starting $leadMinutes min before each dose, plus an exact-time alarm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Wheel Clock Picker")
@Composable
private fun WheelClockTimePickerPreview() {
    AbbyMedicsTheme {
        Surface {
            WheelClockTimePicker(
                time = ClockTime(17, 3, 6),
                onTimeChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "Scheduled Dose Times Editor", showBackground = true, heightDp = 760)
@Composable
private fun ScheduledDoseTimesEditorPreview() {
    AbbyMedicsTheme {
        var doses by remember {
            mutableStateOf(
                listOf(
                    ClockTime(6, 0, 0),
                    ClockTime(14, 0, 0),
                    ClockTime(22, 0, 0)
                )
            )
        }
        var selected by remember { mutableIntStateOf(0) }
        var lead by remember { mutableIntStateOf(15) }

        ScheduledDoseTimesEditor(
            doseTimes = doses,
            selectedDoseIndex = selected,
            leadMinutes = lead,
            onSelectDoseIndex = { selected = it },
            onUpdateDoseTime = { idx, updated ->
                doses = doses.toMutableList().apply { this[idx] = updated }
            },
            onAddDose = {
                val next = suggestNextDoseTime(doses)
                doses = doses + next
                selected = doses.lastIndex
            },
            onRemoveDose = { idx ->
                if (doses.size > 1) {
                    doses = doses.toMutableList().apply { removeAt(idx) }
                    selected = selected.coerceAtMost(doses.lastIndex)
                }
            },
            onLeadMinutesChange = { lead = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}
