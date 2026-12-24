package com.abbymedics.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [DemoDoseRecord::class, MedicationPlanEntity::class, MenstrualLogEntity::class],
    version = 12,
    exportSchema = false
)
abstract class AbbyMedicsDatabase : RoomDatabase() {
    abstract fun doseRecordDao(): DemoDoseRecordDao
    abstract fun medicationPlanDao(): MedicationPlanDao
    abstract fun menstrualLogDao(): MenstrualLogDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createMedicationTable(db, includeCourseFields = false)
                db.execSQL(
                    """
                    CREATE TABLE demo_dose_records_new (
                        medicationId INTEGER NOT NULL,
                        localDateKey TEXT NOT NULL,
                        scheduledTime TEXT NOT NULL,
                        medicationName TEXT NOT NULL,
                        recordedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(medicationId, localDateKey, scheduledTime)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO demo_dose_records_new
                    (medicationId, localDateKey, scheduledTime, medicationName, recordedAtMillis)
                    SELECT 1, localDateKey, scheduledTime, medicationName, recordedAtMillis
                    FROM demo_dose_records
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE demo_dose_records")
                db.execSQL("ALTER TABLE demo_dose_records_new RENAME TO demo_dose_records")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN startDateKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN courseDurationDays INTEGER DEFAULT NULL")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE demo_dose_records ADD COLUMN outcome TEXT NOT NULL DEFAULT 'TAKEN'"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE demo_dose_records ADD COLUMN outcomeUpdatedAtMillis INTEGER"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN scheduledDaysCsv TEXT NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT,SUN'"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN exampleDoseText TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN exampleForm TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN exampleRoute TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN planOrigin TEXT NOT NULL DEFAULT 'PATIENT_ENTERED'"
                )
                db.execSQL(
                    "ALTER TABLE demo_medications ADD COLUMN reviewStatus TEXT NOT NULL DEFAULT 'UNVERIFIED'"
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS menstrual_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startDateKey TEXT NOT NULL,
                        cycleLengthDays INTEGER NOT NULL DEFAULT 28,
                        periodLengthDays INTEGER NOT NULL DEFAULT 5,
                        flowIntensity TEXT NOT NULL DEFAULT 'Medium',
                        symptoms TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        loggedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Preserve all existing medication plans and dose records during upgrades.
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE demo_medications SET isArchived = 1, reviewStatus = 'UNVERIFIED' " +
                        "WHERE planOrigin = 'STG_GUIDELINE'"
                )
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN diagnosedCondition TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN conditionStgCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN conditionStgPrintedPage INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE demo_medications ADD COLUMN conditionStgPdfPage INTEGER DEFAULT NULL")
            }
        }

        private val seedStarterPlan = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                createMedicationTable(
                    db,
                    includeCourseFields = true,
                    includeScheduleDays = true,
                    includePlanDetails = true,
                    includeReviewFields = true,
                    includeConditionFields = true
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS menstrual_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startDateKey TEXT NOT NULL,
                        cycleLengthDays INTEGER NOT NULL DEFAULT 28,
                        periodLengthDays INTEGER NOT NULL DEFAULT 5,
                        flowIntensity TEXT NOT NULL DEFAULT 'Medium',
                        symptoms TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        loggedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }

        }

        @Volatile
        private var instance: AbbyMedicsDatabase? = null

        fun getInstance(context: Context): AbbyMedicsDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AbbyMedicsDatabase::class.java,
                    "abby_medics_demo.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12
                    )
                    .addCallback(seedStarterPlan)
                    .build()
                    .also { instance = it }
            }

        private fun createMedicationTable(
            db: SupportSQLiteDatabase,
            includeCourseFields: Boolean,
            includeScheduleDays: Boolean = false,
            includePlanDetails: Boolean = false,
            includeReviewFields: Boolean = false,
            includeConditionFields: Boolean = false
        ) {
            val courseColumns = if (includeCourseFields) {
                ", startDateKey TEXT NOT NULL DEFAULT '', courseDurationDays INTEGER DEFAULT NULL"
            } else {
                ""
            }
            val scheduleDaysColumn = if (includeScheduleDays) {
                ", scheduledDaysCsv TEXT NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT,SUN'"
            } else {
                ""
            }
            val planDetailsColumns = if (includePlanDetails) {
                ", exampleDoseText TEXT NOT NULL DEFAULT '', exampleForm TEXT NOT NULL DEFAULT '', exampleRoute TEXT NOT NULL DEFAULT ''"
            } else {
                ""
            }
            val reviewColumns = if (includeReviewFields) {
                ", planOrigin TEXT NOT NULL DEFAULT 'PATIENT_ENTERED', reviewStatus TEXT NOT NULL DEFAULT 'UNVERIFIED'"
            } else {
                ""
            }
            val conditionColumns = if (includeConditionFields) {
                ", diagnosedCondition TEXT NOT NULL DEFAULT '', conditionStgCode TEXT NOT NULL DEFAULT '', conditionStgPrintedPage INTEGER DEFAULT NULL, conditionStgPdfPage INTEGER DEFAULT NULL"
            } else {
                ""
            }
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS demo_medications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    strength TEXT NOT NULL,
                    sampleTimesCsv TEXT NOT NULL,
                    isArchived INTEGER NOT NULL,
                    createdAtMillis INTEGER NOT NULL$courseColumns$scheduleDaysColumn$planDetailsColumns$reviewColumns$conditionColumns
                )
                """.trimIndent()
            )
        }

        private fun insertStarterPlan(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO demo_medications
                (id, name, strength, sampleTimesCsv, isArchived, createdAtMillis)
                VALUES (1, ?, ?, ?, 0, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    DemoMedication.DISPLAY_NAME,
                    "",
                    DemoMedication.SAMPLE_TIMES.joinToString(","),
                    System.currentTimeMillis()
                )
            )
        }
    }
}
