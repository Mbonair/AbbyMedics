package com.abbymedics.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abbymedics.app.data.MedicationPlanEntity
import com.abbymedics.app.data.StgConditionTopic
import com.abbymedics.app.data.effectiveStartDateKey
import com.abbymedics.app.data.isOnCourse
import com.abbymedics.app.data.todayDateKey
import java.util.Locale

@Composable
internal fun MedicationAllergySafetyNotice(profile: UserProfile) {
    val hasMedicationAllergy = profile.allergies
        .split(Regex("[\\n,;]+"))
        .map { normalizeConditionSearch(it) }
        .any { entry ->
            entry.contains("penicillin") || entry.contains("cephalosporin") ||
                entry.contains("sulfonamide") || entry.contains("sulphonamide") ||
                entry.contains("aspirin") || entry.contains("nsaid") ||
                entry == "other medicines" || entry == "other unsure"
        }
    val detailsMentionMedication = normalizeConditionSearch(profile.allergyDetails).let { details ->
        listOf("medicine", "medication", "drug", "antibiotic", "penicillin", "amoxicillin", "sulfonamide")
            .any { details.contains(it) }
    }
    if (hasMedicationAllergy || detailsMentionMedication) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Medication allergy recorded",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "Abby Medics will stop saving a new plan when it cannot safely clear the entered medicine against this allergy. The check cannot identify every brand or combination ingredient; ask a pharmacist to verify it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
internal fun StgConditionPickerDialog(
    topics: List<StgConditionTopic>,
    initialQuery: String,
    onDismiss: () -> Unit,
    onSelect: (StgConditionTopic) -> Unit,
    onUseCustom: (String) -> Unit
) {
    var query by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
    val terms = remember(query) { normalizeConditionSearch(query).split(Regex("\\s+")).filter(String::isNotBlank) }
    val matchingTopics = remember(topics, terms) {
        if (terms.isEmpty()) {
            emptyList()
        } else {
            topics.filter { topic ->
                val aliases = conditionAliases(topic)
                val indexedText = normalizeConditionSearch(
                    "${topic.code} ${topic.title} ${topic.chapterTitle} $aliases"
                )
                terms.all { term -> indexedText.contains(term) }
            }.take(60)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Condition on the clinician's diagnosis") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 540.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Search the supplied 2026 STG/NEMLIT contents. This field records a diagnosis; it does not diagnose or choose treatment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(100) },
                    modifier = Modifier.fillMaxWidth().bringFocusedInputIntoView(),
                    label = { Text("Search conditions and subconditions") },
                    placeholder = { Text("e.g. UTI, amoebiasis, typhoid") },
                    singleLine = true
                )
                Text(
                    text = if (terms.isEmpty()) "Type a condition to search ${topics.size} STG headings and subheadings" else "${matchingTopics.size} matching STG headings",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(matchingTopics, key = { it.code }) { topic ->
                        TextButton(
                            onClick = { onSelect(topic) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "${topic.code}  ${topic.title}",
                                    modifier = Modifier.fillMaxWidth(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${topic.chapterTitle} • STG p. ${topic.printedPage}",
                                    modifier = Modifier.fillMaxWidth(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (terms.isEmpty() || matchingTopics.isEmpty()) {
                        item {
                            Text(
                                text = if (terms.isEmpty()) {
                                    "Search examples: urinary infection, amoebiasis, typhoid, or a condition code."
                                } else {
                                    "No matching STG heading. You can keep the clinician-entered wording as a custom condition."
                                },
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (query.isNotBlank()) {
                    TextButton(onClick = { onUseCustom(query.trim()) }) {
                        Text("Use ‘${query.trim()}’ as a custom condition")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
internal fun MedicationCombinationReviewCard(
    plans: List<MedicationPlanEntity>,
    editingPlanId: Long,
    enteredMedicationName: String
) {
    val today = todayDateKey()
    val names = buildList {
        plans.filter { plan ->
            plan.id != editingPlanId && !plan.isArchived &&
                (plan.isOnCourse(today) || plan.effectiveStartDateKey() > today)
        }.forEach { add(it.name.trim()) }
        if (enteredMedicationName.isNotBlank()) add(enteredMedicationName.trim())
    }.filter(String::isNotBlank)
    val pairs = remember(names) {
        buildList {
            for (firstIndex in names.indices) {
                for (secondIndex in firstIndex + 1 until names.size) {
                    add(names[firstIndex] to names[secondIndex])
                }
            }
        }
    }

    if (pairs.isNotEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Medicine combination review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "${pairs.size} combination${if (pairs.size == 1) "" else "s"} • interaction level: NOT CHECKED",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                pairs.take(8).forEach { (first, second) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$first + $second",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Not checked",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                if (pairs.size > 8) {
                    Text(
                        text = "${pairs.size - 8} more combinations are not shown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = "This offline app has no validated, current interaction database. ‘Not checked’ is not an all-clear. Ask a pharmacist to review the full medicine list before starting a new combination.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

internal fun medicationAllergySaveBlock(
    medicationName: String,
    profile: UserProfile
): String? {
    val medicine = normalizeConditionSearch(medicationName)
    val details = normalizeConditionSearch(profile.allergyDetails)
    val detailsIndicateMedicationAllergy = listOf(
        "medicine", "medication", "drug", "antibiotic", "penicillin", "amoxicillin", "sulfonamide"
    ).any { keyword -> details.contains(keyword) }
    if (medicine.isNotBlank() && details.contains(medicine)) {
        return "Your profile's allergy details include the entered medicine name. This plan was not saved. Do not start it until a licensed pharmacist or clinician has reviewed the allergy."
    }

    val allergyEntries = profile.allergies
        .split(Regex("[\\n,;]+"))
        .map(String::trim)
        .filter(String::isNotBlank)
    val medicationGroups = allergyEntries.filter { entry ->
        val normalized = normalizeConditionSearch(entry)
        normalized.contains("penicillin") ||
            normalized.contains("cephalosporin") ||
            normalized.contains("sulfonamide") ||
            normalized.contains("sulphonamide") ||
            normalized.contains("aspirin") ||
            normalized.contains("nsaid") ||
            normalized == "other medicines" ||
            normalized == "other unsure"
    }
    if (medicationGroups.isEmpty()) {
        return if (detailsIndicateMedicationAllergy) {
            "Your profile's allergy notes mention a possible medicine allergy. This offline app cannot verify the ingredient from a typed name. This plan was not saved; ask a licensed pharmacist or clinician to check the allergy and active ingredients."
        } else {
            null
        }
    }

    val directClassMatch = medicationGroups.firstOrNull { group ->
        medicationMatchesAllergyGroup(medicine, group)
    }
    if (directClassMatch != null) {
        return "The entered medicine name appears to match your recorded allergy group: $directClassMatch. This plan was not saved. Do not start this medicine until a licensed pharmacist or clinician has reviewed it."
    }

    val groups = medicationGroups.joinToString()
    return "Your profile records medication allergy information ($groups). This offline app cannot reliably identify every generic, brand, combination ingredient, or cross-allergy from a typed name. This plan was not saved. Ask a licensed pharmacist or clinician to check the active ingredients before adding or starting it."
}

private fun medicationMatchesAllergyGroup(medicine: String, group: String): Boolean {
    val normalizedGroup = normalizeConditionSearch(group)
    return when {
        normalizedGroup.contains("penicillin") ->
            medicine.contains("penicillin") || medicine.endsWith("cillin") ||
                listOf("amoxicillin", "ampicillin", "cloxacillin", "flucloxacillin", "piperacillin")
                    .any { ingredient -> medicine.contains(ingredient) }
        normalizedGroup.contains("cephalosporin") ->
            medicine.contains("cephalosporin") || medicine.contains("cephalexin") ||
                medicine.contains("cephalothin") || medicine.contains("cephradine") ||
                medicine.split(' ').any { it.startsWith("cef") }
        normalizedGroup.contains("sulfonamide") || normalizedGroup.contains("sulphonamide") ->
            listOf(
                "sulfamethoxazole", "sulphamethoxazole", "sulfadiazine", "sulfadoxine",
                "sulfacetamide", "sulfasalazine", "cotrimoxazole", "trimethoprim sulfamethoxazole"
            ).any { ingredient -> medicine.contains(ingredient) }
        normalizedGroup.contains("aspirin") || normalizedGroup.contains("nsaid") ->
            listOf(
                "aspirin", "acetylsalicylic", "ibuprofen", "diclofenac", "naproxen",
                "indomethacin", "indometacin", "ketorolac", "meloxicam", "piroxicam",
                "celecoxib", "etoricoxib", "mefenamic", "ketoprofen", "aceclofenac"
            ).any { ingredient -> medicine.contains(ingredient) }
        else -> false
    }
}

private fun conditionAliases(topic: StgConditionTopic): String {
    val title = normalizeConditionSearch(topic.title)
    return buildList {
        if (title.contains("urinary tract infection")) add("UTI bladder infection")
        if (title.contains("amoebiasis") || title.contains("amebiasis")) add("amoebic dysentery")
        if (title.contains("typhoid")) add("enteric fever")
    }.joinToString(" ")
}

private fun normalizeConditionSearch(value: String): String = value
    .lowercase(Locale.ROOT)
    .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
    .trim()
