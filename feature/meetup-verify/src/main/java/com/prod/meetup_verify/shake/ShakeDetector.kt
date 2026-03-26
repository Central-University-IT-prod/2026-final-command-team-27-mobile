package com.prod.meetup_verify.shake

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.prod.designkit.tokens.ComponentDefaults
import kotlin.math.sqrt

class ShakeDetector(
    private val onShakingChanged: (isShaking: Boolean) -> Unit
) : SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var shakeStartTime = 0L
    private var lastShakeTime = 0L
    private var isCurrentlyShaking = false

    fun start(context: Context) {
        val manager =
            context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager = manager

        val accelerometer =
            manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return

        manager.registerListener(
            this,
            accelerometer,
            ComponentDefaults.ShakeHandshake.shakeSampleIntervalUs
        )
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
        sensorManager = null
        resetState()
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude =
            sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
        val now = System.currentTimeMillis()

        if (magnitude > ComponentDefaults.ShakeHandshake.shakeThreshold) {
            lastShakeTime = now

            if (!isCurrentlyShaking) {
                shakeStartTime = now
                isCurrentlyShaking = true
                onShakingChanged(true)
            }
        } else if (isCurrentlyShaking) {
            val gapMs = now - lastShakeTime
            if (gapMs > SHAKE_GAP_TOLERANCE_MS) {
                isCurrentlyShaking = false
                shakeStartTime = 0L
                onShakingChanged(false)
            }
        }
    }

    fun elapsedMs(): Long {
        if (!isCurrentlyShaking || shakeStartTime == 0L) return 0L
        return System.currentTimeMillis() - shakeStartTime
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun resetState() {
        if (isCurrentlyShaking) {
            isCurrentlyShaking = false
            onShakingChanged(false)
        }
        shakeStartTime = 0L
        lastShakeTime = 0L
    }

    companion object {
        private const val SHAKE_GAP_TOLERANCE_MS = 400L
    }
}
