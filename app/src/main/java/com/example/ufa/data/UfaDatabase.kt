package com.example.ufa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, ListingEntity::class, PhotoEntity::class, FavouriteEntity::class],
    version = 2,                // 2 = favourites are now saved per user
    exportSchema = false
)
abstract class UfaDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun photoDao(): PhotoDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: UfaDatabase? = null

        // Singleton: the whole app shares ONE database connection
        fun getInstance(context: Context): UfaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UfaDatabase::class.java,
                    "ufa.db"
                )
                    // While developing: if the tables change, wipe and recreate the database
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}