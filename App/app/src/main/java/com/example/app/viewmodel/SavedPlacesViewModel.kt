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
class SavedPlacesViewModel @Inject constructor(
    private val repository: WeatherRepositoryContract
) : ViewModel() {

    val uiState: StateFlow<SavedPlacesUiState> =
        repository.observeSavedPlaces()
            .map { places ->
                SavedPlacesUiState(
                    places = places,
                    isEmpty = places.isEmpty()
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SavedPlacesUiState()
            )

    fun removeSavedPlace(locationId: Int) {
        viewModelScope.launch {
            repository.removeSavedPlace(locationId)
        }
    }

    fun updateNote(locationId: Int, note: String) {
        viewModelScope.launch {
            repository.updateFavoriteNote(locationId, note)
        }
    }

    fun updatePinned(locationId: Int, isPinned: Boolean) {
        viewModelScope.launch {
            repository.updateFavoritePinned(locationId, isPinned)
        }
    }
}