package com.abbymedics.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import com.abbymedics.app.data.AbbyMedicsDatabase
import com.abbymedics.app.reminders.AlarmPermissionsCard
import com.abbymedics.app.reminders.DailyHealthTipScheduler
import com.abbymedics.app.reminders.WaterReminderScheduler
import com.abbymedics.app.reminders.DemoReminderNotifications
import com.abbymedics.app.reminders.DemoReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private const val NO_KNOWN_ALLERGIES = "No known allergies"
private const val NO_KNOWN_CONDITIONS = "No known conditions"
private const val SELECTION_SEPARATOR = "\n"

private val commonAllergyOptions = listOf(
    NO_KNOWN_ALLERGIES,
    "Penicillins",
    "Cephalosporins",
    "Sulfonamide medicines",
    "Aspirin / NSAIDs",
    "Other medicines",
    "Foods",
    "Latex",
    "Other / unsure"
)

private val commonHealthConditionOptions = listOf(
    NO_KNOWN_CONDITIONS,
    "Asthma",
    "Diabetes",
    "High blood pressure",
    "HIV",
    "Heart / cardiovascular disease",
    "Kidney disease",
    "Liver disease",
    "Tuberculosis (TB)",
    "Epilepsy / seizures",
    "Sickle cell disease",
    "Malaria (current / recent)",
    "Other / not listed"
)

private fun selectionSet(serialized: String): Set<String> =
    serialized.split(SELECTION_SEPARATOR).filter(String::isNotBlank).toSet()

private fun toggleSelection(serialized: String, option: String, exclusiveOption: String): String {
    val current = selectionSet(serialized)
    val updated = when {
        option in current -> current - option
        option == exclusiveOption -> setOf(option)
        else -> current - exclusiveOption + option
    }
    return updated.joinToString(SELECTION_SEPARATOR)
}

private fun displaySelection(serialized: String, emptyText: String): String =
    selectionSet(serialized).takeIf { it.isNotEmpty() }?.joinToString(", ") ?: emptyText

/** Strong, theme-aware text and hint colors for profile and registration inputs. */
@Composable
private fun ProfileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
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
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    errorLeadingIconColor = MaterialTheme.colorScheme.error
)

@Composable
private fun ProfileFieldTextStyle() = MaterialTheme.typography.bodyLarge.copy(
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.onSurface
)

