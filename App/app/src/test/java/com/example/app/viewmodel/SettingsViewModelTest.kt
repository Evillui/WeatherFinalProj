package com.example.app.viewmodel

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.app.FakeRefreshScheduler
import com.example.app.MainDispatcherRule
import com.example.app.data.preferences.DefaultTab
import com.example.app.data.preferences.SettingsRepository
import com.example.app.data.preferences.TemperatureUnit
import com.example.app.data.preferences.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createRepository(): SettingsRepository {
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { tempFolder.newFile("settings.preferences_pb") }
        )
        return SettingsRepository(dataStore)
    }

    @Test
    fun settings_are_loaded_from_repository() = runTest {
        val repository = createRepository()
        val scheduler = FakeRefreshScheduler()

        repository.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        repository.setThemeMode(ThemeMode.DARK)
        repository.setShowWind(false)
        repository.setDefaultTab(DefaultTab.RECENT)
        repository.setCacheTtlHours(6)
        repository.setBackgroundRefreshEnabled(false)

        val viewModel = SettingsViewModel(repository, scheduler)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val state = viewModel.uiState.first { it.isLoaded }

        assertTrue(state.isLoaded)
        assertEquals(TemperatureUnit.FAHRENHEIT, state.temperatureUnit)
        assertEquals(ThemeMode.DARK, state.themeMode)
        assertFalse(state.showWind)
        assertEquals(DefaultTab.RECENT, state.defaultTab)
        assertEquals(6, state.cacheTtlHours)
        assertFalse(state.backgroundRefreshEnabled)
    }

}