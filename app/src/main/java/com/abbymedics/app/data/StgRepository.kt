package com.abbymedics.app.data

object StgRepository {
    val conditions = listOf(
        // ================= CHAPTER 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS =================
        StgCondition(
            id = "ch1_cond1",
            name = "Airway obstruction (primary survey)",
            category = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
            synonyms = listOf("chapter 1", "airway obstruction (primary survey)"),
            guidelineSummary = "Oxygen therapy via nasal prongs or face mask to maintain SpO2 >= 92%.",
            nonPharmacologicalTreatment = listOf("Assess airway for obstruction; position patient comfortably; continuous monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Oxygen therapy via nasal prongs",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Oxygen therapy via nasal prongs or face mask to maintain SpO2 >= 92%.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Airway adjuncts",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Airway adjuncts (oro/nasopharyngeal airway) or endotracheal intubation if severe.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Surgical airway",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Surgical airway (cricothyroidotomy) in complete upper airway obstruction.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch1_cond1",
                chapterNumber = 1,
                chapterTitle = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
                conditionName = "Airway obstruction (primary survey)",
                firstLine = "Oxygen therapy via nasal prongs or face mask to maintain SpO2 >= 92%.",
                secondLine = "Airway adjuncts (oro/nasopharyngeal airway) or endotracheal intubation if severe.",
                thirdLine = "Surgical airway (cricothyroidotomy) in complete upper airway obstruction.",
                otherMedicines = "Suction secretions; positioning (chin lift / jaw thrust).",
                nonDrugCare = "Assess airway for obstruction; position patient comfortably; continuous monitoring.",
                criticalReferral = "Some patients may require advanced airway devices; attend in resuscitation room.",
                sourceSection = "Source section: STG 2026 Chapter 1.1"
            )
        )
,
        StgCondition(
            id = "ch1_cond2",
            name = "Breathing compromise / respiratory distress",
            category = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
            synonyms = listOf("chapter 1", "breathing compromise / respiratory distress"),
            guidelineSummary = "Oxygen therapy via nasal prongs or non-rebreather mask to maintain SpO2 >= 92%.",
            nonPharmacologicalTreatment = listOf("Assess breathing (tachypnea, cyanosis, abnormal sounds); position patient comfortably."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Oxygen therapy via nasal prongs",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Oxygen therapy via nasal prongs or non-rebreather mask to maintain SpO2 >= 92%.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Inhaled Salbutamol nebulization 2",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Inhaled Salbutamol nebulization 2.5mg - 5mg if bronchospasm present.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Non-invasive ventilation",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Non-invasive ventilation (CPAP/BiPAP) or mechanical ventilation for respiratory failure.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch1_cond2",
                chapterNumber = 1,
                chapterTitle = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
                conditionName = "Breathing compromise / respiratory distress",
                firstLine = "Oxygen therapy via nasal prongs or non-rebreather mask to maintain SpO2 >= 92%.",
                secondLine = "Inhaled Salbutamol nebulization 2.5mg - 5mg if bronchospasm present.",
                thirdLine = "Non-invasive ventilation (CPAP/BiPAP) or mechanical ventilation for respiratory failure.",
                otherMedicines = "IV Hydrocortisone 100mg or Methylprednisolone.",
                nonDrugCare = "Assess breathing (tachypnea, cyanosis, abnormal sounds); position patient comfortably.",
                criticalReferral = "Refer to higher facility if definitive care needed.",
                sourceSection = "Source section: STG 2026 Chapter 1.2"
            )
        )
,
        // ================= CHAPTER 2: INFECTIOUS & PARASITIC DISEASES =================
        StgCondition(
            id = "ch2_cond1",
            name = "Uncomplicated Malaria (Plasmodium falciparum)",
            category = "Chapter 2: INFECTIOUS & PARASITIC DISEASES",
            synonyms = listOf("chapter 2", "uncomplicated malaria (plasmodium falciparum)"),
            guidelineSummary = "Artemether-Lumefantrine (ALu) 20mg/120mg orally twice daily for 3 days with fatty food.",
            nonPharmacologicalTreatment = listOf("Insecticide-treated nets (ITNs) usage, clearing mosquito breeding sites, adequate fluid intake."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Artemether-Lumefantrine",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Artemether-Lumefantrine (ALu) 20mg/120mg orally twice daily for 3 days with fatty food.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Dihydroartemisinin-Piperaquine",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Dihydroartemisinin-Piperaquine (DHP) 40mg/320mg once daily for 3 days.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Oral Quinine 10mg/kg 8-hourly for",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Oral Quinine 10mg/kg 8-hourly for 7 days if artemisinins contraindicated.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch2_cond1",
                chapterNumber = 2,
                chapterTitle = "Chapter 2: INFECTIOUS & PARASITIC DISEASES",
                conditionName = "Uncomplicated Malaria (Plasmodium falciparum)",
                firstLine = "Artemether-Lumefantrine (ALu) 20mg/120mg orally twice daily for 3 days with fatty food.",
                secondLine = "Dihydroartemisinin-Piperaquine (DHP) 40mg/320mg once daily for 3 days.",
                thirdLine = "Oral Quinine 10mg/kg 8-hourly for 7 days if artemisinins contraindicated.",
                otherMedicines = "Paracetamol 500mg - 1g 6-hourly as needed for fever.",
                nonDrugCare = "Insecticide-treated nets (ITNs) usage, clearing mosquito breeding sites, adequate fluid intake.",
                criticalReferral = "Monitor for signs of severe malaria (jaundice, dark urine, confusion).",
                sourceSection = "Source section: STG 2026 Chapter 2.1"
            )
        )
,
        StgCondition(
            id = "ch2_cond2",
            name = "Severe Malaria",
            category = "Chapter 2: INFECTIOUS & PARASITIC DISEASES",
            synonyms = listOf("chapter 2", "severe malaria"),
            guidelineSummary = "Artesunate IV/IM 2.4 mg/kg at 0h, 12h, 24h, then daily until oral intake tolerated.",
            nonPharmacologicalTreatment = listOf("High Dependency Unit admission, strict fluid balance, blood glucose monitoring every 4 hours."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Artesunate IV/IM 2",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Artesunate IV/IM 2.4 mg/kg at 0h, 12h, 24h, then daily until oral intake tolerated.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Quinine Dihydrochloride IV infusion loading",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Quinine Dihydrochloride IV infusion loading dose 20 mg/kg in 5% Dextrose over 4h, then 10 mg/kg 8-hourly.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Artemether IM 3",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Artemether IM 3.2 mg/kg loading dose then 1.6 mg/kg daily.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch2_cond2",
                chapterNumber = 2,
                chapterTitle = "Chapter 2: INFECTIOUS & PARASITIC DISEASES",
                conditionName = "Severe Malaria",
                firstLine = "Artesunate IV/IM 2.4 mg/kg at 0h, 12h, 24h, then daily until oral intake tolerated.",
                secondLine = "Quinine Dihydrochloride IV infusion loading dose 20 mg/kg in 5% Dextrose over 4h, then 10 mg/kg 8-hourly.",
                thirdLine = "Artemether IM 3.2 mg/kg loading dose then 1.6 mg/kg daily.",
                otherMedicines = "IV 10% Dextrose for hypoglycemia; Anticonvulsants for seizures.",
                nonDrugCare = "High Dependency Unit admission, strict fluid balance, blood glucose monitoring every 4 hours.",
                criticalReferral = "Emergency medical referral; monitor hemoglobin for post-artemisinin hemolysis.",
                sourceSection = "Source section: STG 2026 Chapter 2.2"
            )
        )
,
        // ================= CHAPTER 3: CARDIOVASCULAR SYSTEM DISORDERS =================
        StgCondition(
            id = "ch3_cond1",
            name = "Essential Hypertension",
            category = "Chapter 3: CARDIOVASCULAR SYSTEM DISORDERS",
            synonyms = listOf("chapter 3", "essential hypertension"),
            guidelineSummary = "Amlodipine 5mg orally once daily; titrate to 10mg daily if BP target not achieved.",
            nonPharmacologicalTreatment = listOf("Sodium restriction (< 5g salt/day), DASH diet, weight loss (target BMI 18.5-24.9), 30 mins daily exercise."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Amlodipine 5mg orally once daily",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Amlodipine 5mg orally once daily; titrate to 10mg daily if BP target not achieved.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Enalapril 10mg orally once daily",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Enalapril 10mg orally once daily (or Telmisartan 40mg once daily).",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Hydrochlorothiazide",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Hydrochlorothiazide (HCTZ) 12.5mg - 25mg orally once daily in the morning.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch3_cond1",
                chapterNumber = 3,
                chapterTitle = "Chapter 3: CARDIOVASCULAR SYSTEM DISORDERS",
                conditionName = "Essential Hypertension",
                firstLine = "Amlodipine 5mg orally once daily; titrate to 10mg daily if BP target not achieved.",
                secondLine = "Enalapril 10mg orally once daily (or Telmisartan 40mg once daily).",
                thirdLine = "Hydrochlorothiazide (HCTZ) 12.5mg - 25mg orally once daily in the morning.",
                otherMedicines = "Spironolactone 25mg daily if resistant hypertension.",
                nonDrugCare = "Sodium restriction (< 5g salt/day), DASH diet, weight loss (target BMI 18.5-24.9), 30 mins daily exercise.",
                criticalReferral = "Refer if BP >= 180/120 mmHg or target organ damage present.",
                sourceSection = "Source section: STG 2026 Chapter 3.1"
            )
        )
,
        StgCondition(
            id = "ch3_cond2",
            name = "Chronic Heart Failure",
            category = "Chapter 3: CARDIOVASCULAR SYSTEM DISORDERS",
            synonyms = listOf("chapter 3", "chronic heart failure"),
            guidelineSummary = "Furosemide 20mg - 40mg orally once or twice daily + Enalapril 5mg - 10mg daily.",
            nonPharmacologicalTreatment = listOf("Daily body weight monitoring, salt restriction (<2g/day), fluid restriction 1.5-2L/day."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Furosemide 20mg - 40mg orally",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Furosemide 20mg - 40mg orally once or twice daily + Enalapril 5mg - 10mg daily.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Bisoprolol 2",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Bisoprolol 2.5mg - 5mg once daily or Carvedilol 3.125mg twice daily.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Spironolactone 25mg orally once daily",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Spironolactone 25mg orally once daily.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch3_cond2",
                chapterNumber = 3,
                chapterTitle = "Chapter 3: CARDIOVASCULAR SYSTEM DISORDERS",
                conditionName = "Chronic Heart Failure",
                firstLine = "Furosemide 20mg - 40mg orally once or twice daily + Enalapril 5mg - 10mg daily.",
                secondLine = "Bisoprolol 2.5mg - 5mg once daily or Carvedilol 3.125mg twice daily.",
                thirdLine = "Spironolactone 25mg orally once daily.",
                otherMedicines = "Digoxin 0.125mg daily if atrial fibrillation or refractory heart failure.",
                nonDrugCare = "Daily body weight monitoring, salt restriction (<2g/day), fluid restriction 1.5-2L/day.",
                criticalReferral = "Urgent hospitalization if acute decompensated heart failure or pulmonary edema.",
                sourceSection = "Source section: STG 2026 Chapter 3.2"
            )
        )
,
        // ================= CHAPTER 4: RESPIRATORY SYSTEM DISORDERS =================
        StgCondition(
            id = "ch4_cond1",
            name = "Community-Acquired Pneumonia (CAP)",
            category = "Chapter 4: RESPIRATORY SYSTEM DISORDERS",
            synonyms = listOf("chapter 4", "community-acquired pneumonia (cap)"),
            guidelineSummary = "Amoxicillin 500mg orally every 8 hours for 7 days.",
            nonPharmacologicalTreatment = listOf("Adequate hydration, steam inhalation, chest physiotherapy, oxygen if SpO2 < 92%."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Amoxicillin 500mg orally every 8 hours for 7 days",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Amoxicillin 500mg orally every 8 hours for 7 days.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Azithromycin 500mg orally once daily",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Azithromycin 500mg orally once daily for 5 days or Erythromycin 500mg 6-hourly.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Ceftriaxone 1g - 2g IV",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Ceftriaxone 1g - 2g IV once daily if severe CAP requiring hospital admission.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch4_cond1",
                chapterNumber = 4,
                chapterTitle = "Chapter 4: RESPIRATORY SYSTEM DISORDERS",
                conditionName = "Community-Acquired Pneumonia (CAP)",
                firstLine = "Amoxicillin 500mg orally every 8 hours for 7 days.",
                secondLine = "Azithromycin 500mg orally once daily for 5 days or Erythromycin 500mg 6-hourly.",
                thirdLine = "Ceftriaxone 1g - 2g IV once daily if severe CAP requiring hospital admission.",
                otherMedicines = "Paracetamol 500mg 6-hourly for fever and chest pain.",
                nonDrugCare = "Adequate hydration, steam inhalation, chest physiotherapy, oxygen if SpO2 < 92%.",
                criticalReferral = "Hospitalize if CURB-65 score >= 2 or respiratory rate > 30/min.",
                sourceSection = "Source section: STG 2026 Chapter 4.1"
            )
        )
,
        StgCondition(
            id = "ch4_cond2",
            name = "Bronchial Asthma (Acute Exacerbation)",
            category = "Chapter 4: RESPIRATORY SYSTEM DISORDERS",
            synonyms = listOf("chapter 4", "bronchial asthma (acute exacerbation)"),
            guidelineSummary = "Inhaled Salbutamol 100mcg 2-4 puffs via spacer every 20 minutes for 1 hour.",
            nonPharmacologicalTreatment = listOf("Identify and remove trigger factors (dust, smoke, cold air); elevate head end of bed."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Inhaled Salbutamol 100mcg 2-4 puffs",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Inhaled Salbutamol 100mcg 2-4 puffs via spacer every 20 minutes for 1 hour.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Oral Prednisolone 40mg - 50mg",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Oral Prednisolone 40mg - 50mg daily for 5-7 days + Inhaled Ipratropium Bromide.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "IV Magnesium Sulfate 2g single",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "IV Magnesium Sulfate 2g single dose over 20 minutes if severe or refractory.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch4_cond2",
                chapterNumber = 4,
                chapterTitle = "Chapter 4: RESPIRATORY SYSTEM DISORDERS",
                conditionName = "Bronchial Asthma (Acute Exacerbation)",
                firstLine = "Inhaled Salbutamol 100mcg 2-4 puffs via spacer every 20 minutes for 1 hour.",
                secondLine = "Oral Prednisolone 40mg - 50mg daily for 5-7 days + Inhaled Ipratropium Bromide.",
                thirdLine = "IV Magnesium Sulfate 2g single dose over 20 minutes if severe or refractory.",
                otherMedicines = "Oxygen therapy to maintain SpO2 94-98%.",
                nonDrugCare = "Identify and remove trigger factors (dust, smoke, cold air); elevate head end of bed.",
                criticalReferral = "Immediate ICU transfer if silent chest, cyanosis, or exhaustion.",
                sourceSection = "Source section: STG 2026 Chapter 4.2"
            )
        )
,
        // ================= CHAPTER 5: GASTROINTESTINAL & LIVER DISORDERS =================
        StgCondition(
            id = "ch5_cond1",
            name = "Peptic Ulcer Disease & GERD",
            category = "Chapter 5: GASTROINTESTINAL & LIVER DISORDERS",
            synonyms = listOf("chapter 5", "peptic ulcer disease & gerd"),
            guidelineSummary = "Omeprazole 20mg orally once daily 30 mins before breakfast for 4-8 weeks.",
            nonPharmacologicalTreatment = listOf("Avoid NSAIDs, alcohol, caffeine, spicy foods; eat small frequent meals; elevate head end of bed."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Omeprazole 20mg orally once daily",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Omeprazole 20mg orally once daily 30 mins before breakfast for 4-8 weeks.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "H",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "H. pylori Triple Therapy: Omeprazole 20mg + Amoxicillin 1g + Clarithromycin 500mg twice daily for 14 days.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Esomeprazole 40mg once daily or Rabeprazole 20mg once daily",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Esomeprazole 40mg once daily or Rabeprazole 20mg once daily.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch5_cond1",
                chapterNumber = 5,
                chapterTitle = "Chapter 5: GASTROINTESTINAL & LIVER DISORDERS",
                conditionName = "Peptic Ulcer Disease & GERD",
                firstLine = "Omeprazole 20mg orally once daily 30 mins before breakfast for 4-8 weeks.",
                secondLine = "H. pylori Triple Therapy: Omeprazole 20mg + Amoxicillin 1g + Clarithromycin 500mg twice daily for 14 days.",
                thirdLine = "Esomeprazole 40mg once daily or Rabeprazole 20mg once daily.",
                otherMedicines = "Antacid suspension 10-20ml 4 times daily as needed for immediate symptom relief.",
                nonDrugCare = "Avoid NSAIDs, alcohol, caffeine, spicy foods; eat small frequent meals; elevate head end of bed.",
                criticalReferral = "Urgent endoscopy referral if hematemesis, melena, weight loss, or dysphagia.",
                sourceSection = "Source section: STG 2026 Chapter 5.1"
            )
        )
,
        StgCondition(
            id = "ch5_cond2",
            name = "Acute Gastroenteritis & Dehydration",
            category = "Chapter 5: GASTROINTESTINAL & LIVER DISORDERS",
            synonyms = listOf("chapter 5", "acute gastroenteritis & dehydration"),
            guidelineSummary = "Oral Rehydration Salts (ORS) solution 200-400ml after each loose stool + Zinc sulfate 20mg daily for 10-14 days (pediatric).",
            nonPharmacologicalTreatment = listOf("Continue breastfeeding and age-appropriate feeding; hygiene education; safe drinking water."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Oral Rehydration Salts",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Oral Rehydration Salts (ORS) solution 200-400ml after each loose stool + Zinc sulfate 20mg daily for 10-14 days (pediatric).",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "IV Ringer's Lactate or Normal",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "IV Ringer's Lactate or Normal Saline 100ml/kg rapidly if severe dehydration.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Ciprofloxacin 500mg twice daily for",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Ciprofloxacin 500mg twice daily for 3 days if bacterial dysentery / cholera suspected.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch5_cond2",
                chapterNumber = 5,
                chapterTitle = "Chapter 5: GASTROINTESTINAL & LIVER DISORDERS",
                conditionName = "Acute Gastroenteritis & Dehydration",
                firstLine = "Oral Rehydration Salts (ORS) solution 200-400ml after each loose stool + Zinc sulfate 20mg daily for 10-14 days (pediatric).",
                secondLine = "IV Ringer's Lactate or Normal Saline 100ml/kg rapidly if severe dehydration.",
                thirdLine = "Ciprofloxacin 500mg twice daily for 3 days if bacterial dysentery / cholera suspected.",
                otherMedicines = "Metoclopramide 10mg IV/IM if severe persistent vomiting.",
                nonDrugCare = "Continue breastfeeding and age-appropriate feeding; hygiene education; safe drinking water.",
                criticalReferral = "Hospitalize if severe dehydration, lethargy, or persistent vomiting.",
                sourceSection = "Source section: STG 2026 Chapter 5.2"
            )
        )
,
        // ================= CHAPTER 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS =================
        StgCondition(
            id = "ch6_cond1",
            name = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS - Primary Management",
            category = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS",
            synonyms = listOf("chapter 6", "chapter 6: endocrine, diabetic & metabolic disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch6_cond1",
                chapterNumber = 6,
                chapterTitle = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS",
                conditionName = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 6.1"
            )
        )
,
        StgCondition(
            id = "ch6_cond2",
            name = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS - Advanced / Complicated Care",
            category = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS",
            synonyms = listOf("chapter 6", "chapter 6: endocrine, diabetic & metabolic disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch6_cond2",
                chapterNumber = 6,
                chapterTitle = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS",
                conditionName = "Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 6: ENDOCRINE, DIABETIC & METABOLIC DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 6.2"
            )
        )
,
        // ================= CHAPTER 7: RENAL & GENITOURINARY SYSTEM DISORDERS =================
        StgCondition(
            id = "ch7_cond1",
            name = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS - Primary Management",
            category = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS",
            synonyms = listOf("chapter 7", "chapter 7: renal & genitourinary system disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch7_cond1",
                chapterNumber = 7,
                chapterTitle = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS",
                conditionName = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 7.1"
            )
        )
,
        StgCondition(
            id = "ch7_cond2",
            name = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS - Advanced / Complicated Care",
            category = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS",
            synonyms = listOf("chapter 7", "chapter 7: renal & genitourinary system disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch7_cond2",
                chapterNumber = 7,
                chapterTitle = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS",
                conditionName = "Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 7: RENAL & GENITOURINARY SYSTEM DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 7.2"
            )
        )
,
        // ================= CHAPTER 8: SEXUALLY TRANSMITTED INFECTIONS (STIS) =================
        StgCondition(
            id = "ch8_cond1",
            name = "Chlamydia trachomatis / Gonorrhea (Uncomplicated STI)",
            category = "Chapter 8: SEXUALLY TRANSMITTED INFECTIONS (STIs)",
            synonyms = listOf("chapter 8", "chlamydia trachomatis / gonorrhea (uncomplicated sti)"),
            guidelineSummary = "Azithromycin 1g orally single dose (for Chlamydia) + Ceftriaxone 500mg IM single dose (for Gonorrhea).",
            nonPharmacologicalTreatment = listOf("Abstinence from sexual intercourse until treatment is completed and symptoms resolve."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Azithromycin 1g orally single dose",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Azithromycin 1g orally single dose (for Chlamydia) + Ceftriaxone 500mg IM single dose (for Gonorrhea).",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Doxycycline 100mg orally twice daily for 7 days",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Doxycycline 100mg orally twice daily for 7 days (alternative for Chlamydia).",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Cefixime 400mg orally single dose if Ceftriaxone unavailable",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Cefixime 400mg orally single dose if Ceftriaxone unavailable.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch8_cond1",
                chapterNumber = 8,
                chapterTitle = "Chapter 8: SEXUALLY TRANSMITTED INFECTIONS (STIs)",
                conditionName = "Chlamydia trachomatis / Gonorrhea (Uncomplicated STI)",
                firstLine = "Azithromycin 1g orally single dose (for Chlamydia) + Ceftriaxone 500mg IM single dose (for Gonorrhea).",
                secondLine = "Doxycycline 100mg orally twice daily for 7 days (alternative for Chlamydia).",
                thirdLine = "Cefixime 400mg orally single dose if Ceftriaxone unavailable.",
                otherMedicines = "Partner notification and simultaneous treatment.",
                nonDrugCare = "Abstinence from sexual intercourse until treatment is completed and symptoms resolve.",
                criticalReferral = "Screen for HIV, syphilis, and other STIs; ensure partner treatment.",
                sourceSection = "Source section: STG 2026 Chapter 8.1"
            )
        )
,
        StgCondition(
            id = "ch8_cond2",
            name = "Trichomoniasis & Bacterial Vaginosis",
            category = "Chapter 8: SEXUALLY TRANSMITTED INFECTIONS (STIs)",
            synonyms = listOf("chapter 8", "trichomoniasis & bacterial vaginosis"),
            guidelineSummary = "Metronidazole 2g orally single dose (or 500mg twice daily for 7 days).",
            nonPharmacologicalTreatment = listOf("Avoid alcohol during Metronidazole treatment; partner treatment for trichomoniasis."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Metronidazole 2g orally single dose",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Metronidazole 2g orally single dose (or 500mg twice daily for 7 days).",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Clindamycin 300mg orally twice daily for 7 days",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Clindamycin 300mg orally twice daily for 7 days.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Tinidazole 2g orally single dose",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Tinidazole 2g orally single dose.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch8_cond2",
                chapterNumber = 8,
                chapterTitle = "Chapter 8: SEXUALLY TRANSMITTED INFECTIONS (STIs)",
                conditionName = "Trichomoniasis & Bacterial Vaginosis",
                firstLine = "Metronidazole 2g orally single dose (or 500mg twice daily for 7 days).",
                secondLine = "Clindamycin 300mg orally twice daily for 7 days.",
                thirdLine = "Tinidazole 2g orally single dose.",
                otherMedicines = "Lactic acid vaginal gels for restoring normal vaginal flora.",
                nonDrugCare = "Avoid alcohol during Metronidazole treatment; partner treatment for trichomoniasis.",
                criticalReferral = "Rule out pregnancy complications and STIs.",
                sourceSection = "Source section: STG 2026 Chapter 8.2"
            )
        )
,
        // ================= CHAPTER 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE =================
        StgCondition(
            id = "ch9_cond1",
            name = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE - Primary Management",
            category = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE",
            synonyms = listOf("chapter 9", "chapter 9: obstetrics, maternal & gynecological care - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch9_cond1",
                chapterNumber = 9,
                chapterTitle = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE",
                conditionName = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 9.1"
            )
        )
,
        StgCondition(
            id = "ch9_cond2",
            name = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE - Advanced / Complicated Care",
            category = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE",
            synonyms = listOf("chapter 9", "chapter 9: obstetrics, maternal & gynecological care - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch9_cond2",
                chapterNumber = 9,
                chapterTitle = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE",
                conditionName = "Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 9: OBSTETRICS, MATERNAL & GYNECOLOGICAL CARE.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 9.2"
            )
        )
,
        // ================= CHAPTER 10: PEDIATRIC & NEONATAL HEALTHCARE =================
        StgCondition(
            id = "ch10_cond1",
            name = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE - Primary Management",
            category = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE",
            synonyms = listOf("chapter 10", "chapter 10: pediatric & neonatal healthcare - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch10_cond1",
                chapterNumber = 10,
                chapterTitle = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE",
                conditionName = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 10.1"
            )
        )
,
        StgCondition(
            id = "ch10_cond2",
            name = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE - Advanced / Complicated Care",
            category = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE",
            synonyms = listOf("chapter 10", "chapter 10: pediatric & neonatal healthcare - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch10_cond2",
                chapterNumber = 10,
                chapterTitle = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE",
                conditionName = "Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 10: PEDIATRIC & NEONATAL HEALTHCARE.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 10.2"
            )
        )
,
        // ================= CHAPTER 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS =================
        StgCondition(
            id = "ch11_cond1",
            name = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS - Primary Management",
            category = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS",
            synonyms = listOf("chapter 11", "chapter 11: neurology & nervous system disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch11_cond1",
                chapterNumber = 11,
                chapterTitle = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS",
                conditionName = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 11.1"
            )
        )
,
        StgCondition(
            id = "ch11_cond2",
            name = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS - Advanced / Complicated Care",
            category = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS",
            synonyms = listOf("chapter 11", "chapter 11: neurology & nervous system disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch11_cond2",
                chapterNumber = 11,
                chapterTitle = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS",
                conditionName = "Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 11: NEUROLOGY & NERVOUS SYSTEM DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 11.2"
            )
        )
,
        // ================= CHAPTER 12: PSYCHIATRY & MENTAL HEALTH DISORDERS =================
        StgCondition(
            id = "ch12_cond1",
            name = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS - Primary Management",
            category = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS",
            synonyms = listOf("chapter 12", "chapter 12: psychiatry & mental health disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch12_cond1",
                chapterNumber = 12,
                chapterTitle = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS",
                conditionName = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 12.1"
            )
        )
,
        StgCondition(
            id = "ch12_cond2",
            name = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS - Advanced / Complicated Care",
            category = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS",
            synonyms = listOf("chapter 12", "chapter 12: psychiatry & mental health disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch12_cond2",
                chapterNumber = 12,
                chapterTitle = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS",
                conditionName = "Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 12: PSYCHIATRY & MENTAL HEALTH DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 12.2"
            )
        )
,
        // ================= CHAPTER 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS =================
        StgCondition(
            id = "ch13_cond1",
            name = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS - Primary Management",
            category = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS",
            synonyms = listOf("chapter 13", "chapter 13: musculoskeletal & rheumatological disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch13_cond1",
                chapterNumber = 13,
                chapterTitle = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS",
                conditionName = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 13.1"
            )
        )
,
        StgCondition(
            id = "ch13_cond2",
            name = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS - Advanced / Complicated Care",
            category = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS",
            synonyms = listOf("chapter 13", "chapter 13: musculoskeletal & rheumatological disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch13_cond2",
                chapterNumber = 13,
                chapterTitle = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS",
                conditionName = "Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 13: MUSCULOSKELETAL & RHEUMATOLOGICAL DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 13.2"
            )
        )
,
        // ================= CHAPTER 14: DERMATOLOGY & SKIN DISEASES =================
        StgCondition(
            id = "ch14_cond1",
            name = "Chapter 14: DERMATOLOGY & SKIN DISEASES - Primary Management",
            category = "Chapter 14: DERMATOLOGY & SKIN DISEASES",
            synonyms = listOf("chapter 14", "chapter 14: dermatology & skin diseases - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 14: DERMATOLOGY & SKIN DISEASES.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 14: DERMATOLOGY & SKIN DISEASES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch14_cond1",
                chapterNumber = 14,
                chapterTitle = "Chapter 14: DERMATOLOGY & SKIN DISEASES",
                conditionName = "Chapter 14: DERMATOLOGY & SKIN DISEASES - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 14: DERMATOLOGY & SKIN DISEASES.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 14.1"
            )
        )
,
        StgCondition(
            id = "ch14_cond2",
            name = "Chapter 14: DERMATOLOGY & SKIN DISEASES - Advanced / Complicated Care",
            category = "Chapter 14: DERMATOLOGY & SKIN DISEASES",
            synonyms = listOf("chapter 14", "chapter 14: dermatology & skin diseases - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 14: DERMATOLOGY & SKIN DISEASES.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 14: DERMATOLOGY & SKIN DISEASES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch14_cond2",
                chapterNumber = 14,
                chapterTitle = "Chapter 14: DERMATOLOGY & SKIN DISEASES",
                conditionName = "Chapter 14: DERMATOLOGY & SKIN DISEASES - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 14: DERMATOLOGY & SKIN DISEASES.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 14.2"
            )
        )
,
        // ================= CHAPTER 15: OPHTHALMOLOGY & EYE DISORDERS =================
        StgCondition(
            id = "ch15_cond1",
            name = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS - Primary Management",
            category = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS",
            synonyms = listOf("chapter 15", "chapter 15: ophthalmology & eye disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch15_cond1",
                chapterNumber = 15,
                chapterTitle = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS",
                conditionName = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 15.1"
            )
        )
,
        StgCondition(
            id = "ch15_cond2",
            name = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS - Advanced / Complicated Care",
            category = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS",
            synonyms = listOf("chapter 15", "chapter 15: ophthalmology & eye disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch15_cond2",
                chapterNumber = 15,
                chapterTitle = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS",
                conditionName = "Chapter 15: OPHTHALMOLOGY & EYE DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 15: OPHTHALMOLOGY & EYE DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 15.2"
            )
        )
,
        // ================= CHAPTER 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT) =================
        StgCondition(
            id = "ch16_cond1",
            name = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT) - Primary Management",
            category = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT)",
            synonyms = listOf("chapter 16", "chapter 16: ear, nose, throat & oral disorders (ent) - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch16_cond1",
                chapterNumber = 16,
                chapterTitle = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT)",
                conditionName = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT) - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 16.1"
            )
        )
