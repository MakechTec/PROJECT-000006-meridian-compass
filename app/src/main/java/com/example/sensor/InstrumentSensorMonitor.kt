package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SensorTelemetry(
    val headingDegrees: Float = 0f,
    val hasCompassSensor: Boolean = false,
    val tiltXDegrees: Float = 0f,
    val tiltYDegrees: Float = 0f,
    val hasTiltSensor: Boolean = false,
)

class InstrumentSensorMonitor(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager =
        appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val rotationVectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometerSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometerSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)

    private val useRotationVector = rotationVectorSensor != null
    private val useGravitySensor = gravitySensor != null

    private val hasCompass =
        useRotationVector || (accelerometerSensor != null && magnetometerSensor != null)
    private val hasTilt = useGravitySensor || accelerometerSensor != null

    private val _telemetry = MutableStateFlow(
        SensorTelemetry(
            hasCompassSensor = hasCompass,
            hasTiltSensor = hasTilt
        )
    )
    val telemetry: StateFlow<SensorTelemetry> = _telemetry.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val lastAccel = FloatArray(3)
    private val lastMag = FloatArray(3)
    private var hasAccelSample = false
    private var hasMagSample = false

    private val filteredGravity = FloatArray(3)
    private var hasFilteredGravity = false
    private var hasHeadingSample = false
    private var isListening = false

    fun start() {
        if (isListening || sensorManager == null) return
        isListening = true

        if (useRotationVector) {
            sensorManager.registerListener(
                this,
                rotationVectorSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        } else if (accelerometerSensor != null && magnetometerSensor != null) {
            sensorManager.registerListener(
                this,
                accelerometerSensor,
                SensorManager.SENSOR_DELAY_UI
            )
            sensorManager.registerListener(
                this,
                magnetometerSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        if (useGravitySensor) {
            sensorManager.registerListener(
                this,
                gravitySensor,
                SensorManager.SENSOR_DELAY_UI
            )
        } else if (accelerometerSensor != null && useRotationVector) {
            // Register accelerometer for tilt if rotation vector handled compass
            sensorManager.registerListener(
                this,
                accelerometerSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun stop() {
        if (!isListening || sensorManager == null) return
        isListening = false
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                updateHeadingFromMatrix()
            }

            Sensor.TYPE_GRAVITY -> {
                updateTiltFromVector(event.values[0], event.values[1], event.values[2])
            }

            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, lastAccel, 0, 3)
                hasAccelSample = true

                if (!useRotationVector && hasMagSample) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                        updateHeadingFromMatrix()
                    }
                }

                if (!useGravitySensor) {
                    val alpha = 0.16f
                    if (!hasFilteredGravity) {
                        System.arraycopy(event.values, 0, filteredGravity, 0, 3)
                        hasFilteredGravity = true
                    } else {
                        filteredGravity[0] += alpha * (event.values[0] - filteredGravity[0])
                        filteredGravity[1] += alpha * (event.values[1] - filteredGravity[1])
                        filteredGravity[2] += alpha * (event.values[2] - filteredGravity[2])
                    }
                    updateTiltFromVector(
                        filteredGravity[0],
                        filteredGravity[1],
                        filteredGravity[2]
                    )
                }
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, lastMag, 0, 3)
                hasMagSample = true
                if (!useRotationVector && hasAccelSample) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                        updateHeadingFromMatrix()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun updateHeadingFromMatrix() {
        val displayRotation = currentDisplayRotation()
        val matrixToUse = when (displayRotation) {
            Surface.ROTATION_90 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_Y,
                    SensorManager.AXIS_MINUS_X,
                    remappedMatrix
                )
                remappedMatrix
            }

            Surface.ROTATION_180 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_X,
                    SensorManager.AXIS_MINUS_Y,
                    remappedMatrix
                )
                remappedMatrix
            }

            Surface.ROTATION_270 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_Y,
                    SensorManager.AXIS_X,
                    remappedMatrix
                )
                remappedMatrix
            }

            else -> rotationMatrix
        }

        SensorManager.getOrientation(matrixToUse, orientationAngles)
        val azimuthDeg = InstrumentMath.normalizeHeadingDegrees(
            Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        )
        _telemetry.update { state ->
            val smoothed = if (!hasHeadingSample) {
                hasHeadingSample = true
                azimuthDeg
            } else {
                InstrumentMath.smoothAngleDegrees(state.headingDegrees, azimuthDeg, alpha = 0.22f)
            }
            state.copy(headingDegrees = smoothed)
        }
    }

    private fun updateTiltFromVector(gx: Float, gy: Float, gz: Float) {
        val (rawX, rawY) = when (currentDisplayRotation()) {
            Surface.ROTATION_90 -> InstrumentMath.computeTiltDegrees(-gy, gx, gz)
            Surface.ROTATION_180 -> InstrumentMath.computeTiltDegrees(-gx, -gy, gz)
            Surface.ROTATION_270 -> InstrumentMath.computeTiltDegrees(gy, -gx, gz)
            else -> InstrumentMath.computeTiltDegrees(gx, gy, gz)
        }
        _telemetry.update { state ->
            state.copy(
                tiltXDegrees = rawX,
                tiltYDegrees = rawY
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun currentDisplayRotation(): Int {
        val windowManager =
            appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        return windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
    }
}
