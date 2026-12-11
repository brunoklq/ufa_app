
package com.example.ufa.data

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LatLng(val latitude: Double, val longitude: Double)

/**
 * Turns an address typed by the user ("12 Rathmines Rd, Dublin 6")
 * into coordinates, using Android's built-in Geocoder.
 * Returns null if the address can't be found or there's no geocoder/internet.
 */
object AddressLookup {

    @Suppress("DEPRECATION")   // the simple (blocking) version works on all API levels; we run it off the main thread
    suspend fun find(context: Context, address: String): LatLng? = withContext(Dispatchers.IO) {
        if (address.isBlank() || !Geocoder.isPresent()) return@withContext null
        try {
            val geocoder = Geocoder(context)
            // Try exactly what the user typed; if nothing is found, try again with ", Ireland" added
            val result = geocoder.getFromLocationName(address, 1)?.firstOrNull()
                ?: geocoder.getFromLocationName("$address, Ireland", 1)?.firstOrNull()
            result?.let { LatLng(it.latitude, it.longitude) }
        } catch (e: Exception) {
            null   // no network, service not available, etc.
        }
    }
}