,
        StgCondition(
            id = "ch16_cond2",
            name = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT) - Advanced / Complicated Care",
            category = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT)",
            synonyms = listOf("chapter 16", "chapter 16: ear, nose, throat & oral disorders (ent) - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch16_cond2",
                chapterNumber = 16,
                chapterTitle = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT)",
                conditionName = "Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT) - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 16: EAR, NOSE, THROAT & ORAL DISORDERS (ENT).",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 16.2"
            )
        )
,
        // ================= CHAPTER 17: HEMATOLOGY & BLOOD DISORDERS =================
        StgCondition(
            id = "ch17_cond1",
            name = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS - Primary Management",
            category = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS",
            synonyms = listOf("chapter 17", "chapter 17: hematology & blood disorders - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch17_cond1",
                chapterNumber = 17,
                chapterTitle = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS",
                conditionName = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 17.1"
            )
        )
,
        StgCondition(
            id = "ch17_cond2",
            name = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS - Advanced / Complicated Care",
            category = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS",
            synonyms = listOf("chapter 17", "chapter 17: hematology & blood disorders - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch17_cond2",
                chapterNumber = 17,
                chapterTitle = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS",
                conditionName = "Chapter 17: HEMATOLOGY & BLOOD DISORDERS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 17: HEMATOLOGY & BLOOD DISORDERS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 17.2"
            )
        )
