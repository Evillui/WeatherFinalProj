package com.example.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_locations")
data class RecentLocationEntity(
    @PrimaryKey
    val locationId: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val region: String?,
    val timezone: String,
    val openedAt: Long
)