package com.example.ufa.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    // Flow = the list re-emits by itself whenever the table changes
    @Query("SELECT * FROM listings WHERE status = 'available' ORDER BY createdAt DESC")
    fun observeAvailable(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE id = :id")
    fun observeById(id: Int): Flow<ListingEntity?>


    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun findById(id: Int): ListingEntity?

    @Query("DELETE FROM listings WHERE id = :id")
    suspend fun deleteById(id: Int)
    @Query("SELECT * FROM listings WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeByOwner(ownerId: Int): Flow<List<ListingEntity>>

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun count(): Int

    // Sample rooms have no owner (ownerId = null). Users' own rooms are never touched.
    @Query("DELETE FROM listings WHERE ownerId IS NULL")
    suspend fun deleteSeedListings()

    @Insert suspend fun insert(listing: ListingEntity): Long          // Create
    @Insert suspend fun insertAll(listings: List<ListingEntity>)
    @Update suspend fun update(listing: ListingEntity)                 // Update

    @Query("UPDATE listings SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Int, status: String)                     // mark as rented

    @Delete suspend fun delete(listing: ListingEntity)                 // Delete
}

@Dao
interface FavouriteDao {
    // Only the favourites of ONE user
    @Query("SELECT listingId FROM favourites WHERE userId = :userId")
    fun observeIds(userId: Int): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE userId = :userId AND listingId = :listingId")
    suspend fun remove(userId: Int, listingId: Int)
}

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE listingId = :listingId")
    fun observeForListing(listingId: Int): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos ORDER BY id")
    fun observeAll(): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE listingId = :listingId ORDER BY id")
    suspend fun listForListing(listingId: Int): List<PhotoEntity>

    @Query("DELETE FROM photos WHERE listingId = :listingId")
    suspend fun deleteForListing(listingId: Int)

    // Photo files of the sample rooms (deleted before the sample data is replaced)
    @Query("SELECT photos.filePath FROM photos INNER JOIN listings ON photos.listingId = listings.id WHERE listings.ownerId IS NULL")
    suspend fun seedPhotoPaths(): List<String>

    @Insert suspend fun insert(photo: PhotoEntity)
    @Delete suspend fun delete(photo: PhotoEntity)

}

@Dao
interface UserDao {
    @Insert suspend fun insert(user: UserEntity): Long   // fails if the email already exists

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun findById(id: Int): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?
}