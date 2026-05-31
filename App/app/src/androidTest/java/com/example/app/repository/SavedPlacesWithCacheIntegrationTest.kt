package com.example.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.app.data.local.AppDatabase
import com.example.app.data.local.WeatherCacheEntity
import com.example.app.data.model.Location
import com.example.app.fakes.FakeGeocodingApi
import com.example.app.fakes.FakeWeatherApi
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedPlacesWithCacheIntegrationTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: WeatherRepository

    private val vladivostok = Location(
        id = 1,
        name = "Vladivostok",
        latitude = 43.1155,
        longitude = 131.8855,
        country = "Russia",
        region = "Primorsky Krai",
        timezone = "Asia/Vladivostok"
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        repository = WeatherRepository(
            geocodingApi = FakeGeocodingApi(results = listOf(vladivostok)),
            weatherApi = FakeWeatherApi(),
            favoriteLocationDao = database.favoriteLocationDao(),
            recentLocationDao = database.recentLocationDao(),
            weatherCacheDao = database.weatherCacheDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun getSavedPlaces_returns_saved_place_with_cached_weather() = runBlocking {
        repository.toggleFavorite(vladivostok)

        database.weatherCacheDao().upsertCache(
            WeatherCacheEntity(
                locationId = vladivostok.id,
                name = vladivostok.name,
                latitude = vladivostok.latitude,
                longitude = vladivostok.longitude,
                country = vladivostok.country,
                region = vladivostok.region,
                timezone = vladivostok.timezone,
                cachedAt = 123456789L,
                currentTime = "2026-03-22T12:00",
                currentTemp = 6.0,
                weatherCode = 1,
                windSpeed = 7.0,
                windDirection = 135,
                isDay = 1,
                hourlyJson = "[]",
                dailyJson = "[]"
            )
        )

        val savedPlaces = repository.getSavedPlaces()

        assertEquals(1, savedPlaces.size)

        val savedPlace = savedPlaces.first()
        assertEquals("Vladivostok", savedPlace.location.name)
        assertEquals(6.0, savedPlace.cachedTemp ?: -1.0, 0.0)
        assertEquals(1, savedPlace.cachedWeatherCode)
        assertNotNull(savedPlace.cachedAt)
        assertEquals(123456789L, savedPlace.cachedAt)
    }
}