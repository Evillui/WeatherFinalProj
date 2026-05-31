package com.example.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.app.data.model.CurrentWeather
import com.example.app.data.model.DailyForecast
import com.example.app.data.model.HourlyForecast
import com.example.app.data.model.Location
import com.example.app.data.model.WeatherDetail
import com.example.app.ui.screens.WeatherDetailScreen
import com.example.app.ui.theme.WeatherAppTheme
import com.example.app.viewmodel.SettingsUiState
import com.example.app.viewmodel.WeatherUiState
import org.junit.Rule
import org.junit.Test

class WeatherDetailWindVisibilityIntegrationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val vladivostok = Location(
        id = 1,
        name = "Vladivostok",
        latitude = 43.1155,
        longitude = 131.8855,
        country = "Russia",
        region = "Primorsky Krai",
        timezone = "Asia/Vladivostok"
    )

    private val weatherDetail = WeatherDetail(
        location = vladivostok,
        current = CurrentWeather(
            time = "2026-03-22T12:00",
            temperature = 6.0,
            weathercode = 1,
            windspeed = 19.0,
            winddirection = 160,
            isDay = 1
        ),
        hourlyForecast = listOf(
            HourlyForecast(
                time = "2026-03-22T13:00",
                temperature = 7.0,
                weatherCode = 1,
                windSpeed = 18.0
            )
        ),
        dailyForecast = listOf(
            DailyForecast(
                date = "2026-03-23",
                maxTemp = 9.0,
                minTemp = 2.0,
                weatherCode = 2
            )
        )
    )

    @Test
    fun showWind_true_displays_wind_and_direction() {
        val uiState = WeatherUiState(
            isLoading = false,
            locations = emptyList(),
            favorites = emptyList(),
            favoriteIds = emptySet(),
            error = null,
            searchQuery = "",
            isEmpty = false,
            isLoadingDetail = false,
            weatherDetail = weatherDetail,
            errorDetail = null,
            selectedLocation = vladivostok
        )

        val settingsUiState = SettingsUiState(
            showWind = true,
            isLoaded = true
        )

        composeRule.setContent {
            WeatherAppTheme {
                WeatherDetailScreen(
                    uiState = uiState,
                    settingsUiState = settingsUiState,
                    onEvent = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Wind").assertExists()
        composeRule.onNodeWithText("Direction").assertExists()
    }

    @Test
    fun showWind_false_hides_wind_and_direction() {
        val uiState = WeatherUiState(
            isLoading = false,
            locations = emptyList(),
            favorites = emptyList(),
            favoriteIds = emptySet(),
            error = null,
            searchQuery = "",
            isEmpty = false,
            isLoadingDetail = false,
            weatherDetail = weatherDetail,
            errorDetail = null,
            selectedLocation = vladivostok
        )

        val settingsUiState = SettingsUiState(
            showWind = false,
            isLoaded = true
        )

        composeRule.setContent {
            WeatherAppTheme {
                WeatherDetailScreen(
                    uiState = uiState,
                    settingsUiState = settingsUiState,
                    onEvent = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Wind").assertDoesNotExist()
        composeRule.onNodeWithText("Direction").assertDoesNotExist()
    }
}