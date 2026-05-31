package com.example.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.app.data.preferences.DefaultTab
import com.example.app.ui.screens.RecentScreen
import com.example.app.ui.screens.SavedPlacesScreen
import com.example.app.ui.screens.SettingsScreen
import com.example.app.ui.screens.WeatherDetailScreen
import com.example.app.ui.screens.WeatherListScreen
import com.example.app.viewmodel.RecentViewModel
import com.example.app.viewmodel.SavedPlacesViewModel
import com.example.app.viewmodel.SearchMode
import com.example.app.viewmodel.SettingsViewModel
import com.example.app.viewmodel.WeatherEvent
import com.example.app.viewmodel.WeatherViewModel

object Routes {
    const val WEATHER_LIST = "weather_list"
    const val WEATHER_DETAIL = "weather_detail/{id}"
    const val RECENT = "recent"
    const val SETTINGS = "settings"
    const val SAVED_PLACES = "saved_places"

    fun detail(id: Int) = "weather_detail/$id"
}

@Composable
fun AppNavigation(
    viewModel: WeatherViewModel,
    startDestination: String
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    fun navigateBackOrHome() {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate(Routes.WEATHER_LIST) {
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    fun navigateToDefaultTab(defaultTab: DefaultTab) {
        when (defaultTab) {
            DefaultTab.ALL -> {
                viewModel.onEvent(WeatherEvent.ModeChanged(SearchMode.ALL))
                navController.navigate(Routes.WEATHER_LIST) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            DefaultTab.FAVORITES -> {
                viewModel.onEvent(WeatherEvent.ModeChanged(SearchMode.FAVORITES))
                navController.navigate(Routes.WEATHER_LIST) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            DefaultTab.RECENT -> {
                navController.navigate(Routes.RECENT) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            DefaultTab.SAVED -> {
                navController.navigate(Routes.SAVED_PLACES) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.WEATHER_LIST) {
            WeatherListScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onLocationClick = { location ->
                    viewModel.onEvent(WeatherEvent.OpenDetailForLocation(location))
                    navController.navigate(Routes.detail(location.id))
                },
                onRecentClick = {
                    navController.navigate(Routes.RECENT)
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },
                onSavedPlacesClick = {
                    navController.navigate(Routes.SAVED_PLACES)
                }
            )
        }

        composable(
            route = Routes.WEATHER_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: return@composable
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            LaunchedEffect(id) {
                viewModel.onEvent(WeatherEvent.OpenDetail(id))
            }

            WeatherDetailScreen(
                uiState = uiState,
                settingsUiState = settingsUiState,
                onEvent = viewModel::onEvent,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RECENT) {
            val recentViewModel: RecentViewModel = hiltViewModel()
            val recentUiState by recentViewModel.uiState.collectAsState()

            RecentScreen(
                uiState = recentUiState,
                onLocationClick = { location ->
                    viewModel.onEvent(WeatherEvent.OpenDetailForLocation(location))
                    navController.navigate(Routes.detail(location.id))
                },
                onClearClick = {
                    recentViewModel.clearRecent()
                },
                onBack = { navigateBackOrHome() }
            )
        }

        composable(Routes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            SettingsScreen(
                uiState = settingsUiState,
                onBack = { navigateToDefaultTab(settingsUiState.defaultTab) },
                onTemperatureUnitChange = settingsViewModel::setTemperatureUnit,
                onThemeModeChange = settingsViewModel::setThemeMode,
                onShowWindChange = settingsViewModel::setShowWind,
                onDefaultTabChange = settingsViewModel::setDefaultTab,
                onCacheTtlChange = settingsViewModel::setCacheTtlHours,
                onBackgroundRefreshChange = settingsViewModel::setBackgroundRefreshEnabled
            )
        }

        composable(Routes.SAVED_PLACES) {
            val savedPlacesViewModel: SavedPlacesViewModel = hiltViewModel()
            val savedPlacesUiState by savedPlacesViewModel.uiState.collectAsState()

            SavedPlacesScreen(
                uiState = savedPlacesUiState,
                onLocationClick = { location ->
                    viewModel.onEvent(WeatherEvent.OpenDetailForLocation(location))
                    navController.navigate(Routes.detail(location.id))
                },
                onRemoveClick = savedPlacesViewModel::removeSavedPlace,
                onPinnedChange = savedPlacesViewModel::updatePinned,
                onNoteSave = savedPlacesViewModel::updateNote,
                onBack = { navigateBackOrHome() }
            )
        }
    }
}