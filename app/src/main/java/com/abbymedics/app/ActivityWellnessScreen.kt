package com.abbymedics.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.abbymedics.app.reminders.MovementBreakScheduler
import com.abbymedics.app.reminders.WaterReminderScheduler
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

internal fun activityDateKey(timeMillis: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMillis))

private enum class ActivityIconKind { BMI, STEPS, WATER, MOVEMENT, EXERCISE }
private data class GoalCelebration(val title: String, val message: String)

@Composable
internal fun ActivityWellnessScreen(
    contentPadding: PaddingValues,
    profile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    val stepSensor = remember {
        (context.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
            .getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val stepPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permissionGranted = it }

    var today by remember { mutableStateOf(activityDateKey()) }
    var weightCheckIns by remember {
        mutableStateOf(ActivityWellnessPreferences.weightCheckIns(context))
    }
    var weightInput by rememberSaveable(profile) {
        mutableStateOf(profile.weightVal.takeIf { it > 0f }?.toString() ?: "")
    }
    var weightMessage by rememberSaveable { mutableStateOf("") }
    var stepCount by remember(today) {
        mutableIntStateOf(ActivityWellnessPreferences.stepsForDate(context, today))
    }
    var stepGoal by remember { mutableIntStateOf(ActivityWellnessPreferences.stepGoal(context)) }
    var stepGoalText by rememberSaveable {
        mutableStateOf(ActivityWellnessPreferences.stepGoal(context).toString())
    }
    var stepGoalMessage by rememberSaveable { mutableStateOf("") }
    var showStepGoalEditor by rememberSaveable { mutableStateOf(false) }

    var waterMl by remember(today) {
        mutableIntStateOf(ActivityWellnessPreferences.waterForDate(context, today))
    }
    var waterGoal by remember { mutableIntStateOf(ActivityWellnessPreferences.waterGoalMl(context)) }
    var waterGoalCelebratedToday by rememberSaveable(today) {
        mutableStateOf(waterGoal > 0 && ActivityWellnessPreferences.waterForDate(context, today) >= waterGoal)
    }
    var waterGoalText by rememberSaveable {
        mutableStateOf(ActivityWellnessPreferences.waterGoalMl(context).takeIf { it > 0 }?.toString() ?: "")
    }
    var waterGoalMessage by rememberSaveable { mutableStateOf("") }
    var showWaterGoalEditor by rememberSaveable { mutableStateOf(false) }
    var waterRemindersEnabled by remember { mutableStateOf(WaterReminderScheduler.isEnabled(context)) }

    var movementBreakEnabled by remember { mutableStateOf(MovementBreakScheduler.isEnabled(context)) }
    var movementInterval by remember { mutableIntStateOf(MovementBreakScheduler.intervalMinutes(context)) }
    var movementBreakCount by remember(today) {
        mutableIntStateOf(ActivityWellnessPreferences.movementBreaksForDate(context, today))
    }
    var movementBreakGoal by remember { mutableIntStateOf(ActivityWellnessPreferences.movementBreakGoal(context)) }
    var movementBreakGoalText by rememberSaveable {
        mutableStateOf(ActivityWellnessPreferences.movementBreakGoal(context).toString())
    }
    var showMovementGoalEditor by rememberSaveable { mutableStateOf(false) }
    var movementGoalMessage by rememberSaveable { mutableStateOf("") }

    var exerciseGoal by remember { mutableIntStateOf(ActivityWellnessPreferences.exerciseGoalMinutes(context)) }
    var exerciseGoalText by rememberSaveable {
        mutableStateOf(ActivityWellnessPreferences.exerciseGoalMinutes(context).toString())
    }
    var showExerciseGoalEditor by rememberSaveable { mutableStateOf(false) }
    var exerciseMinutes by remember(today) {
        mutableIntStateOf(ActivityWellnessPreferences.exerciseMinutesForDate(context, today))
    }
    var activeTimer by remember {
        mutableStateOf(ActivityWellnessPreferences.activeExerciseTimer(context))
    }
    var timerNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var exerciseMessage by rememberSaveable { mutableStateOf("") }
    var goalCelebration by remember { mutableStateOf<GoalCelebration?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            val refreshedDate = activityDateKey()
            if (refreshedDate != today) {
                today = refreshedDate
                stepCount = ActivityWellnessPreferences.stepsForDate(context, refreshedDate)
                waterMl = ActivityWellnessPreferences.waterForDate(context, refreshedDate)
                movementBreakCount = ActivityWellnessPreferences.movementBreaksForDate(context, refreshedDate)
                exerciseMinutes = ActivityWellnessPreferences.exerciseMinutesForDate(context, refreshedDate)
            }
        }
    }

    LaunchedEffect(permissionGranted) {
        if (permissionGranted) ActivityStepSensorMonitor.start(context)
    }

    LaunchedEffect(today, permissionGranted, stepGoal, stepSensor) {
        if (!permissionGranted || stepSensor == null) return@LaunchedEffect
        var previousStepCount = ActivityWellnessPreferences.stepsForDate(context, today)
        while (true) {
            val currentStepCount = ActivityWellnessPreferences.stepsForDate(context, today)
            stepCount = currentStepCount
            if (previousStepCount < stepGoal && currentStepCount >= stepGoal) {
                goalCelebration = GoalCelebration(
                    title = "Step goal reached!",
                    message = "You reached your personal target of ${String.format(Locale.getDefault(), "%,d", stepGoal)} steps today. Well done!"
                )
            }
            previousStepCount = currentStepCount
            delay(2_000)
        }
    }

    LaunchedEffect(activeTimer?.endsAtMillis, today, exerciseGoal) {
        val session = activeTimer ?: return@LaunchedEffect
        while (true) {
            timerNow = System.currentTimeMillis()
            if (timerNow >= session.endsAtMillis) {
                val previousMinutes = ActivityWellnessPreferences.exerciseMinutesForDate(context, session.dateKey)
                ActivityWellnessPreferences.finishExerciseTimer(context, timerNow, forceStop = false)
                val completedMinutes = ActivityWellnessPreferences.exerciseMinutesForDate(context, session.dateKey)
                if (session.dateKey == today) {
                    exerciseMinutes = completedMinutes
                    if (previousMinutes < exerciseGoal && completedMinutes >= exerciseGoal) {
                        goalCelebration = GoalCelebration(
                            title = "Exercise goal reached!",
                            message = "You completed your personal exercise target of $exerciseGoal minutes today. Well done!"
                        )
                    }
                }
                activeTimer = null
                exerciseMessage = "Timer complete. Your session time has been recorded."
                break
            }
            delay(1_000)
        }
    }

    val remainingSteps = (stepGoal - stepCount).coerceAtLeast(0)
    val distanceKm = stepCount * 0.70 / 1_000.0
    val estimatedWalkingMinutes = ceil(stepCount / 100.0).toInt()
    val weightKg = when (profile.weightUnit) {
        "lbs" -> profile.weightVal * 0.453592
        else -> profile.weightVal.toDouble()
    }
    // Approximation based on an assumed 0.70 m stride and published average walking energy cost.
    val estimatedKcal = if (weightKg > 0.0) (weightKg * distanceKm * (1.15 / 1.609)).roundToInt() else null
    val profileWeightKg = when (profile.weightUnit) {
        "lbs" -> profile.weightVal * 0.453592f
        else -> profile.weightVal
    }
    val currentWeightKg = weightCheckIns.lastOrNull()?.weightKg ?: profileWeightKg
    val heightMeters = when (profile.heightUnit) {
        "inch" -> profile.heightVal * 0.0254f
        else -> profile.heightVal / 100f
    }
    val bmiValue = if (heightMeters > 0f && currentWeightKg > 0f) {
        currentWeightKg / (heightMeters * heightMeters)
    } else 0f
    val bmiCategory = when {
        bmiValue <= 0f -> "Add height and weight in your profile to calculate BMI."
        profile.age <= 0 -> "Add your age in Profile; a category is not shown without it."
        profile.age < 20 -> "BMI-for-age interpretation is not calculated here."
        bmiValue < 18.5f -> "Adult reference category: Underweight"
        bmiValue < 25f -> "Adult reference category: Normal weight"
        bmiValue < 30f -> "Adult reference category: Overweight"
        else -> "Adult reference category: Obesity"
    }
    val stepProgress = if (stepSensor == null) 0f
    else (stepCount.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterProgress = if (waterGoal > 0) (waterMl.toFloat() / waterGoal).coerceIn(0f, 1f) else 0f
    val movementBreakProgress = (movementBreakCount.toFloat() / movementBreakGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val exerciseProgress = (exerciseMinutes.toFloat() / exerciseGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedStepProgress by animateFloatAsState(stepProgress, animationSpec = tween(650), label = "stepGoalProgress")
    val animatedWaterProgress by animateFloatAsState(waterProgress, animationSpec = tween(650), label = "waterGoalProgress")
    val animatedMovementProgress by animateFloatAsState(movementBreakProgress, animationSpec = tween(650), label = "movementGoalProgress")
    val animatedExerciseProgress by animateFloatAsState(exerciseProgress, animationSpec = tween(650), label = "exerciseGoalProgress")

    fun updateWaterAmount(amountMl: Int) {
        val previousAmount = waterMl
        val updatedAmount = amountMl.coerceAtLeast(0)
        waterMl = updatedAmount
        ActivityWellnessPreferences.setWaterForDate(context, today, updatedAmount)
        if (waterGoal > 0 && !waterGoalCelebratedToday && previousAmount < waterGoal && updatedAmount >= waterGoal) {
            waterGoalCelebratedToday = true
            goalCelebration = GoalCelebration(
                title = "Water goal reached!",
                message = "You logged your personal target of $waterGoal ml today. Well done!"
            )
        }
    }

    fun saveWeightCheckIn() {
        val enteredWeight = weightInput.toFloatOrNull()
        val maxAllowed = if (profile.weightUnit == "lbs") 1_100f else 500f
        if (enteredWeight == null || !enteredWeight.isFinite() || enteredWeight !in 1f..maxAllowed) {
            weightMessage = "Enter a valid weight between 1 and ${maxAllowed.toInt()} ${profile.weightUnit}."
            return
        }
        val enteredKg = if (profile.weightUnit == "lbs") enteredWeight * 0.453592f else enteredWeight
        ActivityWellnessPreferences.saveWeightCheckIn(context, today, enteredKg)
        weightCheckIns = ActivityWellnessPreferences.weightCheckIns(context)
        onUpdateProfile(profile.copy(weightVal = enteredWeight))
        weightMessage = "Today's weight was saved. Your BMI estimate and trend are updated."
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Activity & Wellness",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Set personal goals and track movement, water, and exercise for today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            ActivityBmiWeightCard(
                bmiValue = bmiValue,
                bmiCategory = bmiCategory,
                currentWeightKg = currentWeightKg,
                profileWeightUnit = profile.weightUnit,
                hasWeightCheckIns = weightCheckIns.isNotEmpty(),
                entries = weightCheckIns.takeLast(6),
                weightInput = weightInput,
                weightMessage = weightMessage,
                onWeightInputChange = { weightInput = it.filter { character -> character.isDigit() || character == '.' }.take(7) },
                onSaveWeight = ::saveWeightCheckIn
            )
        }

        item {
            ActivityCard(title = "Daily steps", icon = ActivityIconKind.STEPS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = if (stepSensor == null) "—" else String.format(Locale.getDefault(), "%,d", stepCount),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("steps today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = when {
                            stepSensor == null -> "Sensor unavailable"
                            !permissionGranted -> "Permission needed"
                            remainingSteps > 0 -> "${String.format(Locale.getDefault(), "%,d", remainingSteps)} to goal"
                            else -> "Daily goal reached"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LinearProgressIndicator(progress = { animatedStepProgress }, modifier = Modifier.fillMaxWidth())
                Text(
                    text = "Personal target: ${String.format(Locale.getDefault(), "%,d", stepGoal)} steps (default is adjustable; not a medical target)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = { showStepGoalEditor = !showStepGoalEditor },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showStepGoalEditor) "Hide target settings" else "Adjust personal step target")
                }
                if (showStepGoalEditor) {
                    OutlinedTextField(
                        value = stepGoalText,
                        onValueChange = { stepGoalText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Daily step target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val goal = stepGoalText.toIntOrNull()
                            if (goal == null || goal !in 1..100_000) {
                                stepGoalMessage = "Choose a target from 1 to 100,000 steps."
                            } else {
                                ActivityWellnessPreferences.setStepGoal(context, goal)
                                stepGoal = goal
                                stepGoalMessage = "Step target saved. This is a personal goal, not a medical target."
                                showStepGoalEditor = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save target") }
                }
                if (stepGoalMessage.isNotBlank()) {
                    Text(stepGoalMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                when {
                    stepSensor == null -> Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            "This phone does not report a step-counter sensor, so step totals cannot be measured here.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    !permissionGranted -> Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                stepPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            } else permissionGranted = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Allow step counting") }
                    else -> Text(
                        "Steps come from this phone's motion sensor while Abby Medics is open. Background counts and step notifications may be delayed; totals can also be incomplete if tracking was not opened near the start of the day or the sensor resets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ActivityMetric("Distance", if (stepSensor == null) "—" else String.format(Locale.getDefault(), "%.2f km", distanceKm), Modifier.weight(1f))
                    ActivityMetric("Walking time", if (stepSensor == null) "—" else "~$estimatedWalkingMinutes min", Modifier.weight(1f))
                    ActivityMetric("Energy est.", if (stepSensor == null) "—" else estimatedKcal?.let { "~$it kcal" } ?: "Set weight", Modifier.weight(1f))
                }
                Text(
                    text = "Distance assumes 0.70 m per step; walking time assumes 100 steps/min; energy is a rough estimate using your saved weight. These are not measurements.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            ActivityCard(title = "Water tracker", icon = ActivityIconKind.WATER) {
                Text(
                    text = "$waterMl ml logged today" + if (waterGoal > 0) " / $waterGoal ml" else "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (waterGoal > 0) LinearProgressIndicator(progress = { animatedWaterProgress }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { showWaterGoalEditor = !showWaterGoalEditor },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showWaterGoalEditor) "Hide water target settings" else "Set or change optional target")
                }
                if (showWaterGoalEditor) {
                    OutlinedTextField(
                        value = waterGoalText,
                        onValueChange = { waterGoalText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Optional water target (ml)") },
                        placeholder = { Text("Leave blank for no target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val goal = if (waterGoalText.isBlank()) 0 else waterGoalText.toIntOrNull()
                            if (goal == null || goal !in 0..10_000) {
                                waterGoalMessage = "Enter a target from 1 to 10,000 ml, or leave it blank."
                            } else {
                                ActivityWellnessPreferences.setWaterGoalMl(context, goal)
                                waterGoal = goal
                                waterGoalMessage = "Water target saved. Follow any fluid limit given by your care team."
                                showWaterGoalEditor = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save water target") }
                }
                if (waterGoalMessage.isNotBlank()) Text(waterGoalMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "Log what you drink. Fluid needs differ, and some people have a prescribed fluid limit; follow your care team's instructions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            updateWaterAmount(waterMl + 250)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+250 ml") }
                    OutlinedButton(
                        onClick = {
                            updateWaterAmount(waterMl + 500)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+500 ml") }
                    OutlinedButton(
                        onClick = {
                            updateWaterAmount(waterMl - 250)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("−250 ml") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Water reminders", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("A gentle reminder every 2 hours during the day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = waterRemindersEnabled,
                        onCheckedChange = {
                            waterRemindersEnabled = it
                            WaterReminderScheduler.setEnabled(context, it)
                        }
                    )
                }
            }
        }

        item {
            ActivityCard(title = "Movement breaks", icon = ActivityIconKind.MOVEMENT) {
                Text(
                    text = "$movementBreakCount breaks logged today / $movementBreakGoal personal goal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LinearProgressIndicator(progress = { animatedMovementProgress }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { showMovementGoalEditor = !showMovementGoalEditor },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showMovementGoalEditor) "Hide movement goal settings" else "Set personal movement goal")
                }
                if (showMovementGoalEditor) {
                    OutlinedTextField(
                        value = movementBreakGoalText,
                        onValueChange = { movementBreakGoalText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Movement breaks per day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val goal = movementBreakGoalText.toIntOrNull()
                            if (goal == null || goal !in 1..20) {
                                movementGoalMessage = "Choose a personal target from 1 to 20 movement breaks."
                            } else {
                                ActivityWellnessPreferences.setMovementBreakGoal(context, goal)
                                movementBreakGoal = goal
                                movementGoalMessage = "Personal movement goal saved."
                                showMovementGoalEditor = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save movement goal") }
                }
                if (movementGoalMessage.isNotBlank()) {
                    Text(movementGoalMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = {
                        val previousBreaks = movementBreakCount
                        val updatedBreaks = ActivityWellnessPreferences.addMovementBreakForDate(context, today)
                        movementBreakCount = updatedBreaks
                        if (previousBreaks < movementBreakGoal && updatedBreaks >= movementBreakGoal) {
                            goalCelebration = GoalCelebration(
                                title = "Movement-break goal reached!",
                                message = "You logged your personal goal of $movementBreakGoal movement breaks today. Well done!"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("I took a movement break") }
                Text(
                    text = "Choose how often to receive a prompt to move or stand if comfortable. Log breaks yourself; the phone cannot detect them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90).forEach { minutes ->
                        FilterChip(
                            selected = movementInterval == minutes,
                            onClick = {
                                movementInterval = minutes
                                if (movementBreakEnabled) MovementBreakScheduler.setEnabled(context, true, minutes)
                                else MovementBreakScheduler.setIntervalMinutes(context, minutes)
                            },
                            label = { Text("$minutes min") }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Movement break reminders", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Scheduled during daytime; the phone cannot detect sitting or posture.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = movementBreakEnabled,
                        onCheckedChange = {
                            movementBreakEnabled = it
                            MovementBreakScheduler.setEnabled(context, it, movementInterval)
                        }
                    )
                }
            }
        }

        item {
            ActivityCard(title = "Exercise timer", icon = ActivityIconKind.EXERCISE) {
                Text(
                    text = "$exerciseMinutes min completed today / $exerciseGoal min personal timer goal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LinearProgressIndicator(progress = { animatedExerciseProgress }, modifier = Modifier.fillMaxWidth())
                if (activeTimer == null) {
                    OutlinedButton(
                        onClick = { showExerciseGoalEditor = !showExerciseGoalEditor },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (showExerciseGoalEditor) "Hide exercise goal settings" else "Change personal exercise goal")
                    }
                    if (showExerciseGoalEditor) {
                        OutlinedTextField(
                            value = exerciseGoalText,
                            onValueChange = { exerciseGoalText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Exercise timer goal (minutes)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val goal = exerciseGoalText.toIntOrNull()
                                if (goal == null || goal !in 1..360) {
                                    exerciseMessage = "Choose a timer goal from 1 to 360 minutes."
                                } else {
                                    ActivityWellnessPreferences.setExerciseGoalMinutes(context, goal)
                                    exerciseGoal = goal
                                    exerciseMessage = "Timer goal saved. Adjust it to suit your needs."
                                    showExerciseGoalEditor = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save exercise goal") }
                    }
                }
                if (activeTimer != null) {
                    val secondsLeft = ((activeTimer!!.endsAtMillis - timerNow).coerceAtLeast(0L) / 1_000L).toInt()
                    Text(
                        text = "%02d:%02d remaining".format(secondsLeft / 60, secondsLeft % 60),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            val session = activeTimer
                            val previousMinutes = session?.let {
                                ActivityWellnessPreferences.exerciseMinutesForDate(context, it.dateKey)
                            } ?: 0
                            val recorded = ActivityWellnessPreferences.finishExerciseTimer(
                                context,
                                System.currentTimeMillis(),
                                forceStop = true
                            )
                            val completedMinutes = session?.let {
                                ActivityWellnessPreferences.exerciseMinutesForDate(context, it.dateKey)
                            } ?: ActivityWellnessPreferences.exerciseMinutesForDate(context, today)
                            if (session?.dateKey == today) {
                                exerciseMinutes = completedMinutes
                                if (recorded > 0 && previousMinutes < exerciseGoal && completedMinutes >= exerciseGoal) {
                                    goalCelebration = GoalCelebration(
                                        title = "Exercise goal reached!",
                                        message = "You completed your personal exercise target of $exerciseGoal minutes today. Well done!"
                                    )
                                }
                            }
                            activeTimer = null
                            exerciseMessage = if (recorded > 0) "$recorded exercise minutes saved." else "Timer stopped; no full minute was recorded."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Stop timer and save time") }
                } else {
                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            ActivityWellnessPreferences.startExerciseTimer(context, today, exerciseGoal, now)
                            activeTimer = ActivityWellnessPreferences.activeExerciseTimer(context)
                            exerciseMessage = "Timer started. Keep Abby Medics open or return later to see the result."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Start exercise timer") }
                }
                if (exerciseMessage.isNotBlank()) Text(exerciseMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "The timer records elapsed time only; it cannot identify the activity or exercise intensity. The default 30 minutes is a personal app setting, not individualized medical advice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text(
                text = "These goals and estimates are for personal tracking. If a clinician has given you activity, hydration, or exercise limits, follow that advice.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    goalCelebration?.let { celebration ->
        AlertDialog(
            onDismissRequest = { goalCelebration = null },
            icon = { GoalCelebrationArtwork() },
            title = {
                Text(
                    text = celebration.title,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = celebration.message,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { goalCelebration = null }) { Text("Continue") }
            }
        )
    }
}

@Composable
private fun ActivityCard(
    title: String,
    icon: ActivityIconKind,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ActivitySectionIcon(icon)
                    }
                }
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}

@Composable
private fun ActivitySectionIcon(kind: ActivityIconKind) {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(22.dp)) {
        val unit = size.minDimension / 24f
        val stroke = 1.9f * unit
        fun point(x: Float, y: Float) = Offset(x * unit, y * unit)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, point(x1, y1), point(x2, y2), stroke, cap = StrokeCap.Round)

        when (kind) {
            ActivityIconKind.BMI -> {
                line(7f, 3f, 7f, 21f)
                line(17f, 3f, 17f, 21f)
                line(7f, 3f, 17f, 3f)
                line(7f, 21f, 17f, 21f)
                line(10f, 7f, 14f, 7f)
                line(10f, 11f, 14f, 11f)
                line(10f, 15f, 14f, 15f)
            }
            ActivityIconKind.STEPS -> {
                drawCircle(color, radius = 2.2f * unit, center = point(14f, 4.5f))
                line(13.5f, 7f, 11.5f, 13f)
                line(12.8f, 8.7f, 8f, 7.2f)
                line(12.8f, 8.7f, 17f, 11f)
                line(11.5f, 13f, 7f, 18.5f)
                line(11.5f, 13f, 17.5f, 17.5f)
            }
            ActivityIconKind.WATER -> {
                val drop = Path().apply {
                    moveTo(12f * unit, 2f * unit)
                    cubicTo(10f * unit, 6f * unit, 5f * unit, 11f * unit, 5f * unit, 15f * unit)
                    cubicTo(5f * unit, 19.2f * unit, 8.1f * unit, 22f * unit, 12f * unit, 22f * unit)
                    cubicTo(15.9f * unit, 22f * unit, 19f * unit, 19.2f * unit, 19f * unit, 15f * unit)
                    cubicTo(19f * unit, 11f * unit, 14f * unit, 6f * unit, 12f * unit, 2f * unit)
                    close()
                }
                drawPath(drop, color)
            }
            ActivityIconKind.MOVEMENT -> {
                drawCircle(color, radius = 2.1f * unit, center = point(12f, 4.5f))
                line(12f, 7f, 12f, 14f)
                line(12f, 8.4f, 6f, 5.8f)
                line(12f, 8.4f, 18f, 5.8f)
                line(12f, 14f, 7.5f, 21f)
                line(12f, 14f, 16.5f, 21f)
            }
            ActivityIconKind.EXERCISE -> {
                line(7f, 12f, 17f, 12f)
                line(6f, 8f, 6f, 16f)
                line(3.5f, 9.5f, 3.5f, 14.5f)
                line(18f, 8f, 18f, 16f)
                line(20.5f, 9.5f, 20.5f, 14.5f)
            }
        }
    }
}

@Composable
private fun ActivityBmiWeightCard(
    bmiValue: Float,
    bmiCategory: String,
    currentWeightKg: Float,
    profileWeightUnit: String,
    hasWeightCheckIns: Boolean,
    entries: List<WeightCheckIn>,
    weightInput: String,
    weightMessage: String,
    onWeightInputChange: (String) -> Unit,
    onSaveWeight: () -> Unit
) {
    val currentWeightValue = if (profileWeightUnit == "lbs") currentWeightKg / 0.453592f else currentWeightKg
    val unit = profileWeightUnit
    val recentEntries = entries.takeLast(6)
    val previousWeightKg = if (recentEntries.size >= 2) recentEntries[recentEntries.lastIndex - 1].weightKg else null
    val latestLoggedWeightKg = recentEntries.lastOrNull()?.weightKg
    val weightChange = if (latestLoggedWeightKg != null && previousWeightKg != null) {
        latestLoggedWeightKg - previousWeightKg
    } else null

    ActivityCard(title = "BMI & weight progress", icon = ActivityIconKind.BMI) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ActivityMetric("BMI estimate", if (bmiValue > 0f) String.format(Locale.getDefault(), "%.1f", bmiValue) else "—", Modifier.weight(1f))
            ActivityMetric(
                if (hasWeightCheckIns) "Latest weight" else "Profile weight",
                if (currentWeightValue > 0f) String.format(Locale.getDefault(), "%.1f %s", currentWeightValue, unit) else "Add weight",
                Modifier.weight(1f)
            )
        }
        Text(
            text = bmiCategory,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        if (weightChange != null) {
            val unitChange = if (unit == "lbs") weightChange / 0.453592f else weightChange
            Text(
                text = "Change since previous check-in: ${String.format(Locale.getDefault(), "%+.1f %s", unitChange, unit)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (recentEntries.isNotEmpty()) {
            Text("Recent weight check-ins", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            WeightTrendChart(recentEntries, unit)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                recentEntries.forEach { entry ->
                    val displayValue = if (unit == "lbs") entry.weightKg / 0.453592f else entry.weightKg
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(String.format(Locale.getDefault(), "%.1f", displayValue), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(entry.dateKey.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            Text(
                text = "Save a weight check-in to start your private progress trend.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = weightInput,
            onValueChange = onWeightInputChange,
            label = { Text("Today's weight ($unit)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
            singleLine = true
        )
        Button(onClick = onSaveWeight, modifier = Modifier.fillMaxWidth()) { Text("Save today's weight") }
        if (weightMessage.isNotBlank()) {
            Text(weightMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = "BMI is a screening estimate, not a diagnosis. Adult categories are shown only from age 20; children and teens need age-based interpretation.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeightTrendChart(entries: List<WeightCheckIn>, unit: String) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.fillMaxWidth().height(112.dp)) {
        val weights = entries.map { if (unit == "lbs") it.weightKg / 0.453592f else it.weightKg }
        val lowValue = weights.minOrNull() ?: 0f
        val highValue = weights.maxOrNull() ?: 1f
        val spread = (highValue - lowValue).coerceAtLeast(0.8f)
        val plotLow = (lowValue - spread * 0.15f).coerceAtLeast(0f)
        val plotHigh = highValue + spread * 0.15f
        val left = size.width * 0.04f
        val right = size.width * 0.96f
        val top = size.height * 0.12f
        val bottom = size.height * 0.88f
        repeat(3) { index ->
            val y = top + (bottom - top) * index / 2f
            drawLine(colors.outlineVariant.copy(alpha = 0.55f), Offset(left, y), Offset(right, y), strokeWidth = 1f)
        }
        val points = weights.mapIndexed { index, weight ->
            val x = if (weights.size == 1) (left + right) / 2f else left + (right - left) * index / (weights.size - 1)
            val ratio = ((weight - plotLow) / (plotHigh - plotLow)).coerceIn(0f, 1f)
            Offset(x, bottom - (bottom - top) * ratio)
        }
        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, colors.primary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
        points.forEach { point -> drawCircle(colors.primary, radius = 5.dp.toPx(), center = point) }
    }
}

@Composable
private fun GoalCelebrationArtwork() {
    val scale = remember { Animatable(0.72f) }
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.48f, stiffness = 320f))
    }
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(72.dp).scale(scale.value)) {
            val unit = size.minDimension / 72f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(colors.primaryContainer, radius = 27f * unit, center = center)
            drawCircle(colors.primary, radius = 27f * unit, center = center, style = Stroke(width = 1.7f * unit))
            drawLine(
                colors.primary,
                Offset(24f * unit, 36f * unit),
                Offset(32f * unit, 44f * unit),
                strokeWidth = 3f * unit,
                cap = StrokeCap.Round
            )
            drawLine(
                colors.primary,
                Offset(32f * unit, 44f * unit),
                Offset(49f * unit, 27f * unit),
                strokeWidth = 3f * unit,
                cap = StrokeCap.Round
            )
            drawCircle(colors.tertiary, radius = 2.2f * unit, center = Offset(12f * unit, 19f * unit))
            drawCircle(colors.tertiary, radius = 1.8f * unit, center = Offset(58f * unit, 18f * unit))
            drawCircle(colors.secondary, radius = 2.1f * unit, center = Offset(57f * unit, 54f * unit))
            drawCircle(colors.secondary, radius = 1.7f * unit, center = Offset(14f * unit, 55f * unit))
        }
    }
}

@Composable
private fun ActivityMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}