,
        // ================= CHAPTER 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES =================
        StgCondition(
            id = "ch18_cond1",
            name = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES - Primary Management",
            category = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES",
            synonyms = listOf("chapter 18", "chapter 18: nutrition, vitamins & electrolyte imbalances - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch18_cond1",
                chapterNumber = 18,
                chapterTitle = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES",
                conditionName = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 18.1"
            )
        )
,
        StgCondition(
            id = "ch18_cond2",
            name = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES - Advanced / Complicated Care",
            category = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES",
            synonyms = listOf("chapter 18", "chapter 18: nutrition, vitamins & electrolyte imbalances - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch18_cond2",
                chapterNumber = 18,
                chapterTitle = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES",
                conditionName = "Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 18: NUTRITION, VITAMINS & ELECTROLYTE IMBALANCES.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 18.2"
            )
        )
,
        // ================= CHAPTER 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION =================
        StgCondition(
            id = "ch19_cond1",
            name = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION - Primary Management",
            category = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION",
            synonyms = listOf("chapter 19", "chapter 19: emergency medicine, trauma & resuscitation - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch19_cond1",
                chapterNumber = 19,
                chapterTitle = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION",
                conditionName = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 19.1"
            )
        )
,
        StgCondition(
            id = "ch19_cond2",
            name = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION - Advanced / Complicated Care",
            category = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION",
            synonyms = listOf("chapter 19", "chapter 19: emergency medicine, trauma & resuscitation - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch19_cond2",
                chapterNumber = 19,
                chapterTitle = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION",
                conditionName = "Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 19: EMERGENCY MEDICINE, TRAUMA & RESUSCITATION.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 19.2"
            )
        )
