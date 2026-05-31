package com.example.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentLocationDao {

    @Query("SELECT * FROM recent_locations ORDER BY openedAt DESC")
    fun observeRecentLocations(): Flow<List<RecentLocationEntity>>

    @Query("SELECT * FROM recent_locations ORDER BY openedAt DESC")
    suspend fun getAllRecentLocations(): List<RecentLocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentLocation(location: RecentLocationEntity)

    @Query("DELETE FROM recent_locations")
    suspend fun clearRecentLocations()

    @Query("DELETE FROM recent_locations WHERE openedAt < :minTimestamp")
    suspend fun deleteOlderThan(minTimestamp: Long)

    @Query("""
        DELETE FROM recent_locations
        WHERE locationId NOT IN (
            SELECT locationId FROM recent_locations
            ORDER BY openedAt DESC
            LIMIT :limit
        )
    """)
    suspend fun trimToLimit(limit: Int)
}