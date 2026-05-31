package com.example.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {

    @Query("SELECT * FROM weather_cache WHERE locationId = :locationId LIMIT 1")
    suspend fun getCacheForLocation(locationId: Int): WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache WHERE locationId = :locationId LIMIT 1")
    fun observeCacheForLocation(locationId: Int): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache ORDER BY cachedAt DESC")
    fun observeAllCache(): Flow<List<WeatherCacheEntity>>

    @Query("SELECT * FROM weather_cache ORDER BY cachedAt DESC")
    suspend fun getAllCache(): List<WeatherCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCache(cache: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache WHERE cachedAt < :minTimestamp")
    suspend fun deleteOlderThan(minTimestamp: Long)

    @Query("DELETE FROM weather_cache")
    suspend fun clearAllCache()
}