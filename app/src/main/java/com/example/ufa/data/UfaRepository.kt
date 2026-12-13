package com.example.ufa.data

import android.content.Context
import android.location.Location
import androidx.core.content.edit
import androidx.room.withTransaction
import com.example.ufa.RoomListing
import com.example.ufa.RoomPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

// Until GPS arrives (Step 9), distances are measured from Griffith College
const val DEFAULT_LAT = 53.3310
const val DEFAULT_LNG = -6.2790



class UfaRepository private constructor(
    private val appContext: Context,     // needed to read the sample photos from assets
    private val db: UfaDatabase,
    private val session: Session
) {
    private val listingDao = db.listingDao()
    private val favouriteDao = db.favouriteDao()

    private val photoDao = db.photoDao()

    private val userDao = db.userDao()

    // Favourite room IDs of the LOGGED-IN user. Switches automatically on login / logout.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val favouriteIds: Flow<List<Int>> =
        session.userIdFlow.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else favouriteDao.observeIds(userId)
        }

    // All available rooms, measured from the user and sorted by distance
    val availableListings:  Flow<List<RoomListing>> =
        combine(
            listingDao.observeAvailable(),
            favouriteIds,
            photoDao.observeAll(),
            LocationTracker.location
        )


        { listings, favIds, photos, here ->
            val photosByListing = photos.groupBy { it.listingId }
            listings.map { it.toListing(it.id in favIds, photosByListing[it.id].orEmpty(), here) }.sortedBy { it.distanceKm }// nearest first
        }
    // Rooms the user saved with ♥ (same data as Home, just filtered)
    val favouriteListings: Flow<List<RoomListing>> =
        availableListings.map { rooms -> rooms.filter { it.favourite } }

    fun listing(id: Int): Flow<RoomListing?> =
        combine(
            listingDao.observeById(id),
            favouriteIds,
            photoDao.observeForListing(id),
            LocationTracker.location
        ) { listing, favIds, photos, here -> listing?.toListing(listing.id in favIds, photos, here)

        }


    // Returns the new user, or null if the email is already used
    suspend fun register(name: String, email: String, phone: String, password: String, isLandlord: Boolean): UserEntity? {
        if (userDao.findByEmail(email) != null) return null
        val user = UserEntity(
            name = name,
            email = email,
            phone = phone,
            passwordHash = PasswordHasher.hash(password),
            isLandlord = isLandlord
        )
        val newId = userDao.insert(user).toInt()
        return user.copy(id = newId)
    }

    // READ: rooms posted by one user (available AND rented)
    fun myListings(ownerId: Int): Flow<List<RoomListing>> =
        combine(
            listingDao.observeByOwner(ownerId),
            favouriteIds,
            photoDao.observeAll(),
            LocationTracker.location
        ) { listings, favIds, photos, here ->
            val photosByListing = photos.groupBy { it.listingId }
            listings.map { it.toListing(it.id in favIds, photosByListing[it.id].orEmpty(), here) }
        }

    // For the edit form
    suspend fun listingEntity(id: Int): ListingEntity? = listingDao.findById(id)
    suspend fun photosFor(id: Int): List<PhotoEntity> = photoDao.listForListing(id)

    // UPDATE: new details + replace the photo list, all or nothing
    suspend fun updateListing(listing: ListingEntity, photos: List<PhotoEntity>) {
        db.withTransaction {
            listingDao.update(listing)
            photoDao.deleteForListing(listing.id)
            photos.forEach { photoDao.insert(it.copy(id = 0, listingId = listing.id)) }
        }
    }

    // UPDATE: mark as rented / available
    suspend fun setRented(id: Int, rented: Boolean) {
        listingDao.setStatus(id, if (rented) "rented" else "available")
    }

    // DELETE: the room, its photo rows (cascade) and its photo files
    suspend fun deleteListing(id: Int) {
        val paths = photoDao.listForListing(id).map { it.filePath }
        listingDao.deleteById(id)
        withContext(Dispatchers.IO) { paths.forEach { File(it).delete() } }
    }


    // Returns the user if email + password match, otherwise null
    suspend fun login(email: String, password: String): UserEntity? =
        userDao.findByEmail(email)?.takeIf { PasswordHasher.verify(password, it.passwordHash) }

    suspend fun user(id: Int): UserEntity? = userDao.findById(id)




    // Save / remove a favourite for the logged-in user
    suspend fun setFavourite(listingId: Int, favourite: Boolean) {
        val userId = session.userId ?: return
        if (userDao.findById(userId) == null) return   // safety: the saved login points to a user that no longer exists
        if (favourite) favouriteDao.add(FavouriteEntity(userId = userId, listingId = listingId))
        else favouriteDao.remove(userId, listingId)
    }

    // Sample data: inserted on the first launch, and replaced when SEED_VERSION changes.
    // Rooms posted by users (ownerId != null) are always kept.
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        val prefs = appContext.getSharedPreferences("ufa_seed", Context.MODE_PRIVATE)
        val upToDate = prefs.getInt("version", 0) >= SEED_VERSION
        if (upToDate && listingDao.count() > 0) return@withContext

        // 1. Remove the old sample rooms and their photo files
        val oldFiles = photoDao.seedPhotoPaths()
        listingDao.deleteSeedListings()            // photos + favourites go too (CASCADE)
        oldFiles.forEach { File(it).delete() }

        // 2. Copy each sample photo from assets into app storage (like a camera photo)
        val dir = File(appContext.filesDir, "room_photos").apply { mkdirs() }
        val rooms = seedRooms.mapIndexed { i, room ->
            room.listing to room.photos.mapIndexed { j, photo ->
                val file = File(dir, "seed_${i}_${j}_${photo.asset}")
                appContext.assets.open("seed_photos/${photo.asset}").use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                photo.roomType to file.absolutePath
            }
        }

        // 3. Insert every room with its photos in ONE transaction
        db.withTransaction {
            rooms.forEach { (listing, photos) ->
                val id = listingDao.insert(listing).toInt()
                photos.forEach { (type, path) ->
                    photoDao.insert(PhotoEntity(listingId = id, filePath = path, roomType = type))
                }
            }
        }
        prefs.edit { putInt("version", SEED_VERSION) }
    }


    // create saves the listing and all photos together

    suspend fun postListing(listing: ListingEntity, photos: List<PhotoEntity>) {
        db.withTransaction {
            val newId = listingDao.insert(listing).toInt()
            photos.forEach { photoDao.insert((it.copy(listingId = newId))) }
        }
    }

    companion object {
        @Volatile private var INSTANCE: UfaRepository? = null
        fun getInstance(context: Context): UfaRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: UfaRepository(
                    context.applicationContext,
                    UfaDatabase.getInstance(context),
                    Session(context)
                ).also { INSTANCE = it }
            }
    }
}

// Converts a database row into what the screen shows
private fun ListingEntity.toListing(
    favourite: Boolean,
    photos: List<PhotoEntity>,
    here : UserLocation?
): RoomListing {
    val result = FloatArray(1)
    Location.distanceBetween(here?.latitude?: DEFAULT_LAT, here?.longitude ?: DEFAULT_LNG, latitude, longitude, result)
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
        longitude = longitude,
        photos = photos.map { RoomPhoto(it.filePath, it.roomType)},
        status = status
    )
}