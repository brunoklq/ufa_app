package com.example.ufa.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Table "users": people who registered (used by Login/Register later)
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,       // never store the real password
    val isLandlord: Boolean = false
)

// Table "listings": one room posted to UFA
@Entity(
    tableName = "listings",
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["ownerId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("ownerId")]
)
data class ListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: Int? = null,       // null = posted by someone else (sample data)
    val title: String,
    val price: Int,                 // € per week
    val description: String,
    val roomType: String,
    val availableFrom: String,
    val latitude: Double,
    val longitude: Double,
    val hostName: String,
    val hostPhone: String,
    val hostEmail: String,
    val status: String = "available",   // "available" or "rented"
    val createdAt: Long = System.currentTimeMillis()
)

// Table "photos": each photo belongs to one listing
@Entity(
    tableName = "photos",
    foreignKeys = [ForeignKey(
        entity = ListingEntity::class,
        parentColumns = ["id"],
        childColumns = ["listingId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("listingId")]
)
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val listingId: Int,
    val filePath: String,           // the image file lives in app storage, only the path is here
    val roomType: String            // detected by ML Kit, or chosen by the user
)

// Table "favourites": which rooms each user saved (one row per user + room)
@Entity(
    tableName = "favourites",
    primaryKeys = ["userId", "listingId"],          // the same user can't save the same room twice
    foreignKeys = [
        ForeignKey(
            entity = ListingEntity::class,
            parentColumns = ["id"],
            childColumns = ["listingId"],
            onDelete = ForeignKey.CASCADE           // room deleted → its favourites go too
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE           // user deleted → their favourites go too
        )
    ],
    indices = [Index("listingId")]
)
data class FavouriteEntity(
    val userId: Int,
    val listingId: Int
)