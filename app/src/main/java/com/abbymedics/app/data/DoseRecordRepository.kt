package com.abbymedics.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class DoseRecordRepository(
    private val doseRecordDao: DemoDoseRecordDao
) {
    val doseRecords: Flow<List<DemoDoseRecord>> = doseRecordDao.observeAll()

    suspend fun clearDemoHistory() {
        doseRecordDao.deleteAll()
    }

    suspend fun undoDemoDose(record: DemoDoseRecord) {
        doseRecordDao.delete(record.medicationId, record.localDateKey, record.scheduledTime)
    }

    suspend fun changeDemoDoseOutcome(record: DemoDoseRecord, outcome: String) {
        if (
            outcome != DOSE_OUTCOME_TAKEN &&
            outcome != DOSE_OUTCOME_NOT_TAKEN &&
            outcome != DOSE_OUTCOME_SKIPPED
        ) return
        doseRecordDao.updateOutcome(
            medicationId = record.medicationId,
            localDateKey = record.localDateKey,
            scheduledTime = record.scheduledTime,
            outcome = outcome,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun recordDemoDose(
        medication: MedicationPlanEntity,
        scheduledTime: String,
        outcome: String = DOSE_OUTCOME_TAKEN
    ) {
        if (
            outcome != DOSE_OUTCOME_TAKEN &&
            outcome != DOSE_OUTCOME_NOT_TAKEN &&
            outcome != DOSE_OUTCOME_SKIPPED
        ) return
        val recordedAt = System.currentTimeMillis()
        doseRecordDao.insert(
            DemoDoseRecord(
                medicationId = medication.id,
                localDateKey = SimpleDateFormat(DATE_KEY_PATTERN, Locale.US)
                    .format(Date(recordedAt)),
                scheduledTime = scheduledTime,
                medicationName = medication.name,
                recordedAtMillis = recordedAt,
                outcome = outcome
            )
        )
    }

    companion object {
        private const val DATE_KEY_PATTERN = "yyyy-MM-dd"
    }
}
