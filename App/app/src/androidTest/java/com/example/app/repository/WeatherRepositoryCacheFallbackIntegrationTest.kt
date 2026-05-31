package com.example.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.app.data.api.ApiResult
import com.example.app.data.api.WeatherApi
import com.example.app.data.local.AppDatabase
import com.example.app.data.model.Location
import com.example.app.data.model.WeatherResponse
import com.example.app.fakes.FakeGeocodingApi
import com.example.app.fakes.FakeWeatherApi
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherRepositoryCacheFallbackIntegrationTest {

    private lateinit var database: AppDatabase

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
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun getWeather_returns_cached_data_when_network_fails() = runBlocking {
        val successRepository = WeatherRepository(
            geocodingApi = FakeGeocodingApi(results = listOf(vladivostok)),
            weatherApi = FakeWeatherApi(),
            favoriteLocationDao = database.favoriteLocationDao(),
            recentLocationDao = database.recentLocationDao(),
            weatherCacheDao = database.weatherCacheDao()
        )

        val firstResult = successRepository.getWeather(vladivostok)
        assertTrue(firstResult is ApiResult.Success)

        val failingRepository = WeatherRepository(
            geocodingApi = FakeGeocodingApi(results = listOf(vladivostok)),
            weatherApi = object : WeatherApi {
                override suspend fun getWeather(
                    latitude: Double,
                    longitude: Double,
                    currentWeather: Boolean,
                    hourly: String,
                    daily: String,
                    timezone: String
                ): WeatherResponse {
                    throw RuntimeException("Network down")
                }
            },
            favoriteLocationDao = database.favoriteLocationDao(),
            recentLocationDao = database.recentLocationDao(),
            weatherCacheDao = database.weatherCacheDao()
        )

        val fallbackResult = failingRepository.getWeather(vladivostok)

        assertTrue(fallbackResult is ApiResult.Success)

        val detail = (fallbackResult as ApiResult.Success).data
        assertEquals("Vladivostok", detail.location.name)
        assertEquals(vladivostok.id, detail.location.id)
        assertTrue(detail.hourlyForecast.isNotEmpty())
        assertTrue(detail.dailyForecast.isNotEmpty())
    }
}