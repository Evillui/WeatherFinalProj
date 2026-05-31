package com.example.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.preferences.DefaultTab
import com.example.app.data.preferences.SettingsRepository
import com.example.app.data.preferences.TemperatureUnit
import com.example.app.data.preferences.ThemeMode
import com.example.app.worker.RefreshScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val refreshScheduler: RefreshScheduler
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        settingsRepository.settingsFlow
            .map { settings ->
                SettingsUiState(
                    temperatureUnit = settings.temperatureUnit,
                    themeMode = settings.themeMode,
                    showWind = settings.showWind,
                    defaultTab = settings.defaultTab,
                    cacheTtlHours = settings.cacheTtlHours,
                    backgroundRefreshEnabled = settings.backgroundRefreshEnabled,
                    isLoaded = true
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SettingsUiState()
            )

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            settingsRepository.setTemperatureUnit(unit)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setShowWind(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowWind(show)
        }
    }

    fun setDefaultTab(tab: DefaultTab) {
        viewModelScope.launch {
            settingsRepository.setDefaultTab(tab)
        }
    }

    fun setCacheTtlHours(hours: Int) {
        viewModelScope.launch {
            settingsRepository.setCacheTtlHours(hours)
        }
    }

    fun setBackgroundRefreshEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBackgroundRefreshEnabled(enabled)
            refreshScheduler.sync(enabled)
        }
    }
}