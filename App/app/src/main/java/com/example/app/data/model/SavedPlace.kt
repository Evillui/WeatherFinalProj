package com.example.app.data.model

data class SavedPlace(
    val location: Location,
    val note: String,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val cachedTemp: Double? = null,
    val cachedWeatherCode: Int? = null,
    val cachedAt: Long? = null
)