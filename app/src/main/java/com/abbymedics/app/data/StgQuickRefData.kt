package com.abbymedics.app.data

object StgQuickRefData {
    val emergencyConditions = listOf(
        StgQuickRefCondition(
            id = "em_airway_obstruction",
            chapterNumber = 1,
            chapterTitle = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
            conditionName = "Airway obstruction (primary survey)",
            firstLine = "Not specified in this chapter.",
            secondLine = "Not specified in this chapter.",
            thirdLine = "Not specified in this chapter.",
            otherMedicines = "None stated.",
            nonDrugCare = "Assess airway for obstruction; positioning, chin lift or jaw thrust (use jaw thrust if suspect cervical spine injury); suction secretions; use airway adjuncts (oropharyngeal or nasopharyngeal airway); consider advanced airway (endotracheal intubation, surgical airway); use video laryngoscopy when available; reassess after interventions.",
            criticalReferral = "Some patients may require advanced airway devices; attend in resuscitation room if compromised airway.",
            sourceSection = "Source section: 1.1 The Concept of Emergency Care and Resuscitation"
        ),
        StgQuickRefCondition(
            id = "em_breathing_compromise",
            chapterNumber = 1,
            chapterTitle = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
            conditionName = "Breathing compromise / respiratory distress",
            firstLine = "Give oxygen when SpO2 <92% or patient is dyspneic; route: nasal prong, simple face mask, non-rebreather mask or Ambu bag as indicated.",
            secondLine = "Advanced interventions include mechanical ventilation or CPAP/BiPAP for persistent distress despite oxygen.",
            thirdLine = "Intubation and mechanical ventilation for respiratory failure despite NIV.",
            otherMedicines = "None stated in this section (treatment depends on underlying cause; refer to respiratory chapter).",
            nonDrugCare = "Assess breathing (tachypnea, cyanosis, abnormal sounds); position patient comfortably; allow patient to assume most comfortable position; give oxygen; monitor vitals.",
            criticalReferral = "Refer to higher facility if definitive care needed.",
            sourceSection = "Source section: 1.1 The Concept of Emergency Care and Resuscitation; 1.5 Approach to Stridor; 1.7 Approach to dyspnea; 1.13 Pulmonary Edema"
        ),
        StgQuickRefCondition(
            id = "em_circulatory_shock",
            chapterNumber = 1,
            chapterTitle = "Chapter 1: APPROACH TO PATIENTS WITH EMERGENCY CONDITIONS",
            conditionName = "Circulatory shock (initial management)",
            firstLine = "Establish two large-bore IV cannula and give IV crystalloids bolus: Adults 2 litres; Pediatrics 20ml/kg (repeat as needed).",
            secondLine = "If hypotension persists after two boluses (4 L adults or 40 ml/kg pediatrics), give inotropes/vasopressors (refer to sepsis section).",
            thirdLine = "Transfuse blood/plasma expanders in hemorrhagic shock; use blood products 1:1:1 if ongoing indication.",
            otherMedicines = "Sodium chloride 0.9% (IV) Adults 2 litres; sodium lactate compound (Ringer's lactate) Adults 2000 ml, Pediatrics 20 ml/kg; inotropes: dobutamine IV 2-20 mcg/kg/min; norepinephrine IV 5-20 mcg/min; dopamine IV 1-50 mcg/kg/min (type depends on shock cause).",
            nonDrugCare = "Perform ABCs, assess pulse <=10 seconds, monitor perfusion signs; limit fluids in suspected heart failure, renal failure or malnourished children; establish IV/IO access; reassess after fluids.",
            criticalReferral = "Refer urgently to higher-level facility if cause not controlled; avoid IV fluids in cardiogenic shock (maintain IV line).",
            sourceSection = "Source section: 1.1 The Concept of Emergency Care and Resuscitation; 1.14 Approach to Shock"
        )
    )
}
