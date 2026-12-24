package com.abbymedics.app

import android.content.Context

internal data class ExerciseTimerSession(
    val startedAtMillis: Long,
    val endsAtMillis: Long,
    val goalMinutes: Int,
    val dateKey: String
)

internal data class WeightCheckIn(
    val dateKey: String,
    val weightKg: Float
)

internal object ActivityWellnessPreferences {
    private const val PREFS_NAME = "abby_activity_wellness"
    private const val KEY_STEP_GOAL = "step_goal"
    private const val KEY_SENSOR_DATE = "sensor_date"
    private const val KEY_SENSOR_TOTAL = "sensor_total"
    private const val KEY_STEP_NOTIFICATION_MILESTONE = "step_notification_milestone"
    private const val KEY_MOVEMENT_BREAK_GOAL = "movement_break_goal"

    private const val KEY_EXERCISE_TIMER_STARTED = "exercise_timer_started"
    private const val KEY_EXERCISE_TIMER_ENDS = "exercise_timer_ends"
    private const val KEY_EXERCISE_TIMER_GOAL = "exercise_timer_goal"
    private const val KEY_EXERCISE_TIMER_DATE = "exercise_timer_date"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun stepGoal(context: Context): Int = prefs(context).getInt(KEY_STEP_GOAL, 10_000)

    fun setStepGoal(context: Context, goal: Int) {
        prefs(context).edit().putInt(KEY_STEP_GOAL, goal).apply()
    }

    fun stepsForDate(context: Context, dateKey: String): Int =
        prefs(context).getInt("steps_$dateKey", 0)

