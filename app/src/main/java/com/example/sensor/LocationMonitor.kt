package com.example.sensor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface LocationState {
    data object PermissionRequired : LocationState
    data object Searching : LocationState
    data class Available(val latitude: Double, val longitude: Double) : LocationState
    data object Unavailable : LocationState
}

class LocationMonitor(context: Context) : LocationListener {

    private val appContext = context.applicationContext
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _locationState = MutableStateFlow<LocationState>(
        if (hasAnyLocationPermission(appContext)) LocationState.Searching
        else LocationState.PermissionRequired
    )
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    private var isListening = false

    @SuppressLint("MissingPermission")
    fun start() {
        if (!hasAnyLocationPermission(appContext)) {
            _locationState.value = LocationState.PermissionRequired
            return
        }
        val manager = locationManager
        if (manager == null) {
            _locationState.value = LocationState.Unavailable
            return
        }

        val providers = manager.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            if (loc != null && (bestLocation == null || loc.time > bestLocation.time)) {
                bestLocation = loc
            }
        }

        if (bestLocation != null) {
            _locationState.value = LocationState.Available(
                latitude = bestLocation.latitude,
                longitude = bestLocation.longitude
            )
        } else if (providers.isEmpty()) {
            _locationState.value = LocationState.Unavailable
            return
        } else {
            _locationState.value = LocationState.Searching
        }

        if (!isListening) {
            isListening = true
            providers.forEach { provider ->
                runCatching {
                    manager.requestLocationUpdates(
                        provider,
                        2_000L,
                        1f,
                        this,
                        Looper.getMainLooper()
                    )
                }
            }
        }
    }

    fun stop() {
        if (!isListening) return
        isListening = false
        runCatching { locationManager?.removeUpdates(this) }
    }

    fun refreshPermissionState() {
        if (hasAnyLocationPermission(appContext)) {
            start()
        } else {
            stop()
            _locationState.value = LocationState.PermissionRequired
        }
    }

    override fun onLocationChanged(location: Location) {
        _locationState.value = LocationState.Available(
            latitude = location.latitude,
            longitude = location.longitude
        )
    }

    @Deprecated("Deprecated in Android API 29")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    override fun onProviderEnabled(provider: String) {
        if (!isListening && hasAnyLocationPermission(appContext)) {
            start()
        }
    }

    override fun onProviderDisabled(provider: String) = Unit

    companion object {
        fun hasAnyLocationPermission(context: Context): Boolean {
            val fine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }
    }
}
