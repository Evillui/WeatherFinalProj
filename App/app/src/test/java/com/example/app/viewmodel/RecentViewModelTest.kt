package com.example.app.viewmodel

import com.example.app.FakeWeatherRepositoryContract
import com.example.app.MainDispatcherRule
import com.example.app.data.model.Location
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecentViewModelTest {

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
    fun recent_locations_are_exposed_in_ui_state() = runTest {
        val repository = FakeWeatherRepositoryContract().apply {
            recentFlow.value = listOf(vladivostok)
        }

        val viewModel = RecentViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isEmpty)
        assertEquals(1, state.locations.size)
        assertEquals("Vladivostok", state.locations.first().name)
    }

    @Test
    fun clear_recent_empties_state_and_calls_repository() = runTest {
        val repository = FakeWeatherRepositoryContract().apply {
            recentFlow.value = listOf(vladivostok)
        }

        val viewModel = RecentViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        viewModel.clearRecent()
        advanceUntilIdle()

        assertTrue(repository.clearedRecent)
        assertTrue(viewModel.uiState.value.locations.isEmpty())
        assertTrue(viewModel.uiState.value.isEmpty)
    }
}