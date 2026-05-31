package com.example.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey
    val locationId: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val region: String?,
    val timezone: String,
    val cachedAt: Long,
    val currentTime: String,
    val currentTemp: Double,
    val weatherCode: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val isDay: Int,
    val hourlyJson: String,
    val dailyJson: String
)