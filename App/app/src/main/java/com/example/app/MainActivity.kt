package com.example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import com.example.app.data.preferences.DefaultTab
import com.example.app.ui.components.LoadingState
import com.example.app.ui.navigation.AppNavigation
import com.example.app.ui.navigation.Routes
import com.example.app.ui.theme.WeatherAppTheme
import com.example.app.viewmodel.SearchMode
import com.example.app.viewmodel.SettingsViewModel
import com.example.app.viewmodel.WeatherEvent
import com.example.app.viewmodel.WeatherViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val weatherViewModel: WeatherViewModel = hiltViewModel()
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            val initialDefaultTab = remember(settingsUiState.isLoaded) {
                if (!settingsUiState.isLoaded) {
                    DefaultTab.ALL
                } else {
                    settingsUiState.defaultTab
                }
            }

            val startDestination = when (initialDefaultTab) {
                DefaultTab.ALL -> Routes.WEATHER_LIST
                DefaultTab.FAVORITES -> Routes.WEATHER_LIST
                DefaultTab.RECENT -> Routes.RECENT
                DefaultTab.SAVED -> Routes.SAVED_PLACES
            }

            LaunchedEffect(settingsUiState.isLoaded) {
                if (!settingsUiState.isLoaded) return@LaunchedEffect

                when (initialDefaultTab) {
                    DefaultTab.FAVORITES -> {
                        weatherViewModel.onEvent(
                            WeatherEvent.ModeChanged(SearchMode.FAVORITES)
                        )
                    }
                    else -> {
                        weatherViewModel.onEvent(
                            WeatherEvent.ModeChanged(SearchMode.ALL)
                        )
                    }
                }
            }

            WeatherAppTheme(themeMode = settingsUiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!settingsUiState.isLoaded) {
                        LoadingState(message = "Loading settings...")
                    } else {
                        AppNavigation(
                            viewModel = weatherViewModel,
                            startDestination = startDestination
                        )
                    }
                }
            }
        }
    }
}