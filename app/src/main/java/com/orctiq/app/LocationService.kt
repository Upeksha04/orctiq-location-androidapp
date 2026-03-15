package com.orctiq.app

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Wraps [FusedLocationProviderClient] and exposes a cold [Flow] of [Location] updates.
 *
 * The flow is active only while collected. Calling the returned flow's collection
 * automatically registers/unregisters the location callback, making it fully
 * lifecycle-safe when used with [androidx.lifecycle.repeatOnLifecycle] or
 * [androidx.lifecycle.compose.collectAsStateWithLifecycle].
 */
class LocationService(context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Location request configuration:
     * - interval: preferred update interval (5 seconds)
     * - minUpdateInterval: fastest acceptable interval (2 seconds)
     * - priority: HIGH_ACCURACY uses GPS + network for best precision
     */
    private val locationRequest: LocationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        INTERVAL_MS
    )
        .setMinUpdateIntervalMillis(MIN_INTERVAL_MS)
        .setWaitForAccurateLocation(false)
        .build()

    /**
     * Returns a [Flow] that emits [Location] updates from the fused provider.
     * Permission must be granted before collecting this flow.
     */
    @SuppressLint("MissingPermission")
    fun locationFlow(): Flow<Location> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }

        fusedClient.requestLocationUpdates(
            locationRequest,
            callback,
            Looper.getMainLooper()
        )

        // When the collector cancels, remove updates immediately
        awaitClose {
            fusedClient.removeLocationUpdates(callback)
        }
    }

    companion object {
        private const val INTERVAL_MS     = 5_000L   // 5 seconds preferred interval
        private const val MIN_INTERVAL_MS = 2_000L   // 2 seconds minimum interval
    }
}
