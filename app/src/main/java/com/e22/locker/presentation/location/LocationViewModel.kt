package com.e22.locker.presentation.location

import android.location.Location
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.location.UserLocation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LocationViewModel
@Inject constructor(private val locationRepository: LocationRepository) : ViewModel() {

    // State to hold the location value
    private val _location = mutableStateOf<Location?>(null)
    val location: State<Location?> = _location

    init {
        // Start collecting location updates when the ViewModel is created
        collectLocationUpdates()
    }

    // Collect location updates using a coroutine scope
    private fun collectLocationUpdates() {
        viewModelScope.launch {
            // Collect the flow from the repository
            locationRepository.getLocationUpdates().collect { newLocation ->
                _location.value = newLocation // Update the location state
            }
        }
    }

    // Stop collecting location updates when needed
    private fun stopCollectingLocationUpdates() {
        locationRepository.stopLocationUpdates()
    }

    // Helper function to return a user-friendly location model if needed
    fun getUserLocation(): UserLocation {
        stopCollectingLocationUpdates()
        return UserLocation(
            latitude = location.value?.latitude,
            longitude = location.value?.longitude
        )
    }

}