package com.example.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteLocationDao {

    @Query("""
        SELECT * FROM favorite_locations
        ORDER BY isPinned DESC, updatedAt DESC
    """)
    fun observeFavorites(): Flow<List<FavoriteLocationEntity>>

    @Query("""
        SELECT * FROM favorite_locations
        ORDER BY isPinned DESC, updatedAt DESC
    """)
    suspend fun getAllFavorites(): List<FavoriteLocationEntity>

    @Query("SELECT * FROM favorite_locations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): FavoriteLocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(location: FavoriteLocationEntity)

    @Query("DELETE FROM favorite_locations WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_locations WHERE id = :id)")
    suspend fun isFavorite(id: Int): Boolean

    @Query("""
        UPDATE favorite_locations
        SET note = :note, updatedAt = :updatedAt
        WHERE id = :id
    """)
    suspend fun updateNote(
        id: Int,
        note: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE favorite_locations
        SET isPinned = :isPinned, updatedAt = :updatedAt
        WHERE id = :id
    """)
    suspend fun updatePinned(
        id: Int,
        isPinned: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM favorite_locations")
    suspend fun clearAllFavorites()
}