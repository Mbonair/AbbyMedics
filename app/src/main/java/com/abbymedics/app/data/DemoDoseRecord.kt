package com.abbymedics.app.data

import androidx.room.Dao
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "demo_dose_records",
    primaryKeys = ["medicationId", "localDateKey", "scheduledTime"]
)
data class DemoDoseRecord(
    val medicationId: Long,
    val localDateKey: String,
    val scheduledTime: String,
    val medicationName: String,
    val recordedAtMillis: Long,
    @ColumnInfo(defaultValue = "'TAKEN'")
    val outcome: String = DOSE_OUTCOME_TAKEN,
    val outcomeUpdatedAtMillis: Long? = null
)

internal const val DOSE_OUTCOME_TAKEN = "TAKEN"
internal const val DOSE_OUTCOME_NOT_TAKEN = "NOT_TAKEN"
internal const val DOSE_OUTCOME_SKIPPED = "SKIPPED"
internal const val DOSE_OUTCOME_MISSED = "MISSED"

@Dao
interface DemoDoseRecordDao {
    @Query("SELECT * FROM demo_dose_records ORDER BY recordedAtMillis DESC")
    fun observeAll(): Flow<List<DemoDoseRecord>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: DemoDoseRecord): Long

    @Query("DELETE FROM demo_dose_records WHERE medicationId = :medicationId")
    suspend fun deleteForMedication(medicationId: Long)

    @Query("DELETE FROM demo_dose_records")
    suspend fun deleteAll()

    @Query("DELETE FROM demo_dose_records WHERE medicationId = :medicationId AND localDateKey = :localDateKey AND scheduledTime = :scheduledTime")
    suspend fun delete(medicationId: Long, localDateKey: String, scheduledTime: String)

    @Query("UPDATE demo_dose_records SET outcome = :outcome, outcomeUpdatedAtMillis = :updatedAtMillis WHERE medicationId = :medicationId AND localDateKey = :localDateKey AND scheduledTime = :scheduledTime")
    suspend fun updateOutcome(
        medicationId: Long,
        localDateKey: String,
        scheduledTime: String,
        outcome: String,
        updatedAtMillis: Long
    )
}
