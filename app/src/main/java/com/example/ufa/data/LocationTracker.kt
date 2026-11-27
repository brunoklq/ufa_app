package com.example.ufa.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserLocation(val latitude: Double, val longitude: Double, val label: String)

// One shared place that knows where the user is
object LocationTracker {

    private val _location = MutableStateFlow<UserLocation?>(null)
    val location: StateFlow<UserLocation?> = _location.asStateFlow()   // null = unknown yet

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")   // we check hasPermission() first
    fun refresh(context: Context) {
        if (!hasPermission(context)) return
        val appContext = context.applicationContext
        val client = LocationServices.getFusedLocationProviderClient(appContext)

        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { current ->
                if (current != null) {
                    publish(appContext, current)
                } else {
                    // No fresh fix → use the last known position, if any
                    client.lastLocation.addOnSuccessListener { last -> if (last != null) publish(appContext, last) }
                }
            }
    }

    private fun publish(context: Context, location: Location) {
        _location.value = UserLocation(location.latitude, location.longitude, "Current location")
        // Turn coordinates into a place name ("Rathmines, Dublin") in the background
        scope.launch {
            val name = placeName(context, location.latitude, location.longitude)
            if (name != null) _location.value = _location.value?.copy(label = name)
        }
    }

    @Suppress("DEPRECATION")   // simple version; fine on all API levels
    private fun placeName(context: Context, lat: Double, lng: Double): String? = try {
        val address = Geocoder(context).getFromLocation(lat, lng, 1)?.firstOrNull()
        listOfNotNull(address?.subLocality ?: address?.thoroughfare, address?.locality)
            .joinToString(", ")
            .ifBlank { null }
    } catch (e: Exception) {
        null
    }
}