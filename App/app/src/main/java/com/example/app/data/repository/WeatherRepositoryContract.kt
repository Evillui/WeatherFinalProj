package com.example.app.data.repository

import com.example.app.data.api.ApiResult
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
import com.example.app.data.model.WeatherDetail
import kotlinx.coroutines.flow.Flow

interface WeatherRepositoryContract {
    suspend fun searchLocations(query: String): ApiResult<List<Location>>
    suspend fun getWeather(location: Location): ApiResult<WeatherDetail>

    fun observeFavorites(): Flow<List<Location>>
    suspend fun getFavorites(): List<Location>
    suspend fun toggleFavorite(location: Location)

    fun observeSavedPlaces(): Flow<List<SavedPlace>>
    suspend fun getSavedPlaces(): List<SavedPlace>
    suspend fun removeSavedPlace(locationId: Int)
    suspend fun updateFavoriteNote(locationId: Int, note: String)
    suspend fun updateFavoritePinned(locationId: Int, isPinned: Boolean)

    fun observeRecentLocations(): Flow<List<Location>>
    suspend fun getRecentLocations(): List<Location>
    suspend fun clearRecentLocations()

    suspend fun getCachedWeather(locationId: Int): WeatherDetail?
    suspend fun refreshWeatherCacheForLocation(location: Location): Boolean
    suspend fun clearExpiredWeatherCache(ttlHours: Int)
}