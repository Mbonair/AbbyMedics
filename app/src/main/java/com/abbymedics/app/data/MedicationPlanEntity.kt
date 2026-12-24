package com.abbymedics.app.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "demo_medications")
data class MedicationPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val strength: String,
    val sampleTimesCsv: String,
    val isArchived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val startDateKey: String = "",
    @ColumnInfo(defaultValue = "NULL") val courseDurationDays: Int? = null,
    @ColumnInfo(defaultValue = "'MON,TUE,WED,THU,FRI,SAT,SUN'")
    val scheduledDaysCsv: String = ALL_WEEKDAY_CODES_CSV,
    @ColumnInfo(defaultValue = "''")
    val exampleDoseText: String = "",
    @ColumnInfo(defaultValue = "''")
    val exampleForm: String = "",
    @ColumnInfo(defaultValue = "''")
    val exampleRoute: String = "",
    @ColumnInfo(defaultValue = "'PATIENT_ENTERED'")
    val planOrigin: String = PLAN_ORIGIN_PATIENT_ENTERED,
    @ColumnInfo(defaultValue = "'UNVERIFIED'")
    val reviewStatus: String = PLAN_REVIEW_UNVERIFIED,
    @ColumnInfo(defaultValue = "''")
    val diagnosedCondition: String = "",
    @ColumnInfo(defaultValue = "''")
    val conditionStgCode: String = "",
    @ColumnInfo(defaultValue = "NULL")
    val conditionStgPrintedPage: Int? = null,
    @ColumnInfo(defaultValue = "NULL")
    val conditionStgPdfPage: Int? = null
)

@Dao
interface MedicationPlanDao {
    @Query("SELECT * FROM demo_medications ORDER BY isArchived ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<MedicationPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(plan: MedicationPlanEntity): Long

    @Update
    suspend fun update(plan: MedicationPlanEntity)

    @Delete
    suspend fun delete(plan: MedicationPlanEntity)
}

fun MedicationPlanEntity.sampleTimes(): List<String> =
    sampleTimesCsv.split(',').map(String::trim).filter(String::isNotEmpty)

internal const val ALL_WEEKDAY_CODES_CSV = "MON,TUE,WED,THU,FRI,SAT,SUN"
internal const val PLAN_ORIGIN_PATIENT_ENTERED = "PATIENT_ENTERED"
internal const val PLAN_REVIEW_UNVERIFIED = "UNVERIFIED"