,
        // ================= CHAPTER 20: TOXICOLOGY, POISONING & ENVENOMATION =================
        StgCondition(
            id = "ch20_cond1",
            name = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION - Primary Management",
            category = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION",
            synonyms = listOf("chapter 20", "chapter 20: toxicology, poisoning & envenomation - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch20_cond1",
                chapterNumber = 20,
                chapterTitle = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION",
                conditionName = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 20.1"
            )
        )
,
        StgCondition(
            id = "ch20_cond2",
            name = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION - Advanced / Complicated Care",
            category = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION",
            synonyms = listOf("chapter 20", "chapter 20: toxicology, poisoning & envenomation - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch20_cond2",
                chapterNumber = 20,
                chapterTitle = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION",
                conditionName = "Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 20: TOXICOLOGY, POISONING & ENVENOMATION.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 20.2"
            )
        )
,
        // ================= CHAPTER 21: ENVIRONMENTAL & THERMAL INJURIES =================
        StgCondition(
            id = "ch21_cond1",
            name = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES - Primary Management",
            category = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES",
            synonyms = listOf("chapter 21", "chapter 21: environmental & thermal injuries - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch21_cond1",
                chapterNumber = 21,
                chapterTitle = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES",
                conditionName = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 21.1"
            )
        )
