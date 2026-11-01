package com.abbymedics.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.StgMedicationRecommendation
import com.abbymedics.app.data.StgRepository

@Composable
internal fun DrugInfoDialog(
    drugName: String,
    onDismiss: () -> Unit
) {
    val recommendation: StgMedicationRecommendation? = StgRepository.findMedication(drugName)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Drug Information: $drugName",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (recommendation != null) {
                    Text(
                        text = "Standard Treatment Guideline (Tanzania STG)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Strength: ${recommendation.strength} (${recommendation.dosageForm})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Standard Dosage: ${recommendation.dosageInstructions}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Text(
                        text = "Side Effects:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (recommendation.sideEffects.isNotEmpty()) {
                        recommendation.sideEffects.forEach { effect ->
                            Text(text = "• $effect", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(text = "None specified.", style = MaterialTheme.typography.bodyMedium)
                    }

                    Text(
                        text = "Precautions:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (recommendation.precautions.isNotEmpty()) {
                        recommendation.precautions.forEach { prec ->
                            Text(text = "• $prec", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(text = "None specified.", style = MaterialTheme.typography.bodyMedium)
                    }

                    Text(
                        text = "Warnings & Contraindications:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (recommendation.warnings.isNotEmpty()) {
                        recommendation.warnings.forEach { warn ->
                            Text(text = "• $warn", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        Text(text = "None specified.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Text(
                        text = "General Information for $drugName:\n\nThis is a prescribed medication in your plan. Always follow your healthcare provider's or pharmacist's specific instructions. Consult a clinician if you experience unusual side effects or adverse reactions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
