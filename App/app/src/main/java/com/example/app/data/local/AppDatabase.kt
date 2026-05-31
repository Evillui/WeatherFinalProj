package com.example.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteLocationEntity::class,
        RecentLocationEntity::class,
        WeatherCacheEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteLocationDao(): FavoriteLocationDao
    abstract fun recentLocationDao(): RecentLocationDao
    abstract fun weatherCacheDao(): WeatherCacheDao
}