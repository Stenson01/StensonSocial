//package com.example.stensonsocial
//
//
//import android.app.Application
//import android.location.Location
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.viewModelScope
//import com.google.android.gms.location.*
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.launch
//
//class LocationViewModel(application: Application) : AndroidViewModel(application) {
//
//    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
//
//    private val _latitude = MutableStateFlow<Double?>(null)
//    val latitude: StateFlow<Double?> = _latitude
//
//    private val _longitude = MutableStateFlow<Double?>(null)
//    val longitude: StateFlow<Double?> = _longitude
//
//    private val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
//        .setMinUpdateIntervalMillis(5000L)
//        .setWaitForAccurateLocation(true)
//        .build()
//
//
//    private val locationCallback = object : LocationCallback() {
//        override fun onLocationResult(result: LocationResult) {
//            val location: Location? = result.lastLocation
//            location?.let {
//                _latitude.value = it.latitude
//                _longitude.value = it.longitude
//            }
//        }
//    }
//
//    @androidx.annotation.RequiresPermission(
//        allOf = [
//            android.Manifest.permission.ACCESS_FINE_LOCATION,
//            android.Manifest.permission.ACCESS_COARSE_LOCATION
//        ]
//    )
//    fun startLocationUpdates() {
//        viewModelScope.launch {
//            fusedLocationClient.requestLocationUpdates(
//                locationRequest,
//                locationCallback,
//                null
//            )
//        }
//    }
//
//
//
//    fun stopLocationUpdates() {
//        fusedLocationClient.removeLocationUpdates(locationCallback)
//    }
//}


package com.example.stensonsocial

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val _latitude = MutableStateFlow<Double?>(null)
    val latitude: StateFlow<Double?> = _latitude

    private val _longitude = MutableStateFlow<Double?>(null)
    val longitude: StateFlow<Double?> = _longitude

    private var previousDistance: Float? = null
    private val distanceThreshold = 10f // meters

    // States
    private val _driverIsMovingToTheClient = MutableStateFlow(false)
    val driverIsMovingToTheClient: StateFlow<Boolean> = _driverIsMovingToTheClient

    private val _driverIsAbout10Meters = MutableStateFlow(false)
    val driverIsAbout10Meters: StateFlow<Boolean> = _driverIsAbout10Meters

    private val _driverAndUserAreMovingTogether = MutableStateFlow(false)
    val driverAndUserAreMovingTogether: StateFlow<Boolean> = _driverAndUserAreMovingTogether

    // Positions
    var clientLat: Double? = null
    var clientLong: Double? = null

    var userDirection: Float? = null // From a compass sensor
    var driverDirection: Float? = null // Optional: to check direction similarity

    private val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
        .setMinUpdateIntervalMillis(5000L)
        .setWaitForAccurateLocation(true)
        .build()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location: Location? = result.lastLocation
            location?.let {
                val newLat = it.latitude
                val newLong = it.longitude

                _latitude.value = newLat
                _longitude.value = newLong

                updateDriverState(newLat, newLong)
            }
        }
    }

    private fun updateDriverState(driverLat: Double, driverLong: Double) {
        if (clientLat != null && clientLong != null) {
            val results = FloatArray(1)
            Location.distanceBetween(driverLat, driverLong, clientLat!!, clientLong!!, results)
            val distance = results[0]

            // 🔹 Detect approach
            if (previousDistance != null && distance < previousDistance!!) {
                _driverIsMovingToTheClient.value = true
            }
            previousDistance = distance

            // 🔹 Check if within 10 meters
            _driverIsAbout10Meters.value = distance <= distanceThreshold

            // 🔹 Check if driver and user are moving together
            val latDiff = abs(driverLat - clientLat!!)
            val longDiff = abs(driverLong - clientLong!!)
            val closeEnough = latDiff <= 0.0001 && longDiff <= 0.0001
            val sameDirection = userDirection != null && driverDirection != null &&
                    abs(userDirection!! - driverDirection!!) <= 30f

            _driverAndUserAreMovingTogether.value = closeEnough && sameDirection
        }
    }

    @androidx.annotation.RequiresPermission(
        allOf = [
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    fun startLocationUpdates() {
        viewModelScope.launch {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
            )
        }
    }

    fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}
