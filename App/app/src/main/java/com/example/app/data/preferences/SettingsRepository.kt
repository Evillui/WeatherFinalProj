package com.example.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            temperatureUnit = TemperatureUnit.valueOf(
                prefs[TEMPERATURE_UNIT] ?: TemperatureUnit.CELSIUS.name
            ),
            themeMode = ThemeMode.valueOf(
                prefs[THEME_MODE] ?: ThemeMode.SYSTEM.name
            ),
            showWind = prefs[SHOW_WIND] ?: true,
            defaultTab = DefaultTab.valueOf(
                prefs[DEFAULT_TAB] ?: DefaultTab.ALL.name
            ),
            cacheTtlHours = prefs[CACHE_TTL_HOURS] ?: 3,
            backgroundRefreshEnabled = prefs[BACKGROUND_REFRESH_ENABLED] ?: true
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        dataStore.edit { prefs ->
            prefs[TEMPERATURE_UNIT] = unit.name
        }
    }

    suspend fun getSettings(): AppSettings {
        return settingsFlow.first()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[THEME_MODE] = mode.name
        }
    }

    suspend fun setShowWind(show: Boolean) {
        dataStore.edit { prefs ->
            prefs[SHOW_WIND] = show
        }
    }

    suspend fun setDefaultTab(tab: DefaultTab) {
        dataStore.edit { prefs ->
            prefs[DEFAULT_TAB] = tab.name
        }
    }

    suspend fun setCacheTtlHours(hours: Int) {
        dataStore.edit { prefs ->
            prefs[CACHE_TTL_HOURS] = hours
        }
    }

    suspend fun setBackgroundRefreshEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[BACKGROUND_REFRESH_ENABLED] = enabled
        }
    }

    companion object {
        private val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val SHOW_WIND = booleanPreferencesKey("show_wind")
        private val DEFAULT_TAB = stringPreferencesKey("default_tab")
        private val CACHE_TTL_HOURS = intPreferencesKey("cache_ttl_hours")
        private val BACKGROUND_REFRESH_ENABLED =
            booleanPreferencesKey("background_refresh_enabled")
    }
}