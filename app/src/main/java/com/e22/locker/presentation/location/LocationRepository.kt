package com.e22.locker.presentation.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


class LocationRepository @Inject constructor(context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // Create a location request with a specified interval and priority
    private val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        10000 // Update interval in milliseconds
    ).setMinUpdateIntervalMillis(5000) // Fastest update interval
        .build()

    // Location callback that will be used to receive location updates
    private lateinit var locationCallback: LocationCallback

    // Flow to emit location updates
    @SuppressLint("MissingPermission")
    private val locationFlow = callbackFlow<Location> {
        // Create a new channel to emit the location updates
        val channel = Channel<Location>(Channel.BUFFERED)

        // Define the location callback to handle location updates
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                super.onLocationResult(locationResult)
                locationResult.locations.firstOrNull()?.let { location ->
                    // Emit location updates to the flow
                    channel.trySend(location) // Send the location update
                }
            }
        }

        // Start requesting location updates
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        // Collect the channel and emit the values to the flow
        launch {
            for (location in channel) {
                send(location) // Send the location to the flow
            }
        }

        // Close the flow and remove location updates when no longer needed
        awaitClose {
            // Remove location updates when the flow is cancelled or closed
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocationUpdates(): Flow<Location> = locationFlow

    fun stopLocationUpdates() {
        // Cancel location updates when you no longer need them
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

}
