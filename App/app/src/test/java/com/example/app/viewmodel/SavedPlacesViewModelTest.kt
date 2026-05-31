package com.example.app.viewmodel

import com.example.app.FakeWeatherRepositoryContract
import com.example.app.MainDispatcherRule
import com.example.app.data.model.Location
import com.example.app.data.model.SavedPlace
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
class SavedPlacesViewModelTest {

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
    fun saved_places_are_exposed_in_ui_state() = runTest {
        val repository = FakeWeatherRepositoryContract().apply {
            savedPlacesFlow.value = listOf(
                SavedPlace(
                    location = vladivostok,
                    note = "Sea city",
                    isPinned = true,
                    createdAt = 100L,
                    updatedAt = 100L,
                    cachedTemp = 6.0,
                    cachedWeatherCode = 1,
                    cachedAt = 200L
                )
            )
        }

        val viewModel = SavedPlacesViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isEmpty)
        assertEquals(1, state.places.size)
        assertEquals("Sea city", state.places.first().note)
        assertTrue(state.places.first().isPinned)
    }

    @Test
    fun remove_note_and_pin_actions_are_forwarded_to_repository() = runTest {
        val repository = FakeWeatherRepositoryContract().apply {
            savedPlacesFlow.value = listOf(
                SavedPlace(
                    location = vladivostok,
                    note = "",
                    isPinned = false,
                    createdAt = 100L,
                    updatedAt = 100L
                )
            )
        }

        val viewModel = SavedPlacesViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        viewModel.updateNote(locationId = 1, note = "Bring jacket")
        viewModel.updatePinned(locationId = 1, isPinned = true)
        viewModel.removeSavedPlace(locationId = 1)
        advanceUntilIdle()

        assertEquals(1, repository.updatedNoteLocationId)
        assertEquals("Bring jacket", repository.updatedNoteValue)
        assertEquals(1, repository.updatedPinnedLocationId)
        assertEquals(true, repository.updatedPinnedValue)
        assertEquals(1, repository.removedSavedPlaceId)
        assertTrue(viewModel.uiState.value.places.isEmpty())
    }
}