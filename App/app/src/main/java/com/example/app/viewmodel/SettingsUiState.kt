package com.example.app.viewmodel

import com.example.app.data.preferences.DefaultTab
import com.example.app.data.preferences.TemperatureUnit
import com.example.app.data.preferences.ThemeMode

data class SettingsUiState(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showWind: Boolean = true,
    val defaultTab: DefaultTab = DefaultTab.ALL,
    val cacheTtlHours: Int = 3,
    val backgroundRefreshEnabled: Boolean = true,
    val isLoaded: Boolean = false
)