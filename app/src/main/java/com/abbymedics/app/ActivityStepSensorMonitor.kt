package com.abbymedics.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Registers while the app is in the foreground so progress can update from any tab. */
internal object ActivityStepSensorMonitor {
    private var manager: SensorManager? = null
    private var listener: SensorEventListener? = null

    @Synchronized
    fun start(context: Context) {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        if (listener != null) return

        val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return
        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val sensorTotal = event.values.firstOrNull()?.toLong() ?: return
                val dateKey = activityDateKey()
                val steps = ActivityWellnessPreferences.updateStepsFromSensor(
                    appContext,
                    dateKey,
                    sensorTotal
                )
                if (ActivityWellnessPreferences.shouldNotifyStepMilestone(appContext, dateKey, steps)) {
                    ActivityProgressNotifications.postStepProgress(
                        appContext,
                        steps,
                        ActivityWellnessPreferences.stepGoal(appContext)
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensorManager.registerListener(sensorListener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)) {
            manager = sensorManager
            listener = sensorListener
        }
    }

    @Synchronized
    fun stop() {
        val activeManager = manager
        val activeListener = listener
        if (activeManager != null && activeListener != null) {
            activeManager.unregisterListener(activeListener)
        }
        manager = null
        listener = null
    }
}
