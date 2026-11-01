package com.abbymedics.app.data

data class StgMedicationRecommendation(
    val line: String, // "First-line", "Second-line", "Third-line"
    val drugName: String,
    val strength: String,
    val dosageForm: String,
    val dosageInstructions: String,
    val sideEffects: List<String>,
    val precautions: List<String>,
    val warnings: List<String>
)

data class StgQuickRefCondition(
    val id: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val conditionName: String,
    val firstLine: String = "",
    val secondLine: String = "",
    val thirdLine: String = "",
    val otherMedicines: String = "",
    val nonDrugCare: String = "",
    val criticalReferral: String = "",
    val sourceSection: String = ""
)

data class StgCondition(
    val id: String,
    val name: String,
    val category: String,
    val synonyms: List<String> = emptyList(),
    val guidelineSummary: String,
    val nonPharmacologicalTreatment: List<String>,
    val recommendedMedications: List<StgMedicationRecommendation>,
    val quickRef: StgQuickRefCondition? = null
)