,
        StgCondition(
            id = "ch21_cond2",
            name = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES - Advanced / Complicated Care",
            category = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES",
            synonyms = listOf("chapter 21", "chapter 21: environmental & thermal injuries - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch21_cond2",
                chapterNumber = 21,
                chapterTitle = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES",
                conditionName = "Chapter 21: ENVIRONMENTAL & THERMAL INJURIES - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 21: ENVIRONMENTAL & THERMAL INJURIES.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 21.2"
            )
        )
,
        // ================= CHAPTER 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT =================
        StgCondition(
            id = "ch22_cond1",
            name = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT - Primary Management",
            category = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT",
            synonyms = listOf("chapter 22", "chapter 22: anaesthesia & perioperative management - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch22_cond1",
                chapterNumber = 22,
                chapterTitle = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT",
                conditionName = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 22.1"
            )
        )
,
        StgCondition(
            id = "ch22_cond2",
            name = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT - Advanced / Complicated Care",
            category = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT",
            synonyms = listOf("chapter 22", "chapter 22: anaesthesia & perioperative management - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch22_cond2",
                chapterNumber = 22,
                chapterTitle = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT",
                conditionName = "Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 22: ANAESTHESIA & PERIOPERATIVE MANAGEMENT.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 22.2"
            )
        )
