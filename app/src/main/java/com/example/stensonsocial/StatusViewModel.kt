package com.example.stensonsocial

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.abs

class StatusViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val _userLocation = MutableStateFlow<Location?>(null)
    val userLocation: StateFlow<Location?> = _userLocation

    private val _driverLocation = MutableStateFlow<Location?>(null)
    val driverLocation: StateFlow<Location?> = _driverLocation

    private val _status = MutableStateFlow("En attente")
    val status: StateFlow<String> = _status

    private var previousDistance: Float? = null

    private val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
        .setMinUpdateIntervalMillis(3000L)
        .setWaitForAccurateLocation(true)
        .build()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let {
                _userLocation.value = it
                checkStatus()
            }
        }
    }

    fun startLocationUpdates() {
        viewModelScope.launch {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        }
    }

    fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    fun updateDriverLocation(lat: Double, lon: Double) {
        val loc = Location("").apply {
            latitude = lat
            longitude = lon
        }
        _driverLocation.value = loc
        checkStatus()
    }

    private fun checkStatus() {
        val user = _userLocation.value
        val driver = _driverLocation.value

        if (user == null || driver == null) return

        val distance = user.distanceTo(driver)

        when {
            distance <= 10 -> {
                _status.value = "Le chauffeur est sur place"
            }

            previousDistance != null && distance < previousDistance!! -> {
                _status.value = "Le chauffeur arrive"
            }

            isMovingTogether(user, driver) -> {
                _status.value = "La course est en cours"
            }

            else -> {
                _status.value = "En attente"
            }
        }

        previousDistance = distance
    }

    private fun isMovingTogether(user: Location, driver: Location): Boolean {
        val latDiff = abs(user.latitude - driver.latitude)
        val lonDiff = abs(user.longitude - driver.longitude)
        return latDiff <= 0.0001 && lonDiff <= 0.0001
    }
}
