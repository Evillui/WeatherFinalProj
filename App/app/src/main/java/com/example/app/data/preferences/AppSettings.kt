package com.example.app.data.preferences

data class AppSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showWind: Boolean = true,
    val defaultTab: DefaultTab = DefaultTab.ALL,
    val cacheTtlHours: Int = 3,
    val backgroundRefreshEnabled: Boolean = true
)

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class DefaultTab {
    ALL,
    FAVORITES,
    RECENT,
    SAVED
}