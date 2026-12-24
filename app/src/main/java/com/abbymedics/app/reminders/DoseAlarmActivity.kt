package com.abbymedics.app.reminders

import android.app.KeyguardManager
import android.content.Context
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Vibrator
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.abbymedics.app.AppLanguagePreferences
import com.abbymedics.app.LocalAppLanguage
import com.abbymedics.app.R
import com.abbymedics.app.Text
import com.abbymedics.app.UserProfilePreferences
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

class DoseAlarmActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure Activity shows full screen above lockscreen and turns screen on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1L)
        val medicationName = intent.getStringExtra("medication_name") ?: "Medication"
        val strength = intent.getStringExtra("strength") ?: ""
        val dosageInstructions = intent.getStringExtra("dosage_instructions") ?: ""
        val scheduledTime = intent.getStringExtra(EXTRA_SCHEDULED_TIME) ?: "07:00"
        val route = intent.getStringExtra("route") ?: "Oral"

        startAlarmSoundAndVibration()

        val appLanguage = AppLanguagePreferences.load(applicationContext)

        setContent {
            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                AbbyMedicsTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                    DoseAlarmContent(
                        medicationId = medicationId,
                        medicationName = medicationName,
                        strength = strength,
                        dosageInstructions = dosageInstructions,
                        scheduledTime = scheduledTime,
                        route = route,
                        onAction = { outcome ->
                            stopAlarm()
                            if (medicationId != -1L) {
                                recordOutcome(medicationId, scheduledTime, medicationName, outcome)
                            }
                            finish()
                        },
                        onSnooze = {
                            stopAlarm()
                            snooze5Mins(medicationId, scheduledTime, medicationName, strength, dosageInstructions, route)
                            finish()
                        }
                    )
                }
            }
            }
        }
    }

    private fun startAlarmSoundAndVibration() {
        runCatching {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            mediaPlayer = MediaPlayer.create(applicationContext, alarmUri)?.apply {
                isLooping = true
                start()
            }
            vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            @Suppress("DEPRECATION")
            vibrator?.vibrate(longArrayOf(0, 800, 400, 800), 0)
        }
    }

    private fun stopAlarm() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            vibrator?.cancel()
        }
    }

    private fun recordOutcome(medicationId: Long, scheduledTime: String, medicationName: String, outcome: String) {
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

    private fun snooze5Mins(
        medicationId: Long,
        scheduledTime: String,
        medicationName: String,
        strength: String,
        dosageInstructions: String,
        route: String
    ) {
        AlarmReceiver.scheduleExactAlarm(
            context = applicationContext,
            triggerAtMillis = System.currentTimeMillis() + 5 * 60 * 1000L,
            medicationId = medicationId,
            medicationName = medicationName,
            strength = strength,
            dosageInstructions = dosageInstructions,
            scheduledTime = scheduledTime,
            route = route,
            isPreReminder = false
        )
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }
}

@Composable
private fun DoseAlarmContent(
    medicationId: Long,
    medicationName: String,
    strength: String,
    dosageInstructions: String,
    scheduledTime: String,
    route: String,
    onAction: (String) -> Unit,
    onSnooze: () -> Unit
) {
    val context = LocalContext.current
    val userProfile = remember { UserProfilePreferences.load(context) }
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val encouragingGreeting = when {
        hour in 5..11 -> " Good morning warrior! It's time to take your medicine(s)."
        hour in 12..16 -> " Good afternoon champion! Stay strong on your healing path."
        else -> " Good evening warrior! Time for your evening dose before resting."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⏰ FULL SCREEN DOSE ALARM",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = encouragingGreeting,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Dose Scheduled for $scheduledTime",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = medicationName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (strength.isNotBlank()) {
                    Text("Strength: $strength", style = MaterialTheme.typography.bodyLarge)
                }
                if (dosageInstructions.isNotBlank()) {
                    Text("Instructions: $dosageInstructions", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "3D Administration Video Guide",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                VideoPlayer3DView(
                    administrationRoute = route
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onAction(DOSE_OUTCOME_TAKEN) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mark as Taken")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onAction(DOSE_OUTCOME_NOT_TAKEN) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Not Taken")
                }
                OutlinedButton(
                    onClick = { onAction(DOSE_OUTCOME_SKIPPED) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Skip")
                }
            }

            OutlinedButton(
                onClick = onSnooze,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Snooze (5 Mins)")
            }
        }
    }
}
