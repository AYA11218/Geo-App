package com.example.location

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
import com.example.model.GpsLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class LocationTracker(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    fun hasFineLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun observeLocationUpdates(
        intervalMillis: Long = 2_500L,
        minIntervalMillis: Long = 1_200L
    ): Flow<GpsLocation> = callbackFlow {
        if (!hasLocationPermission()) {
            close()
            return@callbackFlow
        }

        val priority = if (hasFineLocationPermission()) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val request = LocationRequest.Builder(priority, intervalMillis)
            .setMinUpdateIntervalMillis(minIntervalMillis)
            .setWaitForAccurateLocation(false)
            .build()

        val fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    trySend(location.toGpsLocation())
                }
            }
        }

        // Fallback listener via LocationManager for emulators or devices without fresh fused fixes
        val locationManager =
            context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val systemListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                trySend(location.toGpsLocation())
            }

            @Deprecated("Deprecated in Android API 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }

        try {
            fusedClient.lastLocation.addOnSuccessListener { last ->
                last?.let { trySend(it.toGpsLocation()) }
            }
            fusedClient.requestLocationUpdates(
                request,
                fusedCallback,
                Looper.getMainLooper()
            )
        } catch (_: Exception) {
            // Fall through to LocationManager backup below
        }

        try {
            if (locationManager != null) {
                val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                val netEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                if (hasFineLocationPermission() && gpsEnabled) {
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        intervalMillis,
                        1f,
                        systemListener,
                        Looper.getMainLooper()
                    )
                } else if (netEnabled) {
                    locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        intervalMillis,
                        5f,
                        systemListener,
                        Looper.getMainLooper()
                    )
                }
            }
        } catch (_: Exception) {
            // Ignore if provider unavailable in environment
        }

        awaitClose {
            try {
                fusedClient.removeLocationUpdates(fusedCallback)
            } catch (_: Exception) {
            }
            try {
                locationManager?.removeUpdates(systemListener)
            } catch (_: Exception) {
            }
        }
    }

    private fun Location.toGpsLocation(): GpsLocation = GpsLocation(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = if (hasAccuracy()) accuracy else 12f,
        bearingDegrees = if (hasBearing()) bearing else null,
        timestampMillis = time
    )
}
