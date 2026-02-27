package com.example.sma35

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.roundToInt

// This class is used to get the device orientation
class OrientationSensor(
    context: Context,
    private val onOrientationChanged: (pitch: Int, roll: Int, yaw: Int) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    fun start() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val orientationAngles = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientationAngles)

            val yaw = (Math.toDegrees(orientationAngles[0].toDouble())).roundToInt()
            val pitch = (Math.toDegrees(orientationAngles[1].toDouble())).roundToInt()
            val roll = (Math.toDegrees(orientationAngles[2].toDouble())).roundToInt()

            onOrientationChanged(pitch, roll, yaw)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}