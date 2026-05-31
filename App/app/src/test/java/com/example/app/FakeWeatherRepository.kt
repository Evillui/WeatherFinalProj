package com.example.app

import com.example.app.data.api.ApiResult
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
import com.example.app.data.model.WeatherDetail
import com.example.app.data.repository.WeatherRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeWeatherRepository : WeatherRepositoryContract {

    val queuedSearchResults = ArrayDeque<ApiResult<List<Location>>>()
    val queuedWeatherResults = ArrayDeque<ApiResult<WeatherDetail>>()

    private val favoritesMap = linkedMapOf<Int, Location>()
    private val favoriteNotes = mutableMapOf<Int, String>()
    private val favoritePinned = mutableMapOf<Int, Boolean>()
    private val recentList = mutableListOf<Location>()
    private val cachedWeatherMap = mutableMapOf<Int, WeatherDetail>()

    private val favoritesFlow = MutableStateFlow<List<Location>>(emptyList())
    private val savedPlacesFlow = MutableStateFlow<List<SavedPlace>>(emptyList())
    private val recentFlow = MutableStateFlow<List<Location>>(emptyList())

    var searchCalls = 0
        private set

    var weatherCalls = 0
        private set

    var lastSearchQuery: String? = null
        private set

    var lastWeatherLocation: Location? = null
        private set

    private fun syncFavoritesFlows() {
        val favorites = favoritesMap.values.toList()
        favoritesFlow.value = favorites

        savedPlacesFlow.value = favorites.map { location ->
            SavedPlace(
                location = location,
                note = favoriteNotes[location.id].orEmpty(),
                isPinned = favoritePinned[location.id] ?: false,
                createdAt = 0L,
                updatedAt = 0L,
                cachedTemp = cachedWeatherMap[location.id]?.current?.temperature,
                cachedWeatherCode = cachedWeatherMap[location.id]?.current?.weathercode,
                cachedAt = if (cachedWeatherMap.containsKey(location.id)) 1L else null
            )
        }
    }

    private fun syncRecentFlow() {
        recentFlow.value = recentList.toList()
    }

    override suspend fun searchLocations(query: String): ApiResult<List<Location>> {
        searchCalls++
        lastSearchQuery = query
        return queuedSearchResults.removeFirstOrNull()
            ?: ApiResult.Success(emptyList())
    }

    override suspend fun getWeather(location: Location): ApiResult<WeatherDetail> {
        weatherCalls++
        lastWeatherLocation = location

        recentList.removeAll { it.id == location.id }
        recentList.add(0, location)
        syncRecentFlow()

        val result = queuedWeatherResults.removeFirstOrNull()
            ?: ApiResult.Error("No queued weather result")

        if (result is ApiResult.Success) {
            cachedWeatherMap[location.id] = result.data
            syncFavoritesFlows()
        }

        return result
    }

    override fun observeFavorites(): Flow<List<Location>> = favoritesFlow

    override suspend fun getFavorites(): List<Location> = favoritesMap.values.toList()

    override suspend fun toggleFavorite(location: Location) {
        if (favoritesMap.containsKey(location.id)) {
            favoritesMap.remove(location.id)
            favoriteNotes.remove(location.id)
            favoritePinned.remove(location.id)
        } else {
            favoritesMap[location.id] = location
        }
        syncFavoritesFlows()
    }

    override fun observeSavedPlaces(): Flow<List<SavedPlace>> = savedPlacesFlow

    override suspend fun getSavedPlaces(): List<SavedPlace> = savedPlacesFlow.value

    override suspend fun removeSavedPlace(locationId: Int) {
        favoritesMap.remove(locationId)
        favoriteNotes.remove(locationId)
        favoritePinned.remove(locationId)
        syncFavoritesFlows()
    }

    override suspend fun updateFavoriteNote(locationId: Int, note: String) {
        favoriteNotes[locationId] = note
        syncFavoritesFlows()
    }

    override suspend fun updateFavoritePinned(locationId: Int, isPinned: Boolean) {
        favoritePinned[locationId] = isPinned
        syncFavoritesFlows()
    }

    override fun observeRecentLocations(): Flow<List<Location>> = recentFlow

    override suspend fun getRecentLocations(): List<Location> = recentList.toList()

    override suspend fun clearRecentLocations() {
        recentList.clear()
        syncRecentFlow()
    }

    override suspend fun getCachedWeather(locationId: Int): WeatherDetail? {
        return cachedWeatherMap[locationId]
    }

    override suspend fun refreshWeatherCacheForLocation(location: Location): Boolean {
        return cachedWeatherMap.containsKey(location.id)
    }

    override suspend fun clearExpiredWeatherCache(ttlHours: Int) = Unit
}