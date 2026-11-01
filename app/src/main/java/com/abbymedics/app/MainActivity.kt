package com.abbymedics.app

import android.app.KeyguardManager
import android.content.Intent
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
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import androidx.compose.material3.Text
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private enum class AppSection(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    MEDICINES("Medicines", Icons.AutoMirrored.Filled.List),
    HISTORY("History", Icons.Default.DateRange),
    CYCLE("Cycle", Icons.Default.Favorite),
    STG("STG", Icons.Default.Info),
    PROFILE("Profile", Icons.Default.Person)
}

class MainActivity : FragmentActivity() {
    private val database by lazy { AbbyMedicsDatabase.getInstance(applicationContext) }
    private val doseRepository by lazy { DoseRecordRepository(database.doseRecordDao()) }

    private var appLockEnabled by mutableStateOf(false)
    private var screenCaptureProtectionEnabled by mutableStateOf(false)
    private var isAppAuthenticated by mutableStateOf(true)
    private var phoneSecurityAvailable by mutableStateOf(false)
    private var authenticationInProgress = false
    private var authenticationMessage by mutableStateOf<String?>(null)
    private lateinit var credentialResultLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                    isAppearanceLightStatusBars = !useDarkTheme
                    isAppearanceLightNavigationBars = !useDarkTheme
                }
            }

            AbbyMedicsTheme(darkTheme = useDarkTheme) {
                var userProfile by remember { mutableStateOf(UserProfilePreferences.load(applicationContext)) }
                var hasCompletedWelcome by rememberSaveable { mutableStateOf(initialHasStarted) }
                var selectedLanguageName by rememberSaveable { mutableStateOf(initialAppLanguage.name) }
                val selectedWelcomeLanguage = runCatching { AppLanguage.valueOf(selectedLanguageName) }
                    .getOrDefault(AppLanguage.ENGLISH)

                if (!hasCompletedWelcome) {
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
        listOf(AppSection.HOME, AppSection.MEDICINES, AppSection.HISTORY, AppSection.CYCLE, AppSection.STG)
    } else {
        listOf(AppSection.HOME, AppSection.MEDICINES, AppSection.HISTORY, AppSection.STG)
    }
    val useBrandedTopBar = selectedSection in setOf(
        AppSection.HOME,
        AppSection.MEDICINES,
        AppSection.HISTORY,
        AppSection.STG
    )

    CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
    @OptIn(ExperimentalMaterial3Api::class)
    Scaffold(
        topBar = {
            if (useBrandedTopBar) {
                AbbyHomeTopBar(
                    pendingCount = homeReminderCount,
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
        },
        bottomBar = {
            NavigationBar {
                bottomNavSections.forEach { section ->
                    NavigationBarItem(
                        selected = selectedSection == section,
                        onClick = { selectedSectionName = section.name },
                        icon = { Icon(imageVector = section.icon, contentDescription = section.label) },
                        label = { Text(section.label, style = MaterialTheme.typography.labelSmall) }
                    )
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

            AppSection.MEDICINES -> MedicationPlanManagerScreen(
                contentPadding = contentPadding,
                plans = medicationPlans,
                doseRecords = doseRecords,
                onSave = onSaveMedication,
                onArchive = onArchiveMedication,
                onDelete = onDeleteArchivedPlan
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

            AppSection.STG -> StgLookupScreen(contentPadding = contentPadding)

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
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppPngAsset("logo.png", "Abby Medics logo", Modifier.size(44.dp))
        Column(
            modifier = Modifier.weight(1f).padding(start = 8.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text("Abby Medics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = MaterialTheme.colorScheme.primary)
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
            .navigationBarsPadding(),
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

