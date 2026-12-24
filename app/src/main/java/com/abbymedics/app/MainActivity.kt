package com.abbymedics.app

import android.app.KeyguardManager
import android.content.Intent
import android.net.Uri
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalContentColor

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.abbymedics.app.data.AbbyMedicsDatabase
import com.abbymedics.app.data.DOSE_OUTCOME_TAKEN
import com.abbymedics.app.data.DemoDoseRecord
import com.abbymedics.app.data.DoseRecordRepository
import com.abbymedics.app.data.HealthTipsRepository
import com.abbymedics.app.data.MedicationPlanDao
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.MenstrualLogEntity
import com.abbymedics.app.data.courseEndDateKey
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.isScheduledOn
import com.abbymedics.app.data.sampleTimes
import com.abbymedics.app.data.todayDateKey
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.LaunchedEffect
import com.abbymedics.app.reminders.DailyHealthTipScheduler
import com.abbymedics.app.reminders.DemoReminderScheduler
import com.abbymedics.app.reminders.WaterReminderScheduler
import com.abbymedics.app.ui.theme.AbbyMedicsTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private enum class AppSection(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    ACTIVITY("Activity", Icons.Default.Favorite),
    MEDICINES("Medicines", Icons.AutoMirrored.Filled.List),
    HISTORY("History", Icons.Default.DateRange),
    CYCLE("Cycle", Icons.Default.DateRange),
    STG("STG", Icons.Default.Info),
    PROFILE("Profile", Icons.Default.Person)
}

@Composable
private fun ActivityStepIcon() {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(24.dp)) {
        val unit = size.minDimension / 24f
        fun point(x: Float, y: Float) = Offset(x * unit, y * unit)
        val stroke = 2f * unit
        drawCircle(color, radius = 2f * unit, center = point(14f, 4.5f))
        drawLine(color, point(13.4f, 7f), point(11.4f, 13f), stroke, cap = StrokeCap.Round)
        drawLine(color, point(12.8f, 8.8f), point(8f, 7.2f), stroke, cap = StrokeCap.Round)
        drawLine(color, point(12.8f, 8.8f), point(17f, 11.2f), stroke, cap = StrokeCap.Round)
        drawLine(color, point(11.4f, 13f), point(7.2f, 18.2f), stroke, cap = StrokeCap.Round)
        drawLine(color, point(11.4f, 13f), point(17.4f, 17.2f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun CycleCalendarIcon() {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(24.dp)) {
        val unit = size.minDimension / 24f
        drawRoundRect(
            color = color,
            topLeft = Offset(3f * unit, 4.5f * unit),
            size = Size(18f * unit, 16.5f * unit),
            cornerRadius = CornerRadius(2f * unit, 2f * unit),
            style = Stroke(width = 1.8f * unit)
        )
        drawLine(color, Offset(3.8f * unit, 9f * unit), Offset(20.2f * unit, 9f * unit), 1.8f * unit)
        drawLine(color, Offset(8f * unit, 3f * unit), Offset(8f * unit, 6.5f * unit), 1.8f * unit, cap = StrokeCap.Round)
        drawLine(color, Offset(16f * unit, 3f * unit), Offset(16f * unit, 6.5f * unit), 1.8f * unit, cap = StrokeCap.Round)
        drawCircle(color, 1f * unit, Offset(8f * unit, 13f * unit))
        drawCircle(color, 1f * unit, Offset(12f * unit, 13f * unit))
        drawCircle(color, 1f * unit, Offset(16f * unit, 13f * unit))
        drawCircle(color, 1f * unit, Offset(8f * unit, 17f * unit))
        drawCircle(color, 1.3f * unit, Offset(16f * unit, 17f * unit))
    }
}

@Composable
private fun CinematicIntroScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    var revealed by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
        delay(2_700)
        closing = true
    }
    LaunchedEffect(closing) {
        if (closing) {
            delay(260)
            onFinished()
        }
    }
    DisposableEffect(context.applicationContext) {
        val player = runCatching {
            MediaPlayer.create(context.applicationContext, R.raw.abby_intro_theme)
        }.getOrNull()
        if (player != null) {
            runCatching { player.setVolume(0.82f, 0.82f) }
            runCatching { player.start() }
        }
        onDispose {
            if (player != null) {
                if (runCatching { player.isPlaying }.getOrDefault(false)) runCatching { player.stop() }
                runCatching { player.release() }
            }
        }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = when {
            closing -> 0f
            revealed -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (closing) 260 else 850),
        label = "introFade"
    )
    val logoScale by animateFloatAsState(
        targetValue = when {
            closing -> 0.94f
            revealed -> 1f
            else -> 0.72f
        },
        animationSpec = tween(durationMillis = 900),
        label = "introLogoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF041923), Color(0xFF073847), Color(0xFF03141E))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00BFA5).copy(alpha = 0.20f * contentAlpha), Color.Transparent),
                    center = center,
                    radius = size.width * 0.56f
                ),
                radius = size.width * 0.56f,
                center = center
            )
            repeat(34) { index ->
                val x = ((index * 37) % 101) / 100f * size.width
                val y = ((index * 53 + 17) % 97) / 100f * size.height
                val radius = (1.1f + (index % 3) * 0.55f).dp.toPx()
                val twinkle = (0.18f + (index % 5) * 0.055f) * contentAlpha
                drawCircle(Color(0xFF9CF6E7).copy(alpha = twinkle), radius, Offset(x, y))
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(194.dp).scale(logoScale)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(Color(0xFF8CF3E2).copy(alpha = 0.10f), radius = size.minDimension * 0.49f, center = center)
                    drawCircle(Color(0xFF8CF3E2).copy(alpha = 0.42f), radius = size.minDimension * 0.43f, center = center, style = Stroke(width = 1.5.dp.toPx()))
                    drawCircle(Color.White.copy(alpha = 0.13f), radius = size.minDimension * 0.36f, center = center, style = Stroke(width = 1.dp.toPx()))
                }
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFFF5FCFF),
                    shadowElevation = 20.dp,
                    modifier = Modifier.size(118.dp).scale(logoScale)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "Abby Medics logo",
                        modifier = Modifier.padding(5.dp)
                    )
                }
            }
            Text(
                text = "ABBY MEDICS",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = Color.White
            )
            Text(
                text = "Better Health. Brighter Tomorrow.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFB8D8DE)
            )
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(74.dp)
                    .height(2.dp)
                    .background(Color(0xFF57D8D0), CircleShape)
            )
        }

        TextButton(
            onClick = { closing = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        ) {
            Text("Skip intro", color = Color(0xFFB8D8DE), style = MaterialTheme.typography.labelLarge)
        }
    }
}

