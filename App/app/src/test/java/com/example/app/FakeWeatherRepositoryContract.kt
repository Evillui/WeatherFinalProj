package com.example.app

import com.example.app.data.api.ApiResult
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
import com.example.app.data.model.WeatherDetail
import com.example.app.data.repository.WeatherRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeWeatherRepositoryContract : WeatherRepositoryContract {

    val favoritesFlow = MutableStateFlow<List<Location>>(emptyList())
    val savedPlacesFlow = MutableStateFlow<List<SavedPlace>>(emptyList())
    val recentFlow = MutableStateFlow<List<Location>>(emptyList())

    var removedSavedPlaceId: Int? = null
    var updatedNoteLocationId: Int? = null
    var updatedNoteValue: String? = null
    var updatedPinnedLocationId: Int? = null
    var updatedPinnedValue: Boolean? = null
    var clearedRecent = false

    override suspend fun searchLocations(query: String): ApiResult<List<Location>> {
        return ApiResult.Success(emptyList())
    }

    override suspend fun getWeather(location: Location): ApiResult<WeatherDetail> {
        return ApiResult.Error("Not used in this test")
    }

    override fun observeFavorites(): Flow<List<Location>> = favoritesFlow

    override suspend fun getFavorites(): List<Location> = favoritesFlow.value

    override suspend fun toggleFavorite(location: Location) {
        val current = favoritesFlow.value.toMutableList()
        val exists = current.any { it.id == location.id }
        if (exists) {
            favoritesFlow.value = current.filterNot { it.id == location.id }
        } else {
            favoritesFlow.value = current + location
        }
    }

    override fun observeSavedPlaces(): Flow<List<SavedPlace>> = savedPlacesFlow

    override suspend fun getSavedPlaces(): List<SavedPlace> = savedPlacesFlow.value

    override suspend fun removeSavedPlace(locationId: Int) {
        removedSavedPlaceId = locationId
        savedPlacesFlow.value = savedPlacesFlow.value.filterNot { it.location.id == locationId }
    }

    override suspend fun updateFavoriteNote(locationId: Int, note: String) {
        updatedNoteLocationId = locationId
        updatedNoteValue = note
        savedPlacesFlow.value = savedPlacesFlow.value.map { place ->
            if (place.location.id == locationId) place.copy(note = note) else place
        }
    }

    override suspend fun updateFavoritePinned(locationId: Int, isPinned: Boolean) {
        updatedPinnedLocationId = locationId
        updatedPinnedValue = isPinned
        savedPlacesFlow.value = savedPlacesFlow.value.map { place ->
            if (place.location.id == locationId) place.copy(isPinned = isPinned) else place
        }
    }

    override fun observeRecentLocations(): Flow<List<Location>> = recentFlow

    override suspend fun getRecentLocations(): List<Location> = recentFlow.value

    override suspend fun clearRecentLocations() {
        clearedRecent = true
        recentFlow.value = emptyList()
    }

    override suspend fun getCachedWeather(locationId: Int): WeatherDetail? = null

    override suspend fun refreshWeatherCacheForLocation(location: Location): Boolean = true

    override suspend fun clearExpiredWeatherCache(ttlHours: Int) = Unit
}