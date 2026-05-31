package com.example.app.viewmodel

import com.example.app.data.model.SavedPlace

data class SavedPlacesUiState(
    val places: List<SavedPlace> = emptyList(),
    val isEmpty: Boolean = true
)