class MainActivity : FragmentActivity() {
    private val database by lazy { AbbyMedicsDatabase.getInstance(applicationContext) }
    private val doseRepository by lazy { DoseRecordRepository(database.doseRecordDao()) }

    private data class UpdateInfo(
        val versionCode: Int,
        val versionName: String,
        val apkUrl: String,
        val releaseNotes: String
    )
    private var updateInfo by mutableStateOf<UpdateInfo?>(null)

    private var appLockEnabled by mutableStateOf(false)
    private var screenCaptureProtectionEnabled by mutableStateOf(false)
    private var isAppAuthenticated by mutableStateOf(true)
    private var phoneSecurityAvailable by mutableStateOf(false)
    private var authenticationInProgress = false
    private var authenticationMessage by mutableStateOf<String?>(null)
    private lateinit var credentialResultLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DemoReminderScheduler.missedDoseTrackingStartedAt(applicationContext)
        enableEdgeToEdge()
        LegacyAuthenticationCleanup.clear(applicationContext)

        appLockEnabled = AppLockPreferences.load(applicationContext)
        screenCaptureProtectionEnabled = ScreenCaptureProtectionPreferences.load(applicationContext)
        if (screenCaptureProtectionEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        WaterReminderScheduler.enable(applicationContext)
        DailyHealthTipScheduler.enable(applicationContext)
        MobileAds.initialize(this) {}
        checkForUpdates()
        isAppAuthenticated = !appLockEnabled
        phoneSecurityAvailable = isDeviceSecure()
        credentialResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            authenticationInProgress = false
            if (result.resultCode == RESULT_OK) {
                isAppAuthenticated = true
                authenticationMessage = null
            } else {
                authenticationMessage = localizedText(
                    AppLanguagePreferences.load(applicationContext),
                    "Unlock to continue in Abby Medics."
                )
            }
        }

