package com.example.app.viewmodel

import com.example.app.data.model.Location

data class RecentUiState(
    val locations: List<Location> = emptyList(),
    val isEmpty: Boolean = true
)