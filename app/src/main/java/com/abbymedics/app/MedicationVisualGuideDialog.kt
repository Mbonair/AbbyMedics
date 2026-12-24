package com.abbymedics.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun MedicationVisualGuideDialog(
    medicationName: String,
    strength: String,
    dosageInstructions: String,
    administrationRoute: String, // "Oral", "Injection", "Sublingual", "Buccal", "Per Vaginal"
    scheduledTime: String,
    canRecordDose: Boolean = true,
    userProfile: UserProfile,
    onMarkTaken: () -> Unit,
    onRecordNotTaken: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val ageCategory = when {
        userProfile.age <= 0 -> "Age not provided"
        userProfile.age < 13 -> "Child"
        userProfile.age in 13..19 -> "Teenager"
        userProfile.gender.equals("Female", ignoreCase = true) -> "Adult Female"
        userProfile.gender.equals("Male", ignoreCase = true) -> "Adult Male"
        else -> "Adult (gender not specified)"
    }

    val normalizedRoute = when {
        administrationRoute.contains("sublingual", ignoreCase = true) -> "Sublingual"
        administrationRoute.contains("buccal", ignoreCase = true) -> "Buccal"
        administrationRoute.contains("vaginal", ignoreCase = true) ||
            administrationRoute.contains("pessary", ignoreCase = true) -> "Per Vaginal"
        administrationRoute.contains("iv", ignoreCase = true) ||
            administrationRoute.contains("im", ignoreCase = true) ||
            administrationRoute.contains("inject", ignoreCase = true) ||
            administrationRoute.contains("infusion", ignoreCase = true) -> "Injection"
        else -> "Oral"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (scheduledTime.isBlank()) "Medication Administration Guide"
                    else "Next scheduled dose • $scheduledTime",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "3D Nursing Animation Guide",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Medication details card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = medicationName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (strength.isNotBlank()) {
                            Text(
                                text = "Strength: $strength",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        if (dosageInstructions.isNotBlank()) {
                            Text(
                                text = "Instructions: $dosageInstructions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // 3D HD Video Animation Player View
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "3D HD Video Animation • $ageCategory ($normalizedRoute Route)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        VideoPlayer3DView(
                            administrationRoute = normalizedRoute
                        )

                        val guidanceText = when (normalizedRoute) {
                            "Sublingual" -> "Place the tablet securely under your tongue and allow it to dissolve completely without chewing or swallowing."
                            "Buccal" -> "Place the medication gently between your upper or lower cheek and gum, allowing sustained absorption."
                            "Per Vaginal" -> "Insert the pessary or suppository gently into the vaginal canal as instructed."
                            "Injection" -> "Administer via proper sterile technique for Intravenous (IV) or Intramuscular (IM) injection."
                            else -> "Swallow tablet or capsule whole with a full glass of water."
                        }
                        Text(
                            text = guidanceText,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (canRecordDose) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onMarkTaken,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark as Taken")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRecordNotTaken,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Not Taken")
                        }
                        OutlinedButton(
                            onClick = onSkip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Skip")
                        }
                    }
                }
            }
            if (canRecordDose) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close guide")
                }
            } else {
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close guide")
                }
            }
        }
    )
}
