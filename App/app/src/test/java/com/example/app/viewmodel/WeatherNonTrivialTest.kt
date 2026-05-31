package com.example.app.viewmodel

import com.example.app.FakeWeatherRepository
import com.example.app.MainDispatcherRule
import com.example.app.data.api.ApiResult
import com.example.app.data.model.Location
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherNonTrivialTest {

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

    @Test
    fun retry_really_starts_new_request() = runTest {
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

        assertEquals(1, repository.searchCalls)
        assertEquals("Temporary failure", viewModel.uiState.value.error)

        viewModel.onEvent(WeatherEvent.RefreshSearch)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(2, repository.searchCalls)
        assertEquals("vla", repository.lastSearchQuery)
        assertNull(state.error)
        assertEquals(1, state.locations.size)
        assertEquals("Vladivostok", state.locations.first().name)
    }

    @Test
    fun toggle_favorite_twice_returns_to_empty_without_duplicates() = runTest {
        val repository = FakeWeatherRepository()
        val viewModel = WeatherViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.favorites.isEmpty())
        assertTrue(viewModel.uiState.value.favoriteIds.isEmpty())

        viewModel.onEvent(WeatherEvent.ToggleFavorite(vladivostok))
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.favorites.size)
        assertEquals(setOf(1), viewModel.uiState.value.favoriteIds)

        viewModel.onEvent(WeatherEvent.ToggleFavorite(vladivostok))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.favorites.isEmpty())
        assertTrue(viewModel.uiState.value.favoriteIds.isEmpty())
    }
}