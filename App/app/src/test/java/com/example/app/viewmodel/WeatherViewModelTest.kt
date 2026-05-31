package com.example.app.viewmodel

import com.example.app.FakeWeatherRepository
import com.example.app.MainDispatcherRule
import com.example.app.data.api.ApiResult
import com.example.app.data.model.CurrentWeather
import com.example.app.data.model.DailyForecast
import com.example.app.data.model.HourlyForecast
import com.example.app.data.model.Location
import com.example.app.data.model.WeatherDetail
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val vladivostok = Location(
        id = 1,
        name = "Vladivostok",
        latitude = 43.1155,
        longitude = 131.8855,
        country = "Russia",
        region = "Primorsky Krai",
        timezone = "Asia/Vladivostok"
    )

    private val detail = WeatherDetail(
        location = vladivostok,
        current = CurrentWeather(
            time = "2026-03-22T12:00",
            temperature = 6.0,
            weathercode = 1,
            windspeed = 7.0,
            winddirection = 135,
            isDay = 1
        ),
        hourlyForecast = listOf(
            HourlyForecast("2026-03-22T13:00", 7.0, 1, 7.5)
        ),
        dailyForecast = listOf(
            DailyForecast("2026-03-23", 9.0, 2.0, 2)
        )
    )

    @Test
    fun initial_state_is_correct() = runTest {
        val repository = FakeWeatherRepository()
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertTrue(state.locations.isEmpty())
        assertTrue(state.favorites.isEmpty())
        assertTrue(state.favoriteIds.isEmpty())
        assertNull(state.error)
        assertEquals("", state.searchQuery)
        assertFalse(state.isEmpty)
        assertFalse(state.isLoadingDetail)
        assertNull(state.weatherDetail)
        assertNull(state.errorDetail)
        assertNull(state.selectedLocation)
    }

    @Test
    fun search_success_updates_locations() = runTest {
        val repository = FakeWeatherRepository().apply {
            queuedSearchResults.add(ApiResult.Success(listOf(vladivostok)))
        }
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("vla"))
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals("vla", state.searchQuery)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertFalse(state.isEmpty)
        assertEquals(1, state.locations.size)
        assertEquals("Vladivostok", state.locations.first().name)
    }

    @Test
    fun search_error_sets_error_state() = runTest {
        val repository = FakeWeatherRepository().apply {
            queuedSearchResults.add(ApiResult.Error("Network error"))
        }
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("vla"))
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals("Network error", state.error)
        assertTrue(state.locations.isEmpty())
        assertFalse(state.isEmpty)
    }

    @Test
    fun retry_after_error_makes_new_request_and_recovers() = runTest {
        val repository = FakeWeatherRepository().apply {
            queuedSearchResults.add(ApiResult.Error("Temporary failure"))
            queuedSearchResults.add(ApiResult.Success(listOf(vladivostok)))
        }
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("vla"))
        advanceUntilIdle()

        assertEquals("Temporary failure", viewModel.uiState.value.error)
        assertEquals(1, repository.searchCalls)

        viewModel.onEvent(WeatherEvent.RefreshSearch)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(2, repository.searchCalls)
        assertNull(state.error)
        assertEquals(1, state.locations.size)
        assertEquals("Vladivostok", state.locations.first().name)
    }

    @Test
    fun empty_result_sets_empty_state() = runTest {
        val repository = FakeWeatherRepository().apply {
            queuedSearchResults.add(ApiResult.Success(emptyList()))
        }
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("zzzz"))
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertTrue(state.locations.isEmpty())
        assertTrue(state.isEmpty)
    }

    @Test
    fun open_detail_success_sets_weather_detail() = runTest {
        val repository = FakeWeatherRepository().apply {
            queuedSearchResults.add(ApiResult.Success(listOf(vladivostok)))
            queuedWeatherResults.add(ApiResult.Success(detail))
        }
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("vla"))
        advanceUntilIdle()

        viewModel.onEvent(WeatherEvent.OpenDetail(vladivostok.id))
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoadingDetail)
        assertNull(state.errorDetail)
        assertEquals(vladivostok.id, state.selectedLocation?.id)
        assertNotNull(state.weatherDetail)
        assertEquals("Vladivostok", state.weatherDetail?.location?.name)
        assertEquals(6.0, state.weatherDetail!!.current.temperature, 0.0)
    }

    @Test
    fun short_query_does_not_call_repository() = runTest {
        val repository = FakeWeatherRepository()
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onEvent(WeatherEvent.QueryChanged("v"))
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(0, repository.searchCalls)
        assertEquals("v", state.searchQuery)
        assertTrue(state.locations.isEmpty())
        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
    }
}