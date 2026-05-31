package com.example.app.data.repository

import com.example.app.data.api.ApiResult
import com.example.app.data.api.GeocodingApi
import com.example.app.data.api.WeatherApi
import com.example.app.data.local.FavoriteLocationDao
import com.example.app.data.local.RecentLocationDao
import com.example.app.data.local.WeatherCacheDao
import com.example.app.data.local.toCacheEntity
import com.example.app.data.local.toEntity
import com.example.app.data.local.toLocation
import com.example.app.data.local.toRecentEntity
import com.example.app.data.local.toSavedPlace
import com.example.app.data.local.toWeatherDetail
import com.example.app.data.model.DailyForecast
import com.example.app.data.model.HourlyForecast
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
import com.example.app.data.model.WeatherDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi,
    private val favoriteLocationDao: FavoriteLocationDao,
    private val recentLocationDao: RecentLocationDao,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherRepositoryContract {

    override suspend fun searchLocations(query: String): ApiResult<List<Location>> {
        return try {
            val response = geocodingApi.searchLocations(query = query)
            ApiResult.Success(response.results.orEmpty())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error("Network error: ${e.message}")
        }
    }

    override suspend fun getWeather(location: Location): ApiResult<WeatherDetail> {
        recentLocationDao.upsertRecentLocation(location.toRecentEntity())
        recentLocationDao.trimToLimit(20)

        return try {
            val detail = fetchWeatherFromNetwork(location)
            weatherCacheDao.upsertCache(detail.toCacheEntity())
            ApiResult.Success(detail)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = weatherCacheDao.getCacheForLocation(location.id)

            if (cached != null) {
                ApiResult.Success(cached.toWeatherDetail())
            } else {
                ApiResult.Error("Failed to load weather: ${e.message}")
            }
        }
    }

    override fun observeFavorites(): Flow<List<Location>> {
        return favoriteLocationDao.observeFavorites()
            .map { entities -> entities.map { it.toLocation() } }
    }

    override suspend fun getFavorites(): List<Location> {
        return favoriteLocationDao.getAllFavorites().map { it.toLocation() }
    }

    override suspend fun toggleFavorite(location: Location) {
        if (favoriteLocationDao.isFavorite(location.id)) {
            favoriteLocationDao.deleteFavoriteById(location.id)
        } else {
            favoriteLocationDao.insertFavorite(location.toEntity())
        }
    }

    override fun observeSavedPlaces(): Flow<List<SavedPlace>> {
        return combine(
            favoriteLocationDao.observeFavorites(),
            weatherCacheDao.observeAllCache()
        ) { favorites, cacheList ->
            val cacheMap = cacheList.associateBy { it.locationId }

            favorites.map { entity ->
                entity.toSavedPlace(cacheMap[entity.id])
            }
        }
    }

    override suspend fun getSavedPlaces(): List<SavedPlace> {
        val favorites = favoriteLocationDao.getAllFavorites()
        val cacheMap = weatherCacheDao.getAllCache().associateBy { it.locationId }

        return favorites.map { entity ->
            entity.toSavedPlace(cacheMap[entity.id])
        }
    }

    override suspend fun removeSavedPlace(locationId: Int) {
        favoriteLocationDao.deleteFavoriteById(locationId)
    }

    override suspend fun updateFavoriteNote(locationId: Int, note: String) {
        favoriteLocationDao.updateNote(locationId, note)
    }

    override suspend fun updateFavoritePinned(locationId: Int, isPinned: Boolean) {
        favoriteLocationDao.updatePinned(locationId, isPinned)
    }

    override fun observeRecentLocations(): Flow<List<Location>> {
        return recentLocationDao.observeRecentLocations()
            .map { entities -> entities.map { it.toLocation() } }
    }

    override suspend fun getRecentLocations(): List<Location> {
        return recentLocationDao.getAllRecentLocations().map { it.toLocation() }
    }

    override suspend fun clearRecentLocations() {
        recentLocationDao.clearRecentLocations()
    }

    override suspend fun getCachedWeather(locationId: Int): WeatherDetail? {
        return weatherCacheDao.getCacheForLocation(locationId)?.toWeatherDetail()
    }

    override suspend fun refreshWeatherCacheForLocation(location: Location): Boolean {
        return try {
            val detail = fetchWeatherFromNetwork(location)
            weatherCacheDao.upsertCache(detail.toCacheEntity())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun clearExpiredWeatherCache(ttlHours: Int) {
        val ttlMillis = ttlHours * 60L * 60L * 1000L
        val minTimestamp = System.currentTimeMillis() - ttlMillis
        weatherCacheDao.deleteOlderThan(minTimestamp)
    }

    private suspend fun fetchWeatherFromNetwork(location: Location): WeatherDetail {
        val weatherResponse = weatherApi.getWeather(
            latitude = location.latitude,
            longitude = location.longitude
        )

        val hourlyForecast = weatherResponse.hourly.time
            .take(24)
            .mapIndexed { index, time ->
                HourlyForecast(
                    time = time,
                    temperature = weatherResponse.hourly.temperature.getOrNull(index) ?: 0.0,
                    weatherCode = weatherResponse.hourly.weathercode.getOrNull(index) ?: 0,
                    windSpeed = weatherResponse.hourly.windspeed.getOrNull(index) ?: 0.0
                )
            }

        val dailyForecast = weatherResponse.daily.time
            .mapIndexed { index, date ->
                DailyForecast(
                    date = date,
                    maxTemp = weatherResponse.daily.tempMax.getOrNull(index) ?: 0.0,
                    minTemp = weatherResponse.daily.tempMin.getOrNull(index) ?: 0.0,
                    weatherCode = weatherResponse.daily.weathercode.getOrNull(index) ?: 0
                )
            }

        return WeatherDetail(
            location = location,
            current = weatherResponse.currentWeather,
            hourlyForecast = hourlyForecast,
            dailyForecast = dailyForecast
        )
    }
}