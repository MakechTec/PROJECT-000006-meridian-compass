package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sensor.InstrumentMath
import com.example.sensor.InstrumentSensorMonitor
import com.example.sensor.LocationMonitor
import com.example.sensor.LocationState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InstrumentUiState(
    val headingDegrees: Float = 0f,
    val cardinal: String = "N",
    val hasCompassSensor: Boolean = true,
    val tiltXDegrees: Float = 0f,
    val tiltYDegrees: Float = 0f,
    val isLevel: Boolean = true,
    val hasTiltSensor: Boolean = true,
    val locationState: LocationState = LocationState.PermissionRequired,
)

class InstrumentViewModel(application: Application) : AndroidViewModel(application) {

    private val sensorMonitor = InstrumentSensorMonitor(application)
    private val locationMonitor = LocationMonitor(application)

    val uiState: StateFlow<InstrumentUiState> = combine(
        sensorMonitor.telemetry,
        locationMonitor.locationState
    ) { telemetry, locationState ->
        InstrumentUiState(
            headingDegrees = telemetry.headingDegrees,
            cardinal = InstrumentMath.cardinalDirection(telemetry.headingDegrees),
            hasCompassSensor = telemetry.hasCompassSensor,
            tiltXDegrees = telemetry.tiltXDegrees,
            tiltYDegrees = telemetry.tiltYDegrees,
            isLevel = InstrumentMath.isLevel(telemetry.tiltXDegrees, telemetry.tiltYDegrees),
            hasTiltSensor = telemetry.hasTiltSensor,
            locationState = locationState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = InstrumentUiState()
    )

    fun startMonitoring() {
        sensorMonitor.start()
        locationMonitor.start()
    }

    fun stopMonitoring() {
        sensorMonitor.stop()
        locationMonitor.stop()
    }

    fun onLocationPermissionUpdated() {
        locationMonitor.refreshPermissionState()
    }

    override fun onCleared() {
        super.onCleared()
        sensorMonitor.stop()
        locationMonitor.stop()
    }
}
