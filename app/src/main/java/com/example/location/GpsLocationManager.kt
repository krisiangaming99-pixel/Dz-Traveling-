package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.example.model.GpsState
import com.example.model.GpsStatus
import com.example.model.LatLngPoint
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class GpsLocationManager(private val context: Context) {

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun observeLocationUpdates(hasPermission: Boolean): Flow<GpsState> = callbackFlow {
        if (!hasPermission) {
            trySend(GpsState(status = GpsStatus.PERMISSION_REQUIRED))
            close()
            return@callbackFlow
        }

        trySend(GpsState(status = GpsStatus.SEARCHING))

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        fun emitLocation(location: Location) {
            trySend(
                GpsState(
                    status = GpsStatus.ACTIVE,
                    point = LatLngPoint(location.latitude, location.longitude),
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                    speedKmh = if (location.hasSpeed()) location.speed * 3.6f else 0f,
                    bearing = if (location.hasBearing()) location.bearing else 0f,
                    timestampMillis = location.time
                )
            )
        }

        // Emit last known location immediately if available
        runCatching {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) emitLocation(loc)
            }
        }
        runCatching {
            val bestLast = listOfNotNull(
                locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER),
                locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ).maxByOrNull { it.time }
            if (bestLast != null) emitLocation(bestLast)
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(1500L)
            .setMinUpdateDistanceMeters(3f)
            .build()

        val fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::emitLocation)
            }
        }

        val gpsListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitLocation(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        val fusedRegistered = runCatching {
            fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
            true
        }.getOrDefault(false)

        val lmRegistered = runCatching {
            if (locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    3000L,
                    3f,
                    gpsListener,
                    Looper.getMainLooper()
                )
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!fusedRegistered && !lmRegistered) {
            trySend(GpsState(status = GpsStatus.UNAVAILABLE))
        }

        awaitClose {
            runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
            runCatching { locationManager?.removeUpdates(gpsListener) }
        }
    }
}