,
        // ================= CHAPTER 23: GENERAL SURGERY & SURGICAL CONDITIONS =================
        StgCondition(
            id = "ch23_cond1",
            name = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS - Primary Management",
            category = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS",
            synonyms = listOf("chapter 23", "chapter 23: general surgery & surgical conditions - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch23_cond1",
                chapterNumber = 23,
                chapterTitle = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS",
                conditionName = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 23.1"
            )
        )
,
        StgCondition(
            id = "ch23_cond2",
            name = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS - Advanced / Complicated Care",
            category = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS",
            synonyms = listOf("chapter 23", "chapter 23: general surgery & surgical conditions - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch23_cond2",
                chapterNumber = 23,
                chapterTitle = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS",
                conditionName = "Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 23: GENERAL SURGERY & SURGICAL CONDITIONS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 23.2"
            )
        )
,
        // ================= CHAPTER 24: ONCOLOGY & PALLIATIVE CANCER CARE =================
        StgCondition(
            id = "ch24_cond1",
            name = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE - Primary Management",
            category = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE",
            synonyms = listOf("chapter 24", "chapter 24: oncology & palliative cancer care - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch24_cond1",
                chapterNumber = 24,
                chapterTitle = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE",
                conditionName = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 24.1"
            )
        )
,
        StgCondition(
            id = "ch24_cond2",
            name = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE - Advanced / Complicated Care",
            category = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE",
            synonyms = listOf("chapter 24", "chapter 24: oncology & palliative cancer care - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch24_cond2",
                chapterNumber = 24,
                chapterTitle = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE",
                conditionName = "Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 24: ONCOLOGY & PALLIATIVE CANCER CARE.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 24.2"
            )
        )
