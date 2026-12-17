package com.vedic.clock.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Tiny holder for smoothed device tilt, in roughly [-1f, 1f] per axis.
 * x = left/right tilt, y = forward/back tilt.
 */
class DeviceTiltState {
    var x by mutableFloatStateOf(0f)
        internal set
    var y by mutableFloatStateOf(0f)
        internal set
}

/**
 * Reads the accelerometer and exposes a low-pass-filtered tilt value for
 * TIER 2 parallax effects (layers drifting at different rates as the
 * phone tilts). Falls back silently to (0,0) if no accelerometer exists,
 * e.g. on an emulator without sensor support.
 */
@Composable
fun rememberDeviceTilt(): DeviceTiltState {
    val context = LocalContext.current
    val state = remember { DeviceTiltState() }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // Low-pass filter to avoid jittery motion.
                val alpha = 0.12f
                val rawX = (event.values[0] / SensorManager.GRAVITY_EARTH).coerceIn(-1f, 1f)
                val rawY = (event.values[1] / SensorManager.GRAVITY_EARTH).coerceIn(-1f, 1f)
                state.x += alpha * (rawX - state.x)
                state.y += alpha * (rawY - state.y)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return state
}
