package com.example.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.repository.WeatherRepositoryContract
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RecentViewModel @Inject constructor(
    private val repository: WeatherRepositoryContract
) : ViewModel() {

    val uiState: StateFlow<RecentUiState> =
        repository.observeRecentLocations()
            .map { locations ->
                RecentUiState(
                    locations = locations,
                    isEmpty = locations.isEmpty()
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = RecentUiState()
            )

    fun clearRecent() {
        viewModelScope.launch {
            repository.clearRecentLocations()
        }
    }
}