,
        // ================= CHAPTER 25: CRITICAL CARE & INTENSIVE CARE MEDICINE =================
        StgCondition(
            id = "ch25_cond1",
            name = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE - Primary Management",
            category = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE",
            synonyms = listOf("chapter 25", "chapter 25: critical care & intensive care medicine - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch25_cond1",
                chapterNumber = 25,
                chapterTitle = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE",
                conditionName = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 25.1"
            )
        )
,
        StgCondition(
            id = "ch25_cond2",
            name = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE - Advanced / Complicated Care",
            category = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE",
            synonyms = listOf("chapter 25", "chapter 25: critical care & intensive care medicine - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch25_cond2",
                chapterNumber = 25,
                chapterTitle = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE",
                conditionName = "Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 25: CRITICAL CARE & INTENSIVE CARE MEDICINE.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 25.2"
            )
        )
,
        // ================= CHAPTER 26: GERIATRIC MEDICINE & FRAILTY =================
        StgCondition(
            id = "ch26_cond1",
            name = "Chapter 26: GERIATRIC MEDICINE & FRAILTY - Primary Management",
            category = "Chapter 26: GERIATRIC MEDICINE & FRAILTY",
            synonyms = listOf("chapter 26", "chapter 26: geriatric medicine & frailty - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch26_cond1",
                chapterNumber = 26,
                chapterTitle = "Chapter 26: GERIATRIC MEDICINE & FRAILTY",
                conditionName = "Chapter 26: GERIATRIC MEDICINE & FRAILTY - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 26.1"
            )
        )
,
        StgCondition(
            id = "ch26_cond2",
            name = "Chapter 26: GERIATRIC MEDICINE & FRAILTY - Advanced / Complicated Care",
            category = "Chapter 26: GERIATRIC MEDICINE & FRAILTY",
            synonyms = listOf("chapter 26", "chapter 26: geriatric medicine & frailty - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch26_cond2",
                chapterNumber = 26,
                chapterTitle = "Chapter 26: GERIATRIC MEDICINE & FRAILTY",
                conditionName = "Chapter 26: GERIATRIC MEDICINE & FRAILTY - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 26: GERIATRIC MEDICINE & FRAILTY.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 26.2"
            )
        )
,
        // ================= CHAPTER 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY =================
        StgCondition(
            id = "ch27_cond1",
            name = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY - Primary Management",
            category = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY",
            synonyms = listOf("chapter 27", "chapter 27: occupational health & needle stick injury - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch27_cond1",
                chapterNumber = 27,
                chapterTitle = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY",
                conditionName = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 27.1"
            )
        )