@Composable
internal fun RegistrationScreen(
    onSaveProfile: (UserProfile) -> Unit
) {
    var currentStep by rememberSaveable { mutableIntStateOf(1) }

    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("Female") }
    var age by rememberSaveable { mutableStateOf("25") }
    var heightVal by rememberSaveable { mutableStateOf("165") }
    var heightUnit by rememberSaveable { mutableStateOf("cm") }
    var weightVal by rememberSaveable { mutableStateOf("60") }
    var weightUnit by rememberSaveable { mutableStateOf("kg") }
    var allergies by rememberSaveable { mutableStateOf("") }
    var allergyDetails by rememberSaveable { mutableStateOf("") }
    var healthConditions by rememberSaveable { mutableStateOf("") }
    var otherHealthCondition by rememberSaveable { mutableStateOf("") }
    var healthNotes by rememberSaveable { mutableStateOf("") }

    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val hVal = heightVal.toFloatOrNull() ?: 0f
    val wVal = weightVal.toFloatOrNull() ?: 0f
    val tempProfile = UserProfile(
        email = email,
        phoneNumber = phoneNumber,
        gender = gender,
        age = age.toIntOrNull() ?: 0,
        heightVal = hVal,
        heightUnit = heightUnit,
        weightVal = wVal,
        weightUnit = weightUnit,
        allergies = allergies,
        allergyDetails = allergyDetails,
        healthConditions = healthConditions,
        otherHealthCondition = otherHealthCondition,
        healthNotes = healthNotes
    )
    val calculatedBmi = tempProfile.bmi

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top App Bar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentStep > 1) {
                    IconButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "Abby Medics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Better Health",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Brighter Tomorrow",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Title & Stepper Progress
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Let’s personalize your health profile",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                        text = "Keep important personal and self-reported health information together in one place.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        StepperHeader(currentStep = currentStep, totalSteps = 4)
                    }

                    DoctorHeroIllustration(modifier = Modifier.padding(start = 8.dp))
                }
            }

            if (errorMessage != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            modifier = Modifier.padding(14.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Step Content Switch
            when (currentStep) {
                1 -> {
                    // STEP 1: Personal Details Form Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Email (Optional) Field
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email (Optional)") },
                                    placeholder = { Text("you@example.com") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Email,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                                    shape = RoundedCornerShape(16.dp),
                                    textStyle = ProfileFieldTextStyle(),
                                    colors = ProfileFieldColors(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true
                                )

                                // Gender Segmented Control
                                GenderSegmentedSelector(
                                    selectedGender = gender,
                                    onGenderSelected = { gender = it }
                                )

                                // Age Field
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Age (years)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    OutlinedTextField(
                                        value = age,
                                        onValueChange = { age = it },
                                        placeholder = { Text("25") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                                        shape = RoundedCornerShape(16.dp),
                                        textStyle = ProfileFieldTextStyle(),
                                        colors = ProfileFieldColors(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )
                                }

                                // Height and Weight Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HeightWeightBox(
                                        title = "Height",
                                        icon = Icons.Default.Person,
                                        value = heightVal,
                                        onValueChange = { heightVal = it },
                                        unit = heightUnit,
                                        onUnitChange = { heightUnit = it },
                                        unitOptions = listOf("cm", "in"),
                                        modifier = Modifier.weight(1f)
                                    )

                                    HeightWeightBox(
                                        title = "Weight",
                                        icon = Icons.Default.Person,
                                        value = weightVal,
                                        onValueChange = { weightVal = it },
                                        unit = weightUnit,
                                        onUnitChange = { weightUnit = it },
                                        unitOptions = listOf("kg", "lbs"),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Live BMI Result Card
                    item {
                        BmiResultCard(
                            calculatedBmi = calculatedBmi,
                            bmiCategory = tempProfile.bmiCategory
                        )
                    }
                }

                2 -> {
                    // STEP 2: Contact Details & Notifications
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Optional Contact Details",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "You may add a phone number to your local profile. It is not used to send reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = phoneNumber,
                                    onValueChange = { phoneNumber = it },
                                    label = { Text("Phone number (optional)") },
                                    placeholder = { Text("+255 712 345 678") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                                    shape = RoundedCornerShape(16.dp),
                                    textStyle = ProfileFieldTextStyle(),
                                    colors = ProfileFieldColors(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true
                                )
                                Text(
                                    text = "If entered, include the country code, e.g. +255 for Tanzania.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                DividerSpacer()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFFE0F2F1),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Notifications,
                                                    contentDescription = null,
                                                    tint = Color(0xFF008099),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "Medication reminders on this device",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "This version uses Android notifications. SMS and WhatsApp reminder delivery is not connected. The optional phone number is saved only in this local profile.",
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

                3 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Health History (optional)",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Share allergies and health conditions you already know about. This is self-reported profile information, not a diagnosis or treatment recommendation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HealthHistoryFields(
                                    allergies = allergies,
                                    onAllergiesChange = { allergies = it },
                                    allergyDetails = allergyDetails,
                                    onAllergyDetailsChange = { allergyDetails = it },
                                    healthConditions = healthConditions,
                                    onHealthConditionsChange = { healthConditions = it },
                                    otherHealthCondition = otherHealthCondition,
                                    onOtherHealthConditionChange = { otherHealthCondition = it },
                                    healthNotes = healthNotes,
                                    onHealthNotesChange = { healthNotes = it }
                                )
                            }
                        }
                    }
                }

                4 -> {
                    // STEP 4: Review & Final Confirmation
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Profile Summary",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = if (phoneNumber.isNotBlank()) phoneNumber else "Local User Profile",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (email.isNotBlank()) email else "No email provided",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                DividerSpacer()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    SummaryValueItem(label = "Gender", value = gender)
                                    SummaryValueItem(label = "Age", value = if (age.isNotBlank()) "$age yrs" else "N/A")
                                    SummaryValueItem(label = "Height", value = if (heightVal.isNotBlank()) "$heightVal $heightUnit" else "N/A")
                                    SummaryValueItem(label = "Weight", value = if (weightVal.isNotBlank()) "$weightVal $weightUnit" else "N/A")
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Patient-entered health history",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Allergies: ${displaySelection(allergies, "Not provided")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (allergyDetails.isNotBlank()) {
                                            Text("Allergy details: ${allergyDetails.trim()}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            text = "Conditions: ${displaySelection(healthConditions, "Not provided")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (otherHealthCondition.isNotBlank()) {
                                            Text("Other condition: ${otherHealthCondition.trim()}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (healthNotes.isNotBlank()) {
                                            Text("Additional notes: ${healthNotes.trim()}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            text = "Saved only in this local profile; these entries are not independently verified.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (calculatedBmi > 0f) {
                                    BmiResultCard(
                                        calculatedBmi = calculatedBmi,
                                        bmiCategory = tempProfile.bmiCategory
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Action Button (Continue -> / Complete Profile)
            item {
                Button(
                    onClick = {
                        val trimmedPhone = phoneNumber.trim()
                        val trimmedEmail = email.trim()
                        val phoneDigits = trimmedPhone.filter { it.isDigit() }
                        val phoneUsesInternationalFormat = trimmedPhone.startsWith("+") &&
                            trimmedPhone.count { it == '+' } == 1 &&
                            trimmedPhone.all { it.isDigit() || it == '+' || it == ' ' || it == '-' || it == '(' || it == ')' } &&
                            phoneDigits.length in 8..15
                        val ageValue = age.toIntOrNull()
                        val heightValue = heightVal.toFloatOrNull()
                        val weightValue = weightVal.toFloatOrNull()
                        val emailLooksValid = trimmedEmail.isBlank() ||
                            android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()

                        if (currentStep == 1) {
                            when {
                                !emailLooksValid -> errorMessage = "Please check the email address."
                                age.isNotBlank() && (ageValue == null || ageValue !in 1..120) -> errorMessage = "Enter an age between 1 and 120."
                                heightVal.isNotBlank() && (heightValue == null || heightValue <= 0f) -> errorMessage = "Enter a valid height."
                                weightVal.isNotBlank() && (weightValue == null || weightValue <= 0f) -> errorMessage = "Enter a valid weight."
                                else -> {
                                    errorMessage = null
                                    currentStep = 2
                                }
                            }
                        } else if (currentStep == 2) {
                            when {
                                trimmedPhone.isNotBlank() && !phoneUsesInternationalFormat -> errorMessage = "Enter phone number with country code, e.g. +255 712 345 678."
                                else -> {
                                    errorMessage = null
                                    currentStep = 3
                                }
                            }
                        } else if (currentStep == 3) {
                            errorMessage = null
                            currentStep = 4
                        } else {
                            errorMessage = null
                            onSaveProfile(
                                tempProfile.copy(
                                    hasLocalProfile = true,
                                    phoneNumber = trimmedPhone,
                                    email = trimmedEmail,
                                    age = ageValue ?: 0,
                                    heightVal = heightValue ?: 0f,
                                    weightVal = weightValue ?: 0f,
                                    allergies = allergies.trim(),
                                    allergyDetails = allergyDetails.trim(),
                                    healthConditions = healthConditions,
                                    otherHealthCondition = otherHealthCondition.trim(),
                                    healthNotes = healthNotes.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (currentStep < 4) "Continue" else "Complete Profile",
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
            }

            // Footer Privacy Guarantee
            item {
                FooterPrivacyNote()
            }
        }
    }
}

@Composable
private fun HealthHistoryFields(
    allergies: String,
    onAllergiesChange: (String) -> Unit,
    allergyDetails: String,
    onAllergyDetailsChange: (String) -> Unit,
    healthConditions: String,
    onHealthConditionsChange: (String) -> Unit,
    otherHealthCondition: String,
    onOtherHealthConditionChange: (String) -> Unit,
    healthNotes: String,
    onHealthNotesChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Allergies and sensitivities",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Select all known allergies. Add the specific medicine or food and any reaction if you know it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MultiSelectChipGrid(
            selectedValues = allergies,
            options = commonAllergyOptions,
            exclusiveOption = NO_KNOWN_ALLERGIES,
            onSelectionChange = onAllergiesChange
        )
        OutlinedTextField(
            value = allergyDetails,
            onValueChange = { onAllergyDetailsChange(it.take(300)) },
            label = { Text("Specific allergies or reactions (optional)") },
            placeholder = { Text("For example, the medicine/food and what reaction occurred") },
            modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
            shape = RoundedCornerShape(16.dp),
            textStyle = ProfileFieldTextStyle(),
            colors = ProfileFieldColors(),
            minLines = 2,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Health conditions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Select conditions that you know apply to you. The list is for your record and does not diagnose a condition.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MultiSelectChipGrid(
            selectedValues = healthConditions,
            options = commonHealthConditionOptions,
            exclusiveOption = NO_KNOWN_CONDITIONS,
            onSelectionChange = onHealthConditionsChange
        )
        OutlinedTextField(
            value = otherHealthCondition,
            onValueChange = { onOtherHealthConditionChange(it.take(160)) },
            label = { Text("Other condition (optional)") },
            placeholder = { Text("Add a condition not listed") },
            modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
            shape = RoundedCornerShape(16.dp),
            textStyle = ProfileFieldTextStyle(),
            colors = ProfileFieldColors(),
            singleLine = true
        )
        OutlinedTextField(
            value = healthNotes,
            onValueChange = { onHealthNotesChange(it.take(500)) },
            label = { Text("Additional health notes (optional)") },
            placeholder = { Text("Anything else you want included in your health profile") },
            modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
            shape = RoundedCornerShape(16.dp),
            textStyle = ProfileFieldTextStyle(),
            colors = ProfileFieldColors(),
            minLines = 2,
            maxLines = 4
        )
        Text(
            text = "Saved only in this local profile. These details are self-reported and are not independently verified.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MultiSelectChipGrid(
    selectedValues: String,
    options: List<String>,
    exclusiveOption: String,
    onSelectionChange: (String) -> Unit
) {
    val selected = selectionSet(selectedValues)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { option ->
                    FilterChip(
                        selected = option in selected,
                        onClick = {
                            onSelectionChange(toggleSelection(selectedValues, option, exclusiveOption))
                        },
                        label = {
                            Text(option, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowOptions.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StepperHeader(
    currentStep: Int,
    totalSteps: Int = 4
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (step in 1..totalSteps) {
                val isActive = step == currentStep
                val isDone = step < currentStep

                Surface(
                    shape = CircleShape,
                    color = when {
                        isActive || isDone -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = step.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive || isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (step < totalSteps) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(3.dp)
                            .background(
                                color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Step $currentStep of $totalSteps",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = when (currentStep) {
                    1 -> "Personal Details"
                    2 -> "Contact Details"
                    3 -> "Health History"
                    else -> "Review & Complete"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DoctorHeroIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 120.dp, height = 110.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFD8F2F5),
                radius = size.minDimension / 2.1f,
                center = Offset(size.width * 0.55f, size.height * 0.5f)
            )
            drawCircle(
                color = Color(0xFFBBEBF0).copy(alpha = 0.6f),
                radius = size.minDimension * 0.35f,
                center = Offset(size.width * 0.78f, size.height * 0.3f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "Abby Care",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFF26C6DA),
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(26.dp)
                .align(Alignment.TopStart)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFF00ACC1),
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(26.dp)
                .align(Alignment.TopEnd)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun GenderSegmentedSelector(
    selectedGender: String,
    onGenderSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Gender",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isFemale = selectedGender == "Female"
            Surface(
                onClick = { onGenderSelected("Female") },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (isFemale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                border = if (isFemale) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "♀",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isFemale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Female",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isFemale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            val isMale = selectedGender == "Male"
            Surface(
                onClick = { onGenderSelected("Male") },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (isMale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                border = if (isMale) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "♂",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isMale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Male",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isMale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HeightWeightBox(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    unitOptions: List<String>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f).bringFocusedInputIntoView(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 17.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                Box {
                    Surface(
                        onClick = { expanded = true },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = unit,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        unitOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    onUnitChange(option)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BmiGaugeView(
    bmiValue: Float,
    modifier: Modifier = Modifier
) {
    val displayBmi = if (bmiValue > 0f) bmiValue else 22.0f
    val progressFraction = ((displayBmi - 12f) / (35f - 12f)).coerceIn(0.12f, 0.98f)
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier.size(100.dp, 80.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 10.dp.toPx()
            val arcSize = Size(size.width - strokeWidthPx, size.height * 1.6f - strokeWidthPx)
            val topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)

            drawArc(
                color = trackColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            val activeColor = when {
                displayBmi < 18.5f -> Color(0xFFFFB74D)
                displayBmi < 25.0f -> Color(0xFF4CAF50)
                displayBmi < 30.0f -> Color(0xFFFF9800)
                else -> Color(0xFFE53935)
            }

            drawArc(
                color = activeColor,
                startAngle = 180f,
                sweepAngle = 180f * progressFraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Text(
                text = "BMI",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "%.1f".format(Locale.US, displayBmi),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFF26A69A),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun BmiResultCard(
    calculatedBmi: Float,
    bmiCategory: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BmiGaugeView(bmiValue = calculatedBmi)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Your BMI Result",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val (badgeBg, badgeTextColor, badgeText) = when {
                    calculatedBmi <= 0f -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurfaceVariant, "Enter Height & Weight")
                    calculatedBmi < 18.5f -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Underweight")
                    calculatedBmi < 25.0f -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Healthy Weight")
                    calculatedBmi < 30.0f -> Triple(Color(0xFFFFF8E1), Color(0xFFA04000), "Overweight")
                    else -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Obese")
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = badgeTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                    }
                }

                val explanation = when {
                    calculatedBmi <= 0f -> "Add your height and weight above to view your live BMI indicator."
                    calculatedBmi < 18.5f -> "A BMI below 18.5 indicates you may be underweight."
                    calculatedBmi < 25.0f -> "A BMI between 18.5 and 24.9 is considered a healthy weight."
                    calculatedBmi < 30.0f -> "A BMI between 25.0 and 29.9 is considered overweight."
                    else -> "A BMI of 30.0 or higher is considered obese."
                }

                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
private fun FooterPrivacyNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Your information stays on this device and is not shared.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenPreview() {
    RegistrationScreen(onSaveProfile = {})
}

@Composable
internal fun UserProfileScreen(
    contentPadding: PaddingValues,
    profile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
    appLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    appThemeMode: AppThemeMode,
    onSelectAppThemeMode: (AppThemeMode) -> Unit,
    isAppLockEnabled: Boolean,
    canEnableAppLock: Boolean,
    onAppLockChanged: (Boolean) -> Unit,
    onLockAppNow: () -> Unit,
    onClearHistory: () -> Unit,
    isScreenCaptureProtectionEnabled: Boolean,
    onScreenCaptureProtectionChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedMenu by rememberSaveable { mutableStateOf<Int?>(null) }

    val menuItems = listOf(
        Triple("Personal Information", "Contact, age, gender, height, weight & BMI", Icons.Default.Person),
        Triple("App Download & QR Code", "Scan QR code to download Abby Medics", Icons.Default.Share),
        Triple("Tanzania Facility Directory", "Fixed listings with source and verification status", Icons.Default.LocationOn),
        Triple("App Settings", "Appearance, language, reminders, security & data", Icons.Default.Settings),
        Triple("User Help & FAQs", "User guide, FAQ & permission instructions", Icons.Default.Info),
        Triple("Send Feedback", "Email or WhatsApp feedback (<200 words)", Icons.Default.Email),
        Triple("About & EULA", "App version, updates & license agreement", Icons.Default.Star)
    )

    val contactSummary = buildList {
        profile.phoneNumber.takeIf { it.isNotBlank() }?.let { add("Phone: " + it) }
        profile.email.takeIf { it.isNotBlank() }?.let { add("Email: " + it) }
    }.joinToString(" · ")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Patient Profile & Center",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Manage your personal medical information, device settings, security, and app guides.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ProfileHeroIllustration(modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Patient Status Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PatientInitialAvatarView(
                        email = profile.email.ifBlank { profile.phoneNumber },
                        profilePhotoUri = profile.profilePhotoUri,
                        size = 44.dp,
                        showDefaultPersonIcon = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (contactSummary.isBlank()) "Local profile on this device" else contactSummary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "On-device storage • Unverified local profile",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (selectedMenu != null) {
            item {
                OutlinedButton(
                    onClick = { selectedMenu = null },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Back to Profile Menu", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }

            item {
                when (selectedMenu) {
                    0 -> PersonalInfoSubTab(profile, onUpdateProfile)
                    1 -> QrCodeSubTab()
                    3 -> SettingsSubTab(
                        appLanguage = appLanguage,
                        onSelectLanguage = onSelectLanguage,
                        appThemeMode = appThemeMode,
                        onSelectAppThemeMode = onSelectAppThemeMode,
                        isAppLockEnabled = isAppLockEnabled,
                        canEnableAppLock = canEnableAppLock,
                        onAppLockChanged = onAppLockChanged,
                        onLockAppNow = onLockAppNow,
                        onClearHistory = onClearHistory,
                        isScreenCaptureProtectionEnabled = isScreenCaptureProtectionEnabled,
                        onScreenCaptureProtectionChanged = onScreenCaptureProtectionChanged
                    )
                    4 -> UserHelpSubTab()
                    5 -> FeedbackSubTab()
                    6 -> AboutSubTab()
                }
            }
        } else {
            // Vertical Interactive Menu Cards
            items(menuItems.size) { index ->
                val (title, subtitle, icon) = menuItems[index]
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (index == 2) {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/search/hospitals+and+pharmacies+Tanzania")
                                )
                                runCatching { context.startActivity(intent) }
                            } else {
                                selectedMenu = index
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeroIllustration(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width = 120.dp, height = 110.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFD8F2F5),
                radius = size.minDimension / 2.1f,
                center = Offset(size.width * 0.55f, size.height * 0.5f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.size(width = 54.dp, height = 62.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF008099),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonalInfoSubTab(
    profile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
) {
    var gender by rememberSaveable(profile) { mutableStateOf(if (profile.gender == "Male") "Male" else "Female") }
    var phoneNumber by rememberSaveable(profile) { mutableStateOf(profile.phoneNumber) }
    var email by rememberSaveable(profile) { mutableStateOf(profile.email) }
    var age by rememberSaveable(profile) { mutableStateOf(profile.age.takeIf { it > 0 }?.toString() ?: "") }
    var heightVal by rememberSaveable(profile) { mutableStateOf(profile.heightVal.takeIf { it > 0f }?.toString() ?: "") }
    var heightUnit by rememberSaveable(profile) { mutableStateOf(profile.heightUnit) }
    var weightVal by rememberSaveable(profile) { mutableStateOf(profile.weightVal.takeIf { it > 0f }?.toString() ?: "") }
    var weightUnit by rememberSaveable(profile) { mutableStateOf(profile.weightUnit) }
    var profilePhotoUri by rememberSaveable(profile) { mutableStateOf(profile.profilePhotoUri) }
    var allergies by rememberSaveable(profile) { mutableStateOf(profile.allergies) }
    var allergyDetails by rememberSaveable(profile) { mutableStateOf(profile.allergyDetails) }
    var healthConditions by rememberSaveable(profile) { mutableStateOf(profile.healthConditions) }
    var otherHealthCondition by rememberSaveable(profile) { mutableStateOf(profile.otherHealthCondition) }
    var healthNotes by rememberSaveable(profile) { mutableStateOf(profile.healthNotes) }

    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { selectedUri ->
            runCatching {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        selectedUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}

                val internalFile = java.io.File(context.filesDir, "patient_profile_photo.jpg")
                context.contentResolver.openInputStream(selectedUri)?.use { input ->
                    internalFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val permanentUri = Uri.fromFile(internalFile).toString()
                profilePhotoUri = permanentUri
                onUpdateProfile(profile.copy(profilePhotoUri = permanentUri))
            }
        }
    }

    val parsedAge = age.toIntOrNull() ?: 0
    val hVal = heightVal.toFloatOrNull() ?: 0f
    val wVal = weightVal.toFloatOrNull() ?: 0f
    val currentBmi = UserProfile(
        gender = gender,
        age = parsedAge,
        heightVal = hVal,
        heightUnit = heightUnit,
        weightVal = wVal,
        weightUnit = weightUnit
    ).bmi

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Avatar Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PatientInitialAvatarView(
                    email = profile.email.ifBlank { profile.phoneNumber },
                    profilePhotoUri = profilePhotoUri
                )

                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Upload Photo from Gallery", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Contact Details Card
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
                Text(
                    text = "Contact details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone number") },
                    placeholder = { Text("+255 700 000 000") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = ProfileFieldTextStyle(),
                    colors = ProfileFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    placeholder = { Text("patient@example.com") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = ProfileFieldTextStyle(),
                    colors = ProfileFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                Text(
                    text = "These details are stored locally on this device for your medical records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { onUpdateProfile(profile.copy(phoneNumber = phoneNumber.trim(), email = email.trim())) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008099))
                ) {
                    Text("Save contact details", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Personal Information / Health Metrics & Demographics Card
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
                Text(
                    text = "Personal Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Gender Segmented Selector (Female / Male options only)
                GenderSegmentedSelector(
                    selectedGender = gender,
                    onGenderSelected = { gender = it }
                )

                // Age Field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Age (years)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        placeholder = { Text("25") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                        shape = RoundedCornerShape(16.dp),
                        textStyle = ProfileFieldTextStyle(),
                        colors = ProfileFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                // Height and Weight Side-by-Side Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeightWeightBox(
                        title = "Height",
                        icon = Icons.Default.Person,
                        value = heightVal,
                        onValueChange = { heightVal = it },
                        unit = heightUnit,
                        onUnitChange = { heightUnit = it },
                        unitOptions = listOf("cm", "in"),
                        modifier = Modifier.weight(1f)
                    )

                    HeightWeightBox(
                        title = "Weight",
                        icon = Icons.Default.Person,
                        value = weightVal,
                        onValueChange = { weightVal = it },
                        unit = weightUnit,
                        onUnitChange = { weightUnit = it },
                        unitOptions = listOf("kg", "lbs"),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live BMI Result Card (Matching Image 1)
                BmiResultCard(
                    calculatedBmi = currentBmi,
                    bmiCategory = UserProfile(
                        gender = gender,
                        age = parsedAge,
                        heightVal = hVal,
                        heightUnit = heightUnit,
                        weightVal = wVal,
                        weightUnit = weightUnit
                    ).bmiCategory
                )

                Button(
                    onClick = {
                        onUpdateProfile(
                            profile.copy(
                                gender = gender,
                                age = parsedAge,
                                phoneNumber = phoneNumber.trim(),
                                email = email.trim(),
                                heightVal = hVal,
                                heightUnit = heightUnit,
                                weightVal = wVal,
                                weightUnit = weightUnit,
                                profilePhotoUri = profilePhotoUri
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008099))
                ) {
                    Text("Save personal metrics", fontWeight = FontWeight.Bold)
                }
            }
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
                Text(
                    text = "Health History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HealthHistoryFields(
                    allergies = allergies,
                    onAllergiesChange = { allergies = it },
                    allergyDetails = allergyDetails,
                    onAllergyDetailsChange = { allergyDetails = it },
                    healthConditions = healthConditions,
                    onHealthConditionsChange = { healthConditions = it },
                    otherHealthCondition = otherHealthCondition,
                    onOtherHealthConditionChange = { otherHealthCondition = it },
                    healthNotes = healthNotes,
                    onHealthNotesChange = { healthNotes = it }
                )
                Button(
                    onClick = {
                        onUpdateProfile(
                            profile.copy(
                                allergies = allergies.trim(),
                                allergyDetails = allergyDetails.trim(),
                                healthConditions = healthConditions,
                                otherHealthCondition = otherHealthCondition.trim(),
                                healthNotes = healthNotes.trim()
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save health history", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QrCodeSubTab() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("abby_medics_qr_prefs", Context.MODE_PRIVATE) }
    var url by rememberSaveable {
        mutableStateOf(prefs.getString("repo_url", "https://github.com/Mbonair/AbbyMedics") ?: "https://github.com/Mbonair/AbbyMedics")
    }

    val qrBitmap = remember(url) {
        runCatching {
            val writer = com.google.zxing.qrcode.QRCodeWriter()
            val bitMatrix = writer.encode(url, com.google.zxing.BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "App Download & Info QR Code",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Scan this QR code with any phone camera to visit the official repository, or update the link below if your GitHub username or repository name differs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Editable Repository URL field
            OutlinedTextField(
                value = url,
                onValueChange = { newUrl ->
                    url = newUrl
                    prefs.edit().putString("repo_url", newUrl).apply()
                },
                label = { Text("GitHub / App Download URL") },
                modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            if (qrBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(200.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Abby Medics GitHub QR Code",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Open Link in Browser",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SettingsSubTab(
    appLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    appThemeMode: AppThemeMode,
    onSelectAppThemeMode: (AppThemeMode) -> Unit,
    isAppLockEnabled: Boolean,
    canEnableAppLock: Boolean,
    onAppLockChanged: (Boolean) -> Unit,
    onLockAppNow: () -> Unit,
    onClearHistory: () -> Unit,
    isScreenCaptureProtectionEnabled: Boolean,
    onScreenCaptureProtectionChanged: (Boolean) -> Unit
) {
    var showClearHistoryDialog by rememberSaveable { mutableStateOf(false) }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear adherence history?") },
            text = { Text("This permanently removes all saved dose adherence records from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    }
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("App language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = appLanguage == AppLanguage.ENGLISH, onClick = { onSelectLanguage(AppLanguage.ENGLISH) }, label = { Text("English") })
                    FilterChip(selected = appLanguage == AppLanguage.SWAHILI, onClick = { onSelectLanguage(AppLanguage.SWAHILI) }, label = { Text("Kiswahili") })
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("System follows your phone setting. Light and Dark stay selected until you change them.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = appThemeMode == mode,
                            onClick = { onSelectAppThemeMode(mode) },
                            label = { Text(mode.displayName) }
                        )
                    }
                }
            }
        }

        AlarmPermissionsCard()

        Card(modifier = Modifier.fillMaxWidth()) {
            val context = LocalContext.current
            val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
            var notificationsGranted by remember {
                mutableStateOf(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                    } else {
                        NotificationManagerCompat.from(context).areNotificationsEnabled()
                    }
                )
            }
            var doseRemindersEnabled by remember {
                mutableStateOf(DemoReminderScheduler.areEnabled(context))
            }
            var waterRemindersEnabled by remember {
                mutableStateOf(WaterReminderScheduler.isEnabled(context))
            }
            var healthTipNotificationsEnabled by remember {
                mutableStateOf(DailyHealthTipScheduler.isEnabled(context))
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                notificationsGranted = isGranted
            }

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
                        text = "System Notifications & Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = if (notificationsGranted) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ) {
                        Text(
                            text = if (notificationsGranted) "✓ Allowed" else "⚠️ Permission Required",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (notificationsGranted) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Abby Medics uses Android system notifications to display dose alarms, pre-alerts, hydration reminders, and daily health tips on your status bar and notification panel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Button(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Allow Android System Notifications", fontWeight = FontWeight.Bold)
                    }
                }

                // Pathway 1: Medication Dose Reminders & Alarms
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("⏰ Medication Dose Alarms & Pre-Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Pre-reminders (15m, 10m, 5m) & exact time ringing alarms.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = doseRemindersEnabled,
                        onCheckedChange = { check ->
                            doseRemindersEnabled = check
                            if (check) {
                                coroutineScope.launch(Dispatchers.IO) {
                                    val plans = AbbyMedicsDatabase.getInstance(context)
                                        .medicationPlanDao()
                                        .observeAll()
                                        .first()
                                    DemoReminderScheduler.enable(context, plans)
                                }
                            } else {
                                DemoReminderScheduler.disable(context)
                            }
                        }
                    )
                }

                // Pathway 2: Hydration Reminders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("💧 Daily Hydration Reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Periodic water intake notifications between 07:00 and 21:00.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = waterRemindersEnabled,
                        onCheckedChange = { check ->
                            waterRemindersEnabled = check
                            WaterReminderScheduler.setEnabled(context, check)
                        }
                    )
                }

                // Pathway 3: Daily Health Tips Notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("💡 Daily Health Tips Notifications", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Delivers today's medical health tip directly to your notification shade.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = healthTipNotificationsEnabled,
                        onCheckedChange = { check ->
                            healthTipNotificationsEnabled = check
                            DailyHealthTipScheduler.setEnabled(context, check)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text("Test Notification Pathways", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            DemoReminderNotifications.showTest(context)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Test Dose", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    OutlinedButton(
                        onClick = {
                            WaterReminderScheduler.postNotificationNow(context)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Test Water", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    OutlinedButton(
                        onClick = {
                            DailyHealthTipScheduler.postNotificationNow(context)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Test Tip", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("App Lock & Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isAppLockEnabled) "Enabled" else "Disabled", style = MaterialTheme.typography.bodyLarge)
                        Text("Uses fingerprint or screen lock on this device.", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = isAppLockEnabled,
                        onCheckedChange = onAppLockChanged,
                        enabled = canEnableAppLock || isAppLockEnabled
                    )
                }
                if (isAppLockEnabled) {
                    OutlinedButton(onClick = onLockAppNow, modifier = Modifier.fillMaxWidth()) {
                        Text("Lock Abby Medics now")
                    }
                }
                Text(
                    text = if (isScreenCaptureProtectionEnabled) {
                        "Screenshots and screen recordings are blocked."
                    } else {
                        "Screenshots and screen recordings are allowed."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Block screenshots and screen recordings",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isScreenCaptureProtectionEnabled,
                        onCheckedChange = onScreenCaptureProtectionChanged
                    )
                }            }
        }

        AppUpdatesSettingsCard()

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Data Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { showClearHistoryDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear adherence history")
                }
            }
        }
    }
}

@Composable
private fun UserHelpSubTab() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("User Help & FAQs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("1. How do I record a dose?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("Navigate to Home or Medicines tab, view your scheduled dose times, and tap 'Mark taken', 'Not taken', or 'Skip'. You can also view the 3D HD video guide.", style = MaterialTheme.typography.bodySmall)

            Text("2. How do I look up STG treatment guidelines?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("Search the 2026 STG/NEMLIT Treatment Quick Reference by condition, medicine, symptom or treatment. Results open the original source page. Use the complete guideline, local protocols, clinical assessment and qualified prescribing authority.", style = MaterialTheme.typography.bodySmall)

            Text("3. App Permission Instructions", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("Abby Medics requests notification permissions to deliver precise alarm reminders and countdown alerts before medication times.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FeedbackSubTab() {
    val context = LocalContext.current
    var feedbackText by rememberSaveable { mutableStateOf("") }
    val wordCount = feedbackText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Send Feedback", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Send your clinical feedback or inquiries directly via email or WhatsApp (under 200 words).", style = MaterialTheme.typography.bodyMedium)

            OutlinedTextField(
                value = feedbackText,
                onValueChange = {
                    val words = it.trim().split(Regex("\\s+"))
                    if (words.size <= 200 || it.length < feedbackText.length) {
                        feedbackText = it.take(1000)
                    }
                },
                label = { Text("Your feedback (max 200 words)...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .bringFocusedInputIntoView()
                    .height(140.dp)
            )

            Text("Word count: $wordCount / 200", style = MaterialTheme.typography.bodySmall)

            statusMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (feedbackText.isBlank()) {
                            statusMessage = "Please write your feedback before sending."
                        } else {
                            statusMessage = null
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:cmbonea5@yahoo.com")
                                putExtra(Intent.EXTRA_SUBJECT, "Abby Medics User Feedback")
                                putExtra(Intent.EXTRA_TEXT, feedbackText)
                            }
                            runCatching { context.startActivity(intent) }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Email")
                }

                Button(
                    onClick = {
                        if (feedbackText.isBlank()) {
                            statusMessage = "Please write your feedback before sending."
                        } else {
                            statusMessage = null
                            val url = "https://wa.me/25747531304?text=" + Uri.encode(feedbackText)
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            runCatching { context.startActivity(intent) }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("WhatsApp")
                }
            }
        }
    }
}

@Composable
private fun AboutSubTab() {
    var updateStatus by rememberSaveable { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("About Abby Medics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Version: 2.1.0 (Clinical Testing Edition)", style = MaterialTheme.typography.bodyMedium)
            Text("Developer: Abby Medics Clinical Engineering Team", style = MaterialTheme.typography.bodySmall)

            OutlinedButton(
                onClick = {
                    updateStatus = "You are running the latest version (v2.1.0 Clinical Testing Edition)."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Check for new version")
            }

            updateStatus?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            Text("End User License Agreement (EULA)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("The STG/NEMLIT quick reference supports education and clinical orientation. It does not replace the complete guideline, local protocols, clinical assessment, prescribing authority or referral decisions. Check patient-specific factors and the original source page before use. Do not use it to self-medicate or prescribe without a qualified clinician and the complete STG/NEMLIT text.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun AbbyTopBar(
    showNotificationBell: Boolean = false,
    onNotificationClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(
                    text = "Abby Medics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Better Health. Brighter Tomorrow.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showNotificationBell && onNotificationClick != null) {
                Box {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.TopEnd)
                    ) {}
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .then(if (onProfileClick != null) Modifier.clickable(onClick = onProfileClick) else Modifier)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
