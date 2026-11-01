package com.abbymedics.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "menstrual_logs")
data class MenstrualLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDateKey: String, // e.g. "2026-10-01"
    val cycleLengthDays: Int = 28,
    val periodLengthDays: Int = 5,
    val flowIntensity: String = "Medium", // Light, Medium, Heavy
    val symptoms: String = "", // Cramps, Headache, Fatigue, Mood swings, etc.
    val notes: String = "",
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface MenstrualLogDao {
    @Query("SELECT * FROM menstrual_logs ORDER BY startDateKey DESC")
    fun observeAll(): Flow<List<MenstrualLogEntity>>

    @Insert
    suspend fun insert(log: MenstrualLogEntity)

    @Update
    suspend fun update(log: MenstrualLogEntity)

    @Delete
    suspend fun delete(log: MenstrualLogEntity)
}