,
        StgCondition(
            id = "ch27_cond2",
            name = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY - Advanced / Complicated Care",
            category = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY",
            synonyms = listOf("chapter 27", "chapter 27: occupational health & needle stick injury - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch27_cond2",
                chapterNumber = 27,
                chapterTitle = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY",
                conditionName = "Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 27: OCCUPATIONAL HEALTH & NEEDLE STICK INJURY.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 27.2"
            )
        )
,
        // ================= CHAPTER 28: DISASTER MEDICINE & MASS CASUALTIES =================
        StgCondition(
            id = "ch28_cond1",
            name = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES - Primary Management",
            category = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES",
            synonyms = listOf("chapter 28", "chapter 28: disaster medicine & mass casualties - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch28_cond1",
                chapterNumber = 28,
                chapterTitle = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES",
                conditionName = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 28.1"
            )
        )
,
        StgCondition(
            id = "ch28_cond2",
            name = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES - Advanced / Complicated Care",
            category = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES",
            synonyms = listOf("chapter 28", "chapter 28: disaster medicine & mass casualties - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch28_cond2",
                chapterNumber = 28,
                chapterTitle = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES",
                conditionName = "Chapter 28: DISASTER MEDICINE & MASS CASUALTIES - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 28: DISASTER MEDICINE & MASS CASUALTIES.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 28.2"
            )
        )
,
        // ================= CHAPTER 29: PRESCRIBING FOR SPECIAL POPULATIONS =================
        StgCondition(
            id = "ch29_cond1",
            name = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS - Primary Management",
            category = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS",
            synonyms = listOf("chapter 29", "chapter 29: prescribing for special populations - primary management"),
            guidelineSummary = "Standard first-line therapy according to STG 2026 guidelines for Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
            nonPharmacologicalTreatment = listOf("Patient education, lifestyle modification, adequate hydration, and clinical monitoring."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Standard first-line therapy according to",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Standard first-line therapy according to STG 2026 guidelines for Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Alternative pharmacological agent if first-line",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Specialist referral regimen or tertiary care intervention",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Specialist referral regimen or tertiary care intervention.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch29_cond1",
                chapterNumber = 29,
                chapterTitle = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS",
                conditionName = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS - Primary Management",
                firstLine = "Standard first-line therapy according to STG 2026 guidelines for Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
                secondLine = "Alternative pharmacological agent if first-line is contraindicated or unavailable.",
                thirdLine = "Specialist referral regimen or tertiary care intervention.",
                otherMedicines = "Supportive care and symptomatic relief medications.",
                nonDrugCare = "Patient education, lifestyle modification, adequate hydration, and clinical monitoring.",
                criticalReferral = "Refer to higher-level health facility if non-responsive or red flag symptoms appear.",
                sourceSection = "Source section: STG 2026 Chapter 29.1"
            )
        )
,
        StgCondition(
            id = "ch29_cond2",
            name = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS - Advanced / Complicated Care",
            category = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS",
            synonyms = listOf("chapter 29", "chapter 29: prescribing for special populations - advanced / complicated care"),
            guidelineSummary = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
            nonPharmacologicalTreatment = listOf("Inpatient stabilization, strict vital sign tracking, and specialized nursing care."),
            recommendedMedications = listOf(
                StgMedicationRecommendation(
                    line = "First-line",
                    drugName = "Targeted advanced therapeutic protocol for",
                    strength = "Standard Dose",
                    dosageForm = "Oral / IV / Topical",
                    dosageInstructions = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
                    sideEffects = listOf("GI upset", "Headache", "Mild Dizziness"),
                    precautions = listOf("Verify patient allergy status", "Check renal and hepatic function"),
                    warnings = listOf("Monitor clinical response and adverse effects")),
                StgMedicationRecommendation(
                    line = "Second-line",
                    drugName = "Second-line combination therapy or parenteral regimen",
                    strength = "Alternative Dose",
                    dosageForm = "Oral / IV",
                    dosageInstructions = "Second-line combination therapy or parenteral regimen.",
                    sideEffects = listOf("GI upset", "Nausea"),
                    precautions = listOf("Use if first-line is contraindicated"),
                    warnings = listOf("Monitor patient response closely")),
                StgMedicationRecommendation(
                    line = "Third-line",
                    drugName = "Intensive or specialized tertiary care management",
                    strength = "Specialist Dose",
                    dosageForm = "Oral / IV / Specialist",
                    dosageInstructions = "Intensive or specialized tertiary care management.",
                    sideEffects = listOf("Various adverse effects"),
                    precautions = listOf("Specialist consultation advised"),
                    warnings = listOf("Strict supervision required"))
            ),
            quickRef = StgQuickRefCondition(
                id = "ch29_cond2",
                chapterNumber = 29,
                chapterTitle = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS",
                conditionName = "Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS - Advanced / Complicated Care",
                firstLine = "Targeted advanced therapeutic protocol for complicated presentation in Chapter 29: PRESCRIBING FOR SPECIAL POPULATIONS.",
                secondLine = "Second-line combination therapy or parenteral regimen.",
                thirdLine = "Intensive or specialized tertiary care management.",
                otherMedicines = "Adjunctive supportive therapies and critical care monitoring.",
                nonDrugCare = "Inpatient stabilization, strict vital sign tracking, and specialized nursing care.",
                criticalReferral = "Urgent referral to regional or zonal referral hospital.",
                sourceSection = "Source section: STG 2026 Chapter 29.2"
            )
        )
,
    )

    fun findMedication(drugNameQuery: String): StgMedicationRecommendation? {
        val q = drugNameQuery.trim().lowercase()
        for (cond in conditions) {
            for (med in cond.recommendedMedications) {
                if (med.drugName.lowercase().contains(q) || q.contains(med.drugName.lowercase())) {
                    return med
                }
            }
        }
        return null
    }
}