    /** TYPE_STEP_COUNTER is cumulative since reboot; keep a local per-day difference. */
    fun updateStepsFromSensor(context: Context, dateKey: String, sensorTotal: Long): Int {
        val prefs = prefs(context)
        val savedDate = prefs.getString(KEY_SENSOR_DATE, "") ?: ""
        val savedTotal = prefs.getLong(KEY_SENSOR_TOTAL, -1L)
        val previousToday = prefs.getInt("steps_$dateKey", 0)
        val nextToday = when {
            savedDate != dateKey || savedTotal < 0L -> 0
            sensorTotal < savedTotal -> previousToday // Sensor reset after a device restart.
            else -> (previousToday + (sensorTotal - savedTotal)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }
        prefs.edit()
            .putInt("steps_$dateKey", nextToday)
            .putString(KEY_SENSOR_DATE, dateKey)
            .putLong(KEY_SENSOR_TOTAL, sensorTotal)
            .apply()
        return nextToday
    }

    fun shouldNotifyStepMilestone(context: Context, dateKey: String, steps: Int): Boolean {
        val prefs = prefs(context)
        val previousDate = prefs.getString("step_notification_date", "") ?: ""
        val previousMilestone = if (previousDate == dateKey) {
            prefs.getInt(KEY_STEP_NOTIFICATION_MILESTONE, 0)
        } else 0
        val currentMilestone = steps / 1_000
        if (currentMilestone <= previousMilestone) return false
        prefs.edit()
            .putString("step_notification_date", dateKey)
            .putInt(KEY_STEP_NOTIFICATION_MILESTONE, currentMilestone)
            .apply()
        return currentMilestone > 0
    }

    fun waterForDate(context: Context, dateKey: String): Int =
        prefs(context).getInt("water_ml_$dateKey", 0)

    fun setWaterForDate(context: Context, dateKey: String, amountMl: Int) {
        prefs(context).edit().putInt("water_ml_$dateKey", amountMl.coerceAtLeast(0)).apply()
    }

    fun waterGoalMl(context: Context): Int = prefs(context).getInt("water_goal_ml", 0)

    fun setWaterGoalMl(context: Context, goalMl: Int) {
        prefs(context).edit().putInt("water_goal_ml", goalMl.coerceAtLeast(0)).apply()
    }

    fun movementBreakGoal(context: Context): Int = prefs(context).getInt(KEY_MOVEMENT_BREAK_GOAL, 3).coerceIn(1, 20)

    fun setMovementBreakGoal(context: Context, goal: Int) {
        prefs(context).edit().putInt(KEY_MOVEMENT_BREAK_GOAL, goal.coerceIn(1, 20)).apply()
    }

    fun movementBreaksForDate(context: Context, dateKey: String): Int =
        prefs(context).getInt("movement_breaks_$dateKey", 0)

    fun addMovementBreakForDate(context: Context, dateKey: String): Int {
        val prefs = prefs(context)
        val key = "movement_breaks_$dateKey"
        val updatedCount = (prefs.getInt(key, 0) + 1).coerceAtMost(1_000)
        prefs.edit().putInt(key, updatedCount).apply()
        return updatedCount
    }

    fun weightCheckIns(context: Context): List<WeightCheckIn> {
        val prefix = "weight_kg_"
        return prefs(context).all.mapNotNull { (key, value) ->
            if (!key.startsWith(prefix) || value !is Float || !value.isFinite() || value <= 0f) return@mapNotNull null
            WeightCheckIn(dateKey = key.removePrefix(prefix), weightKg = value)
        }.sortedBy { it.dateKey }.takeLast(30)
    }

    fun saveWeightCheckIn(context: Context, dateKey: String, weightKg: Float) {
        if (!weightKg.isFinite() || weightKg <= 0f) return
        prefs(context).edit().putFloat("weight_kg_$dateKey", weightKg).apply()
    }

    fun exerciseGoalMinutes(context: Context): Int = prefs(context).getInt("exercise_goal_minutes", 30)

    fun setExerciseGoalMinutes(context: Context, goal: Int) {
        prefs(context).edit().putInt("exercise_goal_minutes", goal).apply()
    }

    fun exerciseMinutesForDate(context: Context, dateKey: String): Int =
        prefs(context).getInt("exercise_minutes_$dateKey", 0)

    private fun addExerciseMinutes(context: Context, dateKey: String, minutes: Int) {
        if (minutes <= 0) return
        val prefs = prefs(context)
        val key = "exercise_minutes_$dateKey"
        prefs.edit().putInt(key, (prefs.getInt(key, 0) + minutes).coerceAtMost(1_440)).apply()
    }

    fun activeExerciseTimer(context: Context): ExerciseTimerSession? {
        val prefs = prefs(context)
        val started = prefs.getLong(KEY_EXERCISE_TIMER_STARTED, 0L)
        val ends = prefs.getLong(KEY_EXERCISE_TIMER_ENDS, 0L)
        if (started <= 0L || ends <= started) return null
        return ExerciseTimerSession(
            startedAtMillis = started,
            endsAtMillis = ends,
            goalMinutes = prefs.getInt(KEY_EXERCISE_TIMER_GOAL, 0),
            dateKey = prefs.getString(KEY_EXERCISE_TIMER_DATE, "") ?: ""
        )
    }

    fun startExerciseTimer(context: Context, dateKey: String, goalMinutes: Int, nowMillis: Long) {
        prefs(context).edit()
            .putLong(KEY_EXERCISE_TIMER_STARTED, nowMillis)
            .putLong(KEY_EXERCISE_TIMER_ENDS, nowMillis + goalMinutes * 60_000L)
            .putInt(KEY_EXERCISE_TIMER_GOAL, goalMinutes)
            .putString(KEY_EXERCISE_TIMER_DATE, dateKey)
            .apply()
    }

    /** Finishes an expired or stopped timer once and records whole minutes on its start date. */
    fun finishExerciseTimer(context: Context, nowMillis: Long, forceStop: Boolean): Int {
        val session = activeExerciseTimer(context) ?: return 0
        if (!forceStop && nowMillis < session.endsAtMillis) return 0
        val elapsedMinutes = if (forceStop) {
            ((nowMillis - session.startedAtMillis) / 60_000L).toInt()
                .coerceIn(0, session.goalMinutes)
        } else session.goalMinutes
        addExerciseMinutes(context, session.dateKey, elapsedMinutes)
        prefs(context).edit()
            .remove(KEY_EXERCISE_TIMER_STARTED)
            .remove(KEY_EXERCISE_TIMER_ENDS)
            .remove(KEY_EXERCISE_TIMER_GOAL)
            .remove(KEY_EXERCISE_TIMER_DATE)
            .apply()
        return elapsedMinutes
    }
}
