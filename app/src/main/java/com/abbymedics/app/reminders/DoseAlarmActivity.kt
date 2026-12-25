package com.abbymedics.app.reminders

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.AppThemeMode
import com.abbymedics.app.AppThemePreferences
import com.abbymedics.app.LocalAppLanguage
import com.abbymedics.app.Text
import com.abbymedics.app.VideoPlayer3DView
import com.abbymedics.app.data.AbbyMedicsDatabase
import com.abbymedics.app.data.DOSE_OUTCOME_NOT_TAKEN
import com.abbymedics.app.data.DOSE_OUTCOME_SKIPPED
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.todayDateKey
import com.abbymedics.app.ui.theme.AbbyMedicsTheme
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

private data class DoseAlarmPayload(
    val medicationId: Long,
    val medicationName: String,
    val strength: String,
    val dosageInstructions: String,
    val scheduledTime: String,
    val route: String,
    val isPreReminder: Boolean,
    val minutesBefore: Int,
    val isTest: Boolean,
    val notificationId: Int
)

class DoseAlarmActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var currentPayload by mutableStateOf<DoseAlarmPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ensure Activity shows full screen above lockscreen and keeps screen awake
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val initialPayload = extractPayload(intent)
        currentPayload = initialPayload
        startAlarmSoundAndVibration(isPreReminder = initialPayload.isPreReminder)

        val appLanguage = AppLanguagePreferences.load(applicationContext)
        val themeMode = AppThemePreferences.load(applicationContext)

        setContent {
            val useDarkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !useDarkTheme
                    isAppearanceLightNavigationBars = !useDarkTheme
                }
            }
            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                AbbyMedicsTheme(darkTheme = useDarkTheme) {
                    val payload = currentPayload ?: initialPayload
                    DoseAlarmContent(
                        payload = payload,
                        isDarkTheme = useDarkTheme,
                        onDismissPreparing = {
                            dismissAlarmAndNotification(payload.notificationId)
                            finish()
                        },
                        onAction = { outcome ->
                            dismissAlarmAndNotification(payload.notificationId)
                            if (!payload.isTest && payload.medicationId > 0L) {
                                recordOutcome(
                                    payload.medicationId,
                                    payload.scheduledTime,
                                    payload.medicationName,
                                    outcome
                                )
                            }
                            finish()
                        },
                        onSnooze = {
                            dismissAlarmAndNotification(payload.notificationId)
                            snooze5Mins(payload)
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val updated = extractPayload(intent)
        currentPayload = updated
        stopAlarm()
        startAlarmSoundAndVibration(isPreReminder = updated.isPreReminder)
    }

    private fun extractPayload(intent: Intent): DoseAlarmPayload = DoseAlarmPayload(
        medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L),
        medicationName = intent.getStringExtra(AlarmReceiver.EXTRA_MEDICATION_NAME) ?: "Medication",
        strength = intent.getStringExtra(AlarmReceiver.EXTRA_STRENGTH) ?: "",
        dosageInstructions = intent.getStringExtra(AlarmReceiver.EXTRA_DOSAGE_INSTRUCTIONS) ?: "",
        scheduledTime = intent.getStringExtra(EXTRA_SCHEDULED_TIME) ?: "06:00",
        route = intent.getStringExtra(AlarmReceiver.EXTRA_ROUTE) ?: "Oral",
        isPreReminder = intent.getBooleanExtra(AlarmReceiver.EXTRA_IS_PRE_REMINDER, false),
        minutesBefore = intent.getIntExtra(AlarmReceiver.EXTRA_MINUTES_BEFORE, 0),
        isTest = intent.getBooleanExtra(AlarmReceiver.EXTRA_IS_TEST, false),
        notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
    )

    private fun startAlarmSoundAndVibration(isPreReminder: Boolean) {
        runCatching {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (alarmUri != null) {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(applicationContext, alarmUri)
                    isLooping = true
                    setVolume(
                        if (isPreReminder) 0.85f else 1.0f,
                        if (isPreReminder) 0.85f else 1.0f
                    )
                    prepare()
                    start()
                }
            }

            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator = vib
            val pattern = if (isPreReminder) {
                longArrayOf(0, 500, 500, 500, 900)
            } else {
                longArrayOf(0, 800, 400, 800)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vib?.vibrate(pattern, 0)
            }
        }
    }

    private fun stopAlarm() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
        runCatching {
            vibrator?.cancel()
            vibrator = null
        }
    }

    private fun dismissAlarmAndNotification(notificationId: Int) {
        stopAlarm()
        if (notificationId != 0) {
            runCatching { NotificationManagerCompat.from(applicationContext).cancel(notificationId) }
        }
    }

    private fun recordOutcome(
        medicationId: Long,
        scheduledTime: String,
        medicationName: String,
        outcome: String
    ) {
        lifecycleScope.launch {
            val dateKey = todayDateKey()
            val db = AbbyMedicsDatabase.getInstance(applicationContext)
            db.doseRecordDao().insert(
                DemoDoseRecord(
                    medicationId = medicationId,
                    localDateKey = dateKey,
                    scheduledTime = scheduledTime,
                    medicationName = medicationName,
                    recordedAtMillis = System.currentTimeMillis(),
                    outcome = outcome
                )
            )
        }
    }

    private fun snooze5Mins(payload: DoseAlarmPayload) {
        AlarmReceiver.scheduleExactAlarm(
            context = applicationContext,
            triggerAtMillis = System.currentTimeMillis() + 5 * 60 * 1000L,
            medicationId = payload.medicationId,
            medicationName = payload.medicationName,
            strength = payload.strength,
            dosageInstructions = payload.dosageInstructions,
            scheduledTime = payload.scheduledTime,
            route = payload.route,
            isPreReminder = payload.isPreReminder,
            minutesBefore = payload.minutesBefore,
            isSnooze = true,
            isTest = payload.isTest
        )
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DoseAlarmContent(
    payload: DoseAlarmPayload,
    isDarkTheme: Boolean,
    onDismissPreparing: () -> Unit,
    onAction: (String) -> Unit,
    onSnooze: () -> Unit
) {
    val isPre = payload.isPreReminder && payload.minutesBefore > 0
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val backgroundBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = if (isPre) {
                listOf(Color(0xFF0A1D24), Color(0xFF10242C), Color(0xFF0E1B1F))
            } else {
                listOf(Color(0xFF08212B), Color(0xFF0E2A33), Color(0xFF152420))
            }
        )
    } else {
        Brush.verticalGradient(
            colors = if (isPre) {
                listOf(Color(0xFFE5F6F9), Color(0xFFF3FAF8), Color(0xFFE7F3EE))
            } else {
                listOf(Color(0xFFD9F1FA), Color(0xFFF2FAFD), Color(0xFFE6F4EF))
            }
        )
    }

    val accentColor = if (isPre) {
        if (isDarkTheme) Color(0xFF7FD9B8) else Color(0xFF0E7C6B)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val secondaryAccent = if (isDarkTheme) Color(0xFF5DD5FC) else Color(0xFF007EA7)
    val warmAccent = if (isDarkTheme) Color(0xFFEBB2C3) else Color(0xFFB35C74)

    val badgeText = if (isPre) {
        "${payload.minutesBefore} min reminder"
    } else {
        "Dose due now"
    }
    val headlineText = if (isPre) {
        "${payload.minutesBefore} minutes to go"
    } else {
        when {
            hour in 5..11 -> "Good morning, warrior!"
            hour in 12..16 -> "Good afternoon, champion!"
            else -> "Good evening, warrior!"
        }
    }
    val encouragingSubtitle = if (isPre) {
        "Get a glass of water ready — taking your medicine on time keeps your healing steady."
    } else {
        "You've got this. Take a calm breath, drink some water, and stay strong on your treatment path."
    }

    var showVideoGuide by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .safeDrawingPadding()
    ) {
        // Subtle decorative ambient glow orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.18f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.18f, size.height * 0.18f),
                radius = size.width * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryAccent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.82f),
                radius = size.width * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (isDarkTheme) 0.94f else 0.97f
                    )
                ),
                border = BorderStroke(
                    width = 1.2.dp,
                    color = accentColor.copy(alpha = 0.28f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header: Abby Medics logo + brand + status pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AbbyMedicsLogoBadge(accentColor = accentColor)
                            Column {
                                Text(
                                    text = "Abby Medics",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isPre) "Dose preparation" else "Medication alarm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                    }

                    // Animated Medication-Taking Art Illustration
                    MedicationCareAnimation(
                        isPreReminder = isPre,
                        primaryColor = accentColor,
                        secondaryColor = secondaryAccent,
                        warmColor = warmAccent
                    )

                    // Encouraging headline & subtitle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = headlineText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = encouragingSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Medication Details Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = accentColor.copy(alpha = if (isDarkTheme) 0.14f else 0.08f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = payload.medicationName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AlarmDetailPill(
                                    label = "At ${payload.scheduledTime}",
                                    tint = accentColor
                                )
                                if (payload.strength.isNotBlank()) {
                                    AlarmDetailPill(
                                        label = payload.strength,
                                        tint = secondaryAccent
                                    )
                                }
                                if (payload.route.isNotBlank()) {
                                    AlarmDetailPill(
                                        label = payload.route,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (payload.dosageInstructions.isNotBlank()) {
                                Text(
                                    text = payload.dosageInstructions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }

                    // Expandable 3D guide on exact-time dose screen so the card stays centered & clean
                    if (!isPre) {
                        TextButton(
                            onClick = { showVideoGuide = !showVideoGuide },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (showVideoGuide) "Hide 3D guide" else "Show 3D administration guide",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                        }
                        if (showVideoGuide) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(10.dp)) {
                                    VideoPlayer3DView(administrationRoute = payload.route)
                                }
                            }
                        }
                    }

                    // Interactive Action Buttons
                    if (isPre) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onDismissPreparing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Got it, I'm preparing",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onAction(DOSE_OUTCOME_TAKEN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = "Taken early",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSnooze,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "Snooze 5 min",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onAction(DOSE_OUTCOME_TAKEN) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Mark as Taken",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onAction(DOSE_OUTCOME_NOT_TAKEN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "Not Taken",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onAction(DOSE_OUTCOME_SKIPPED) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "Skip",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }

                            TextButton(
                                onClick = onSnooze,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Snooze (5 Mins)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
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

@Composable
private fun AbbyMedicsLogoBadge(accentColor: Color) {
    val context = LocalContext.current
    val logoBitmap = remember {
        runCatching {
            context.assets.open("images/logo.png").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.4f)),
        shadowElevation = 3.dp,
        modifier = Modifier.size(44.dp)
    ) {
        if (logoBitmap != null) {
            Image(
                bitmap = logoBitmap,
                contentDescription = "Abby Medics logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text("♥", color = accentColor, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun AlarmDetailPill(
    label: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

/**
 * Calm, encouraging Canvas-drawn medication-taking illustration:
 * - Soft breathing pulse halos
 * - Floating wellness sparkles
 * - Illustrated glass of refreshing water with subtle wave sheen
 * - Two-tone medical capsule gently bobbing/tilting toward the water glass
 * - Small floating heart symbol encouraging self-care
 */
@Composable
private fun MedicationCareAnimation(
    isPreReminder: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    warmColor: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "doseCareArt")

    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPreReminder) 2400 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val floatOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPreReminder) 2000 else 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val capsuleTilt by infinite.animateFloat(
        initialValue = -18f,
        targetValue = if (isPreReminder) -8f else -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.34f

            // Expanding soft ripple ring
            drawCircle(
                color = primaryColor.copy(alpha = (1f - pulse) * 0.28f),
                radius = baseRadius + pulse * (size.minDimension * 0.16f),
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            // Soft inner backdrop circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.20f),
                        secondaryColor.copy(alpha = 0.08f)
                    ),
                    center = center,
                    radius = baseRadius * 1.18f
                ),
                radius = baseRadius * 1.18f,
                center = center
            )

            // Gentle orbiting sparkle dots
            for (i in 0..3) {
                val rad = Math.toRadians((orbitAngle + i * 90f).toDouble())
                val orbitR = size.minDimension * 0.43f
                val dotCenter = Offset(
                    x = center.x + (cos(rad) * orbitR).toFloat(),
                    y = center.y + (sin(rad) * orbitR).toFloat()
                )
                val dotColor = if (i % 2 == 0) secondaryColor else warmColor
                drawCircle(
                    color = dotColor.copy(alpha = 0.55f),
                    radius = if (i % 2 == 0) 4.dp.toPx() else 3.dp.toPx(),
                    center = dotCenter
                )
            }

            // Glass of water (right side of composition)
            val glassTopY = center.y - 16.dp.toPx()
            val glassBottomY = center.y + 30.dp.toPx()
            val glassCenterX = center.x + 20.dp.toPx()
            val glassTopHalfW = 19.dp.toPx()
            val glassBottomHalfW = 14.dp.toPx()

            val glassPath = Path().apply {
                moveTo(glassCenterX - glassTopHalfW, glassTopY)
                lineTo(glassCenterX + glassTopHalfW, glassTopY)
                lineTo(glassCenterX + glassBottomHalfW, glassBottomY)
                lineTo(glassCenterX - glassBottomHalfW, glassBottomY)
                close()
            }
            val waterTopY = glassTopY + 13.dp.toPx() + (floatOffset * 0.22f).dp.toPx()
            val waterPath = Path().apply {
                moveTo(glassCenterX - (glassTopHalfW - 3.dp.toPx()), waterTopY)
                lineTo(glassCenterX + (glassTopHalfW - 3.dp.toPx()), waterTopY)
                lineTo(glassCenterX + (glassBottomHalfW - 2.dp.toPx()), glassBottomY - 2.dp.toPx())
                lineTo(glassCenterX - (glassBottomHalfW - 2.dp.toPx()), glassBottomY - 2.dp.toPx())
                close()
            }
            drawPath(path = glassPath, color = Color.White.copy(alpha = 0.65f))
            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(secondaryColor.copy(alpha = 0.65f), primaryColor.copy(alpha = 0.85f)),
                    startY = waterTopY,
                    endY = glassBottomY
                )
            )
            // Tiny glass rim & outline
            drawPath(
                path = glassPath,
                color = primaryColor.copy(alpha = 0.7f),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Vertical specular shine on glass
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(glassCenterX - 9.dp.toPx(), glassTopY + 10.dp.toPx()),
                end = Offset(glassCenterX - 7.dp.toPx(), glassBottomY - 8.dp.toPx()),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Two-tone floating medical capsule (left-upper side, gently bobbing)
            val capsuleCenter = Offset(
                x = center.x - 18.dp.toPx(),
                y = center.y - 6.dp.toPx() + floatOffset.dp.toPx()
            )
            val capsuleW = 48.dp.toPx()
            val capsuleH = 22.dp.toPx()
            rotate(degrees = capsuleTilt, pivot = capsuleCenter) {
                val left = capsuleCenter.x - capsuleW / 2f
                val top = capsuleCenter.y - capsuleH / 2f
                // Full capsule shadow-base (light crisp half)
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(left, top),
                    size = Size(capsuleW, capsuleH),
                    cornerRadius = CornerRadius(capsuleH / 2f, capsuleH / 2f)
                )
                // Primary colored half (left half)
                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(left, top),
                    size = Size(capsuleW * 0.54f, capsuleH),
                    cornerRadius = CornerRadius(capsuleH / 2f, capsuleH / 2f)
                )
                // Clean capsule divider trim
                drawRect(
                    color = primaryColor,
                    topLeft = Offset(left + capsuleW * 0.42f, top),
                    size = Size(capsuleW * 0.12f, capsuleH)
                )
                // Subtle sheen across top of capsule
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(left + 10.dp.toPx(), top + 5.dp.toPx()),
                    end = Offset(left + capsuleW - 12.dp.toPx(), top + 5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Crisp outer stroke
                drawRoundRect(
                    color = primaryColor.copy(alpha = 0.75f),
                    topLeft = Offset(left, top),
                    size = Size(capsuleW, capsuleH),
                    cornerRadius = CornerRadius(capsuleH / 2f, capsuleH / 2f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            // Little warm floating heart above right
            val heartCenter = Offset(
                x = center.x + 8.dp.toPx(),
                y = center.y - 34.dp.toPx() - (floatOffset * 0.6f).dp.toPx()
            )
            val hs = 7.dp.toPx()
            val heartPath = Path().apply {
                moveTo(heartCenter.x, heartCenter.y + hs * 0.75f)
                cubicTo(
                    heartCenter.x - hs * 1.4f, heartCenter.y - hs * 0.1f,
                    heartCenter.x - hs * 0.9f, heartCenter.y - hs * 1.15f,
                    heartCenter.x, heartCenter.y - hs * 0.35f
                )
                cubicTo(
                    heartCenter.x + hs * 0.9f, heartCenter.y - hs * 1.15f,
                    heartCenter.x + hs * 1.4f, heartCenter.y - hs * 0.1f,
                    heartCenter.x, heartCenter.y + hs * 0.75f
                )
                close()
            }
            drawPath(path = heartPath, color = warmColor)
        }
    }
}

@Preview(name = "Pre-Dose Alarm (Light)", showBackground = true, heightDp = 780)
@Composable
private fun PreDoseAlarmLightPreview() {
    AbbyMedicsTheme(darkTheme = false) {
        DoseAlarmContent(
            payload = DoseAlarmPayload(
                medicationId = 1L,
                medicationName = "Paracetamol",
                strength = "500mg",
                dosageInstructions = "1 Tablet after food",
                scheduledTime = "14:00",
                route = "Oral",
                isPreReminder = true,
                minutesBefore = 10,
                isTest = false,
                notificationId = 1
            ),
            isDarkTheme = false,
            onDismissPreparing = {},
            onAction = {},
            onSnooze = {}
        )
    }
}

@Preview(name = "Exact Dose Alarm (Dark)", showBackground = true, heightDp = 780)
@Composable
private fun ExactDoseAlarmDarkPreview() {
    AbbyMedicsTheme(darkTheme = true) {
        DoseAlarmContent(
            payload = DoseAlarmPayload(
                medicationId = 1L,
                medicationName = "Paracetamol",
                strength = "500mg",
                dosageInstructions = "1 Tablet with a full glass of water",
                scheduledTime = "14:00",
                route = "Oral",
                isPreReminder = false,
                minutesBefore = 0,
                isTest = false,
                notificationId = 2
            ),
            isDarkTheme = true,
            onDismissPreparing = {},
            onAction = {},
            onSnooze = {}
        )
    }
}
