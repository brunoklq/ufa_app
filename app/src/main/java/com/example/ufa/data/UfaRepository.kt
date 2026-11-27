package com.example.ufa.data

import android.content.Context
import android.location.Location
import com.example.ufa.RoomListing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.math.roundToInt

// Until GPS arrives (Step 9), distances are measured from Griffith College
private const val DEFAULT_LAT = 53.3310
private const val DEFAULT_LNG = -6.2790

class UfaRepository private constructor(db: UfaDatabase) {

    private val listingDao = db.listingDao()
    private val favouriteDao = db.favouriteDao()

    // All available rooms + whether each one is a favourite
    val availableListings: Flow<List<RoomListing>> =
        combine(listingDao.observeAvailable(), favouriteDao.observeIds()) { listings, favIds ->
            listings.map { it.toListing(favourite = it.id in favIds) }
        }

    // One room by ID (for Room details)
    fun listing(id: Int): Flow<RoomListing?> =
        combine(listingDao.observeById(id), favouriteDao.observeIds()) { listing, favIds ->
            listing?.toListing(favourite = listing.id in favIds)
        }

    suspend fun setFavourite(listingId: Int, favourite: Boolean) {
        if (favourite) favouriteDao.add(FavouriteEntity(listingId))
        else favouriteDao.remove(listingId)
    }

    // Fill the database the first time the app runs
    suspend fun seedIfEmpty() {
        if (listingDao.count() == 0) listingDao.insertAll(seedListings)
    }

    companion object {
        @Volatile private var INSTANCE: UfaRepository? = null
        fun getInstance(context: Context): UfaRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: UfaRepository(UfaDatabase.getInstance(context)).also { INSTANCE = it }
            }
    }
}

// Converts a database row into what the screen shows
private fun ListingEntity.toListing(favourite: Boolean): RoomListing {
    val result = FloatArray(1)
    Location.distanceBetween(DEFAULT_LAT, DEFAULT_LNG, latitude, longitude, result)
    return RoomListing(
        id = id,
        price = price,
        title = title,
        distanceKm = (result[0] / 100).roundToInt() / 10.0,   // metres → km with 1 decimal
        roomType = roomType,
        favourite = favourite,
        description = description,
        availableFrom = availableFrom,
        hostName = hostName,
        hostPhone = hostPhone,
        hostEmail = hostEmail,
        latitude = latitude,
        longitude = longitude
    )
}