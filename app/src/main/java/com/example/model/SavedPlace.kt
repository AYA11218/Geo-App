package com.example.model

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import java.text.DateFormat
import java.util.Date
import java.util.Locale

data class GeoPointData(
    val latitude: Double,
    val longitude: Double
)

data class GpsLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val bearingDegrees: Float?,
    val timestampMillis: Long
)

data class SavedPlace(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val category: PlaceCategory,
    val latitude: Double,
    val longitude: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun formatCoordinates(latitude: Double, longitude: Double): String {
    val latDir = if (latitude >= 0) "N" else "S"
    val lonDir = if (longitude >= 0) "E" else "W"
    return String.format(
        Locale.US,
        "%.5f° %s, %.5f° %s",
        abs(latitude),
        latDir,
        abs(longitude),
        lonDir
    )
}

fun formatSavedDate(timestampMillis: Long): String {
    val formatter = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
    return formatter.format(Date(timestampMillis))
}

fun distanceMetersBetween(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val earthRadiusMeters = 6_371_000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val sinLat = sin(dLat / 2.0)
    val sinLon = sin(dLon / 2.0)
    val a = sinLat * sinLat +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sinLon * sinLon
    val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
    return earthRadiusMeters * c
}
