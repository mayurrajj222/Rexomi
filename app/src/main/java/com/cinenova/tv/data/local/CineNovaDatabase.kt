package com.cinenova.tv.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        WatchlistEntity::class,
        WatchProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CineNovaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchProgressDao(): WatchProgressDao

    companion object {
        fun create(context: Context): CineNovaDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                CineNovaDatabase::class.java,
                "cinenova_tv.db"
            ).fallbackToDestructiveMigration().build()
    }
}
