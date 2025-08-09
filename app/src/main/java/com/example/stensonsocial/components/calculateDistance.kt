package com.example.stensonsocial.components

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

fun calculateDistance(
    lon1: Double?,
    lat1: Double?,
    lon2: Double?,
    lat2: Double?
): Double {
    if (lon2 == null || lat2 == null) return Double.MAX_VALUE

    val r = 6371000.0 // Rayon de la Terre en mètres

    val dLat = Math.toRadians(lat2 - lat1 !!)
    val dLon = Math.toRadians(lon2 - lon1!!)

    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return r * c
}

