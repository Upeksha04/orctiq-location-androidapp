package com.orctiq.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Holds the observable location state for the UI.
 * Uses [AndroidViewModel] to safely access application context for [LocationService].
 */
class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val locationService = LocationService(application)

    private val _locationState = MutableStateFlow(LocationState())
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    /** Guard to prevent duplicate flow collection on rapid recompositions */
    private var isCollecting = false

    /**
     * Begin collecting location updates.
     * Safe to call from recomposition — guarded against duplicate collection.
     */
    fun startLocationUpdates() {
        if (isCollecting) return
        isCollecting = true

        locationService.locationFlow()
            .onEach { location ->
                _locationState.update { current ->
                    current.copy(
                        latitude       = location.latitude,
                        longitude      = location.longitude,
                        accuracyMeters = location.accuracy,
                        lastUpdated    = LocalTime.now().format(timeFormatter),
                        isActive       = true
                    )
                }
            }
            .catch { /* Location errors are silent; UI reflects no-data state */ }
            .onCompletion { isCollecting = false }
            .launchIn(viewModelScope)
    }

    /** Mark signal as inactive without clearing last known coords */
    fun onPermissionDenied() {
        _locationState.update { it.copy(isActive = false) }
    }
}

/**
 * Immutable snapshot of current GPS data displayed in the UI.
 *
 * @param latitude       WGS84 latitude in decimal degrees, null if not yet received
 * @param longitude      WGS84 longitude in decimal degrees, null if not yet received
 * @param accuracyMeters Horizontal accuracy radius in metres, null if not yet received
 * @param lastUpdated    Time string (HH:mm:ss) of the most recent fix
 * @param isActive       True when location updates are flowing and permission is granted
 */
data class LocationState(
    val latitude       : Double? = null,
    val longitude      : Double? = null,
    val accuracyMeters : Float?  = null,
    val lastUpdated    : String? = null,
    val isActive       : Boolean = false
)