        val medicationPlanDao = database.medicationPlanDao()
        val initialAppLanguage = AppLanguagePreferences.load(applicationContext)
        val initialHasStarted = AppLanguagePreferences.hasCompletedWelcome(applicationContext)
        setContent {
            var hasCompletedIntro by rememberSaveable { mutableStateOf(false) }
            var selectedThemeModeName by rememberSaveable {
                mutableStateOf(AppThemePreferences.load(applicationContext).name)
            }
            val selectedThemeMode = runCatching { AppThemeMode.valueOf(selectedThemeModeName) }
                .getOrDefault(AppThemeMode.SYSTEM)
            val useDarkTheme = when (selectedThemeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = hasCompletedIntro && !useDarkTheme
                    isAppearanceLightNavigationBars = hasCompletedIntro && !useDarkTheme
                }
            }

            AbbyMedicsTheme(darkTheme = useDarkTheme) {
                var userProfile by remember { mutableStateOf(UserProfilePreferences.load(applicationContext)) }
                var hasCompletedWelcome by rememberSaveable { mutableStateOf(initialHasStarted) }
                var selectedLanguageName by rememberSaveable { mutableStateOf(initialAppLanguage.name) }
                val selectedWelcomeLanguage = runCatching { AppLanguage.valueOf(selectedLanguageName) }
                    .getOrDefault(AppLanguage.ENGLISH)

                if (!hasCompletedIntro) {
                    CinematicIntroScreen(onFinished = { hasCompletedIntro = true })
                } else if (!hasCompletedWelcome) {
                    CompositionLocalProvider(LocalAppLanguage provides selectedWelcomeLanguage) {
                        WelcomeScreen(
                            onGetStarted = {
                                AppLanguagePreferences.markWelcomeCompleted(applicationContext)
                                hasCompletedWelcome = true
                            },
                            appLanguage = selectedWelcomeLanguage,
                            onSelectLanguage = { language ->
                                selectedLanguageName = language.name
                                AppLanguagePreferences.save(applicationContext, language)
                            }
                        )
                    }
                } else if (!userProfile.hasLocalProfile) {
                    CompositionLocalProvider(
                        LocalAppLanguage provides selectedWelcomeLanguage
                    ) {
                        RegistrationScreen(
                            onSaveProfile = { profile ->
                                val savedProfile = profile.copy(hasLocalProfile = true)
                                UserProfilePreferences.save(applicationContext, savedProfile)
                                userProfile = savedProfile
                            }
                        )
                    }
                } else if (appLockEnabled && !isAppAuthenticated) {
                    CompositionLocalProvider(
                        LocalAppLanguage provides AppLanguagePreferences.load(applicationContext)
                    ) {
                        AppLockScreen(
                            phoneSecurityAvailable = phoneSecurityAvailable,
                            statusMessage = authenticationMessage,
                            onUnlock = ::authenticateForUnlock,
                            onSetUpPhoneLock = {
                                startActivity(Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS))
                            }
                        )
                    }
                } else {
                    val todayKey = todayDateKey()

                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) {
                            lifecycleScope.launch { refreshEnabledReminders(medicationPlanDao) }
                        }
                    }

                    LaunchedEffect(Unit) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (ContextCompat.checkSelfPermission(
                                    applicationContext,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }

                    var showDailyHealthTip by rememberSaveable {
                        mutableStateOf(!DailyHealthTipPreferences.isDismissedForToday(applicationContext, todayKey))
                    }

                    if (showDailyHealthTip) {
                        val todayTip = HealthTipsRepository.getTodayTip(todayKey)
                        DailyHealthTipDialog(
                            tip = todayTip,
                            onDismissTip = {
                                DailyHealthTipPreferences.setDismissedForToday(applicationContext, todayKey)
                                showDailyHealthTip = false
                            }
                        )
                    }

                    val doseRecords by doseRepository.doseRecords.collectAsState(initial = emptyList())
                    val medicationPlans by medicationPlanDao.observeAll().collectAsState(initial = emptyList())
                    val menstrualLogDao = database.menstrualLogDao()
                    val menstrualLogs by menstrualLogDao.observeAll().collectAsState(initial = emptyList())

                    // Ended courses remain in Room and appear in the Completed history filter.
                    var showCongratulatoryDialog by rememberSaveable { mutableStateOf(false) }

                    if (showCongratulatoryDialog) {
                        AlertDialog(
                            onDismissRequest = { showCongratulatoryDialog = false },
                            title = { Text("🎉 Wonderful Job!") },
                            text = { Text("Dose successfully recorded! Keep going with your treatment journey. Your health progress is amazing!") },
                            confirmButton = {
                                TextButton(onClick = { showCongratulatoryDialog = false }) {
                                    Text("Continue")
                                }
                            }
                        )
                    }

                    updateInfo?.let { info ->
                        AlertDialog(
                            onDismissRequest = { updateInfo = null },
                            title = { Text("Update available (v${info.versionName})") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(info.releaseNotes)
                                    Text("A new version of Abby Medics is ready to download.")
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.apkUrl))
                                            startActivity(intent)
                                        }
                                        updateInfo = null
                                    }
                                ) { Text("Update now") }
                            },
                            dismissButton = {
                                TextButton(onClick = { updateInfo = null }) { Text("Later") }
                            }
                        )
                    }

                    AbbyMedicsApp(
                        initialAppLanguage = selectedWelcomeLanguage,
                        appThemeMode = selectedThemeMode,
                        onSelectAppThemeMode = { mode ->
                            selectedThemeModeName = mode.name
                            AppThemePreferences.save(applicationContext, mode)
                        },
                        onSaveAppLanguage = { AppLanguagePreferences.save(applicationContext, it) },
                        isAppLockEnabled = appLockEnabled,
                        isScreenCaptureProtectionEnabled = screenCaptureProtectionEnabled,
                        onScreenCaptureProtectionChanged = ::applyScreenCaptureProtection,
                        canEnableAppLock = phoneSecurityAvailable,
                        onAppLockChanged = ::applyAppLockSetting,
                        onLockAppNow = ::lockAppNow,
                        userProfile = userProfile,
                        onUpdateProfile = { updated ->
                            UserProfilePreferences.save(applicationContext, updated)
                            userProfile = updated
                        },
                        doseRecords = doseRecords,
                        medicationPlans = medicationPlans,
                        menstrualLogs = menstrualLogs,
                        onRecordDemoDose = { medication, scheduledTime, outcome ->
                            lifecycleScope.launch {
                                doseRepository.recordDemoDose(medication, scheduledTime, outcome)
                                if (outcome == DOSE_OUTCOME_TAKEN) {
                                    showCongratulatoryDialog = true
                                }
                            }
                        },
                        onScheduleDemoSnooze = { medication, scheduledTime, delayMinutes ->
                            DemoReminderScheduler.scheduleSnooze(
                                applicationContext,
                                medication,
                                scheduledTime,
                                delayMinutes
                            )
                        },
                        onUndoDemoDose = { record ->
                            lifecycleScope.launch { doseRepository.undoDemoDose(record) }
                        },
                        onChangeDemoDoseOutcome = { record, outcome ->
                            lifecycleScope.launch {
                                doseRepository.changeDemoDoseOutcome(record, outcome)
                            }
                        },
                        onClearDemoHistory = {
                            lifecycleScope.launch { doseRepository.clearDemoHistory() }
                        },
                        onSaveMedication = { plan -> saveMedicationPlan(medicationPlanDao, plan) },
                        onDeleteArchivedPlan = { plan ->
                            lifecycleScope.launch {
                                database.withTransaction {
                                    database.doseRecordDao().deleteForMedication(plan.id)
                                    medicationPlanDao.delete(plan)
                                }
                                refreshEnabledReminders(medicationPlanDao)
                            }
                        },
                        onArchiveMedication = { plan, archived ->
                            lifecycleScope.launch {
                                medicationPlanDao.update(plan.copy(isArchived = archived))
                                refreshEnabledReminders(medicationPlanDao)
                            }
                        },
                        onSaveMenstrualLog = { log ->
                            lifecycleScope.launch {
                                if (log.id == 0L) menstrualLogDao.insert(log)
                                else menstrualLogDao.update(log)
                            }
                        },
                        onDeleteMenstrualLog = { log ->
                            lifecycleScope.launch { menstrualLogDao.delete(log) }
                        }
                    )
                }
            }
        }
        lifecycleScope.launch { refreshEnabledReminders(medicationPlanDao) }
    }

    private fun applyScreenCaptureProtection(enabled: Boolean) {
        ScreenCaptureProtectionPreferences.save(applicationContext, enabled)
        screenCaptureProtectionEnabled = enabled
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    override fun onResume() {
        super.onResume()
        ActivityStepSensorMonitor.start(applicationContext)
        lifecycleScope.launch {
            val now = System.currentTimeMillis()
            val plans = database.medicationPlanDao().observeAll().first()
            doseRepository.autoMarkOverdueDoses(
                plans = plans,
                nowMillis = now,
                trackingStartedAtMillis = DemoReminderScheduler.missedDoseTrackingStartedAt(applicationContext),
                reminderLeadMinutes = DemoReminderScheduler.advanceMinutes(applicationContext)
            )
        }
    }

    override fun onPause() {
        ActivityStepSensorMonitor.stop()
        super.onPause()
    }

    override fun onStart() {
        super.onStart()
        phoneSecurityAvailable = isDeviceSecure()
        if (appLockEnabled && !isAppAuthenticated && !authenticationInProgress) {
            authenticateForUnlock()
        }
    }

    override fun onStop() {
        if (appLockEnabled && !authenticationInProgress) {
            isAppAuthenticated = false
        }
        super.onStop()
    }

    private fun applyAppLockSetting(enabled: Boolean) {
        if (!enabled) {
            AppLockPreferences.save(applicationContext, false)
            appLockEnabled = false
            isAppAuthenticated = true
            authenticationMessage = null
            return
        }

        phoneSecurityAvailable = isDeviceSecure()
        if (!phoneSecurityAvailable) return
        AppLockPreferences.save(applicationContext, true)
        appLockEnabled = true
        isAppAuthenticated = false
        authenticateForUnlock()
    }

    private fun lockAppNow() {
        if (!appLockEnabled) return
        authenticationMessage = null
        isAppAuthenticated = false
    }

    private fun checkForUpdates() {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val url = java.net.URL("https://raw.githubusercontent.com/Mbonair/AbbyMedics/master/version.json")
                val connection = (url.openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                if (connection.responseCode == 200) {
                    val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObj = org.json.JSONObject(jsonString)
                    val remoteCode = jsonObj.getInt("versionCode")
                    val remoteName = jsonObj.getString("versionName")
                    val apkUrl = jsonObj.getString("apkUrl")
                    val notes = jsonObj.optString("releaseNotes", "New update available.")

                    val currentCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        packageManager.getPackageInfo(packageName, 0).longVersionCode.toInt()
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(packageName, 0).versionCode
                    }

                    if (remoteCode > currentCode) {
                        withContext(Dispatchers.Main) {
                            updateInfo = UpdateInfo(remoteCode, remoteName, apkUrl, notes)
                        }
                    }
                }
            }
        }
    }

    private fun isDeviceSecure(): Boolean =
        (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceSecure

    private fun authenticateForUnlock() {
        if (!appLockEnabled || isAppAuthenticated || authenticationInProgress) return

        phoneSecurityAvailable = isDeviceSecure()
        if (!phoneSecurityAvailable) {
            authenticationMessage = localizedText(
                AppLanguagePreferences.load(applicationContext),
                "Set up a phone screen lock to unlock Abby Medics."
            )
            return
        }

        authenticationMessage = null
        authenticationInProgress = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val authenticators =
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            if (BiometricManager.from(this).canAuthenticate(authenticators) !=
                BiometricManager.BIOMETRIC_SUCCESS
            ) {
                authenticationInProgress = false
                authenticationMessage = localizedText(
                    AppLanguagePreferences.load(applicationContext),
                    "Phone authentication is unavailable. Check the screen lock settings."
                )
                return
            }

            val prompt = BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(this),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        authenticationInProgress = false
                        isAppAuthenticated = true
                        authenticationMessage = null
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        authenticationInProgress = false
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                        ) {
                            authenticationMessage = localizedText(
                                AppLanguagePreferences.load(applicationContext),
                                "Unlock to continue in Abby Medics."
                            )
                        }
                    }
                }
            )
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(localizedText(AppLanguagePreferences.load(applicationContext), "Unlock Abby Medics"))
                .setSubtitle(localizedText(AppLanguagePreferences.load(applicationContext), "Use your device screen lock to continue."))
                .setAllowedAuthenticators(authenticators)
                .build()
            prompt.authenticate(promptInfo)
        } else {
            showDeviceCredentialPrompt()
        }
    }

    @Suppress("DEPRECATION")
    private fun showDeviceCredentialPrompt() {
        val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        val credentialIntent = keyguardManager.createConfirmDeviceCredentialIntent(
            localizedText(AppLanguagePreferences.load(applicationContext), "Unlock Abby Medics"),
            localizedText(AppLanguagePreferences.load(applicationContext), "Use your device screen lock to continue.")
        )
        if (credentialIntent == null) {
            authenticationInProgress = false
            authenticationMessage = localizedText(
                AppLanguagePreferences.load(applicationContext),
                "Phone authentication is unavailable. Check the screen lock settings."
            )
        } else {
            credentialResultLauncher.launch(credentialIntent)
        }
    }

    private fun saveMedicationPlan(dao: MedicationPlanDao, plan: MedicationPlanEntity) {
        lifecycleScope.launch {
            if (plan.id == 0L) dao.insert(plan) else dao.update(plan)
            refreshEnabledReminders(dao)
        }
    }

    private suspend fun refreshEnabledReminders(dao: MedicationPlanDao) {
        if (!DemoReminderScheduler.areEnabled(applicationContext)) return
        val todayKey = todayDateKey()
        val activePlans = dao.observeAll().first().filter { plan ->
            !plan.isArchived && (plan.courseEndDateKey()?.let { todayKey <= it } ?: true)
        }
        if (activePlans.isEmpty()) DemoReminderScheduler.disable(applicationContext)
        else DemoReminderScheduler.enable(applicationContext, activePlans)
    }
}@Composable
internal fun AbbyMedicsApp(
    initialAppLanguage: AppLanguage,
    appThemeMode: AppThemeMode,
    onSelectAppThemeMode: (AppThemeMode) -> Unit,
    onSaveAppLanguage: (AppLanguage) -> Unit,
    isAppLockEnabled: Boolean,
    canEnableAppLock: Boolean,
    onAppLockChanged: (Boolean) -> Unit,
    isScreenCaptureProtectionEnabled: Boolean,
    onScreenCaptureProtectionChanged: (Boolean) -> Unit,
    onLockAppNow: () -> Unit,
    userProfile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
    doseRecords: List<DemoDoseRecord>,
    medicationPlans: List<MedicationPlanEntity>,
    menstrualLogs: List<MenstrualLogEntity>,
    onRecordDemoDose: (MedicationPlanEntity, String, String) -> Unit,
    onScheduleDemoSnooze: (MedicationPlanEntity, String, Long) -> Boolean,
    onUndoDemoDose: (DemoDoseRecord) -> Unit,
    onChangeDemoDoseOutcome: (DemoDoseRecord, String) -> Unit,
    onClearDemoHistory: () -> Unit,
    onSaveMedication: (MedicationPlanEntity) -> Unit,
    onDeleteArchivedPlan: (MedicationPlanEntity) -> Unit,
    onArchiveMedication: (MedicationPlanEntity, Boolean) -> Unit,
    onSaveMenstrualLog: (MenstrualLogEntity) -> Unit,
    onDeleteMenstrualLog: (MenstrualLogEntity) -> Unit
) {
    var selectedSectionName by rememberSaveable { mutableStateOf(AppSection.HOME.name) }
    var pendingStgPageNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var showReviewDemo by rememberSaveable { mutableStateOf(false) }
    var appLanguageName by rememberSaveable { mutableStateOf(initialAppLanguage.name) }
    val appLanguage = runCatching { AppLanguage.valueOf(appLanguageName) }
        .getOrDefault(AppLanguage.ENGLISH)

    val isFemale = userProfile.gender.equals("Female", ignoreCase = true)
    val visibleSections = if (isFemale) {
        AppSection.entries.toList()
    } else {
        AppSection.entries.filter { it != AppSection.CYCLE }
    }

    val selectedSection = if (selectedSectionName == AppSection.CYCLE.name && !isFemale) {
        AppSection.HOME
    } else {
        AppSection.valueOf(selectedSectionName)
    }
    val isKeyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    var viewingDrugName by rememberSaveable { mutableStateOf<String?>(null) }
    var showReminderCenter by rememberSaveable { mutableStateOf(false) }

    if (viewingDrugName != null) {
        DrugInfoDialog(
            drugName = viewingDrugName!!,
            onDismiss = { viewingDrugName = null }
        )
    }

    val todayKey = localDateKey(System.currentTimeMillis())
    val todayDoseRecords = doseRecords.filter { it.localDateKey == todayKey }
    val homeReminderCount = medicationPlans
        .filter { plan ->
            !plan.isArchived && plan.isOnCourse(todayKey) && plan.isScheduledOn(todayKey)
        }
        .sumOf { plan ->
            plan.sampleTimes().count { scheduledTime ->
                todayDoseRecords.none {
                    it.medicationId == plan.id && it.scheduledTime == scheduledTime
                }
            }
        }

    if (showReminderCenter) {
        HomeReminderDialog(
            plans = medicationPlans,
            todayDoseRecords = todayDoseRecords,
            todayKey = todayKey,
            onDismiss = { showReminderCenter = false }
        )
    }

    val bottomNavSections = if (isFemale) {
        listOf(AppSection.HOME, AppSection.ACTIVITY, AppSection.MEDICINES, AppSection.HISTORY, AppSection.CYCLE, AppSection.STG)
    } else {
        listOf(AppSection.HOME, AppSection.ACTIVITY, AppSection.MEDICINES, AppSection.HISTORY, AppSection.STG)
    }
    val useBrandedTopBar = selectedSection in setOf(
        AppSection.HOME,
        AppSection.ACTIVITY,
        AppSection.MEDICINES,
        AppSection.HISTORY,
        AppSection.STG
    )

    CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
    @OptIn(ExperimentalMaterial3Api::class)
    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        topBar = {
            if (!isKeyboardVisible) {
                if (useBrandedTopBar) {
                    AbbyHomeTopBar(
                        pendingCount = homeReminderCount,
                        profilePhotoUri = userProfile.profilePhotoUri,
                        userEmail = userProfile.email.ifBlank { userProfile.phoneNumber },
                        onOpenNotifications = { showReminderCenter = true },
                        onOpenProfile = { selectedSectionName = AppSection.PROFILE.name }
                    )
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Abby Medics",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        actions = {
                            IconButton(onClick = { selectedSectionName = AppSection.PROFILE.name }) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        },
        bottomBar = {
            if (!isKeyboardVisible) {
                NavigationBar {
                    bottomNavSections.forEach { section ->
                        NavigationBarItem(
                            selected = selectedSection == section,
                            onClick = { selectedSectionName = section.name },
                            icon = {
                                when (section) {
                                    AppSection.ACTIVITY -> ActivityStepIcon()
                                    AppSection.CYCLE -> CycleCalendarIcon()
                                    else -> Icon(imageVector = section.icon, contentDescription = section.label)
                                }
                            },
                            label = { Text(section.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    ) { contentPadding ->
        when (selectedSection) {
            AppSection.HOME -> HomeOverviewScreen(
                contentPadding = contentPadding,
                medicationPlans = medicationPlans,
                todayDoseRecords = todayDoseRecords,
                allDoseRecords = doseRecords,
                onRecordDemoDose = onRecordDemoDose,
                onScheduleDemoSnooze = onScheduleDemoSnooze,
                onUndoDemoDose = onUndoDemoDose,
                onOpenMedicines = { selectedSectionName = AppSection.MEDICINES.name },
                onOpenHistory = { selectedSectionName = AppSection.HISTORY.name }
            )

            AppSection.ACTIVITY -> ActivityWellnessScreen(
                contentPadding = contentPadding,
                profile = userProfile,
                onUpdateProfile = { updatedProfile ->
                    onUpdateProfile(updatedProfile)
                }
            )

            AppSection.MEDICINES -> MedicationPlanManagerScreen(
                contentPadding = contentPadding,
                plans = medicationPlans,
                doseRecords = doseRecords,
                profile = userProfile,
                onSave = onSaveMedication,
                onArchive = onArchiveMedication,
                onDelete = onDeleteArchivedPlan,
                onOpenStgPage = { pageNumber ->
                    pendingStgPageNumber = pageNumber
                    selectedSectionName = AppSection.STG.name
                }
            )

            AppSection.HISTORY -> WeeklyHistoryScreen(
                contentPadding = contentPadding,
                doseRecords = doseRecords,
                medicationPlans = medicationPlans,
                onChangeDemoDoseOutcome = onChangeDemoDoseOutcome,
                onDeleteDemoDose = onUndoDemoDose
            )

            AppSection.CYCLE -> if (isFemale) {
                MenstrualTrackerScreen(
                    contentPadding = contentPadding,
                    menstrualLogs = menstrualLogs,
                    onSaveLog = onSaveMenstrualLog,
                    onDeleteLog = onDeleteMenstrualLog
                )
            } else {
                HomeOverviewScreen(
                    contentPadding = contentPadding,
                    medicationPlans = medicationPlans,
                    todayDoseRecords = todayDoseRecords,
                    allDoseRecords = doseRecords,
                    onRecordDemoDose = onRecordDemoDose,
                    onScheduleDemoSnooze = onScheduleDemoSnooze,
                    onUndoDemoDose = onUndoDemoDose,
                    onOpenMedicines = { selectedSectionName = AppSection.MEDICINES.name },
                    onOpenHistory = { selectedSectionName = AppSection.HISTORY.name }
                )
            }

            AppSection.STG -> StgLookupScreen(
                contentPadding = contentPadding,
                initialPageNumber = pendingStgPageNumber,
                onInitialPageHandled = { pendingStgPageNumber = null }
            )

            AppSection.PROFILE -> UserProfileScreen(
                contentPadding = contentPadding,
                profile = userProfile,
                onUpdateProfile = onUpdateProfile,
                appLanguage = appLanguage,
                onSelectLanguage = {
                    appLanguageName = it.name
                    onSaveAppLanguage(it)
                },
                appThemeMode = appThemeMode,
                onSelectAppThemeMode = onSelectAppThemeMode,
                isAppLockEnabled = isAppLockEnabled,
                isScreenCaptureProtectionEnabled = isScreenCaptureProtectionEnabled,
                onScreenCaptureProtectionChanged = onScreenCaptureProtectionChanged,
                canEnableAppLock = canEnableAppLock,
                onAppLockChanged = onAppLockChanged,
                onLockAppNow = onLockAppNow,
                onClearHistory = onClearDemoHistory
            )
        }
    }
    }
}

@Composable
private fun AbbyHomeTopBar(
    pendingCount: Int,
    profilePhotoUri: String = "",
    userEmail: String = "",
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val isChristmas = remember { isChristmasSeason() }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 5.dp)
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AbbyAppIcon(modifier = Modifier.size(42.dp))
            Column(
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Abby Medics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    if (isChristmas) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("🎄", style = MaterialTheme.typography.titleSmall)
                    }
                }
                Text("Better Health. Brighter Tomorrow.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(contentAlignment = Alignment.TopEnd) {
                IconButton(onClick = onOpenNotifications) {
                    Icon(Icons.Default.Notifications, contentDescription = "Today's reminders", tint = MaterialTheme.colorScheme.primary)
                }
                if (pendingCount > 0) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp, end = 7.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                }
            }
            IconButton(onClick = onOpenProfile) {
                if (profilePhotoUri.isNotBlank()) {
                    PatientInitialAvatarView(
                        email = userEmail,
                        profilePhotoUri = profilePhotoUri,
                        size = 32.dp,
                        showDefaultPersonIcon = true
                    )
                } else {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (isChristmas) {
            ChristmasGarlandHeader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
internal fun WelcomeScreen(
    onGetStarted: () -> Unit,
    appLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Abby Medics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "BETTER HEALTH · BRIGHTER TOMORROW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Your medication\njourney, made clearer.",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Keep your plan, reminders and progress together in one place.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(42.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        "UNDERSTAND     ·     REMEMBER     ·     COMPLETE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Text("Made to support your routine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
                WelcomeBenefit(Icons.Default.DateRange, "See your day", "Keep scheduled medicines and progress in view.")
                WelcomeBenefit(Icons.Default.Favorite, "Build a steady routine", "Use reminders and record what happened.")
                WelcomeBenefit(Icons.Default.Info, "Find trusted references", "Browse the STG/NEMLIT quick reference when needed.")
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose your language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = appLanguage == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = appLanguage == AppLanguage.SWAHILI,
                            onClick = { onSelectLanguage(AppLanguage.SWAHILI) },
                            label = { Text("Kiswahili") }
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Text("Get started", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Text(
                "This starts a profile on this device. It is not an online account, and contact verification will be added in a later release.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WelcomeBenefit(icon: ImageVector, title: String, description: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun DemoNotice() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Text(
            text = "Your medication records are stored locally. The STG/NEMLIT quick reference is available offline.",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

private fun localDateKey(timestampMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMillis))

internal fun formatDoseTime(timestampMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))

