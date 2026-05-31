package com.example.app.data.local

import com.example.app.data.model.CurrentWeather
import com.example.app.data.model.DailyForecast
import com.example.app.data.model.HourlyForecast
import com.example.app.data.model.Location
import com.example.app.data.model.WeatherDetail
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.app.data.model.SavedPlace
import com.example.app.data.local.WeatherCacheEntity

fun FavoriteLocationEntity.toLocation(): Location {
    return Location(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timezone = timezone
    )
}

fun RecentLocationEntity.toLocation(): Location {
    return Location(
        id = locationId,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timezone = timezone
    )
}

fun Location.toEntity(
    note: String = "",
    isPinned: Boolean = false
): FavoriteLocationEntity {
    val now = System.currentTimeMillis()
    return FavoriteLocationEntity(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timezone = timezone,
        note = note,
        isPinned = isPinned,
        createdAt = now,
        updatedAt = now
    )
}

fun Location.toRecentEntity(
    openedAt: Long = System.currentTimeMillis()
): RecentLocationEntity {
    return RecentLocationEntity(
        locationId = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timezone = timezone,
        openedAt = openedAt
    )
}

fun WeatherDetail.toCacheEntity(
    cachedAt: Long = System.currentTimeMillis()
): WeatherCacheEntity {
    val gson = Gson()
    return WeatherCacheEntity(
        locationId = location.id,
        name = location.name,
        latitude = location.latitude,
        longitude = location.longitude,
        country = location.country,
        region = location.region,
        timezone = location.timezone,
        cachedAt = cachedAt,
        currentTime = current.time,
        currentTemp = current.temperature,
        weatherCode = current.weathercode,
        windSpeed = current.windspeed,
        windDirection = current.winddirection,
        isDay = current.isDay,
        hourlyJson = gson.toJson(hourlyForecast),
        dailyJson = gson.toJson(dailyForecast)
    )
}

fun WeatherCacheEntity.toWeatherDetail(): WeatherDetail {
    val gson = Gson()

    val hourlyType = object : TypeToken<List<HourlyForecast>>() {}.type
    val dailyType = object : TypeToken<List<DailyForecast>>() {}.type

    val parsedHourly: List<HourlyForecast> =
        gson.fromJson(hourlyJson, hourlyType) ?: emptyList()

    val parsedDaily: List<DailyForecast> =
        gson.fromJson(dailyJson, dailyType) ?: emptyList()

    return WeatherDetail(
        location = Location(
            id = locationId,
            name = name,
            latitude = latitude,
            longitude = longitude,
            country = country,
            region = region,
            timezone = timezone
        ),
        current = CurrentWeather(
            time = currentTime,
            temperature = currentTemp,
            weathercode = weatherCode,
            windspeed = windSpeed,
            winddirection = windDirection,
            isDay = isDay
        ),
        hourlyForecast = parsedHourly,
        dailyForecast = parsedDaily
    )
}

fun FavoriteLocationEntity.toSavedPlace(
    cache: WeatherCacheEntity? = null
): SavedPlace {
    return SavedPlace(
        location = toLocation(),
        note = note,
        isPinned = isPinned,
        createdAt = createdAt,
        updatedAt = updatedAt,
        cachedTemp = cache?.currentTemp,
        cachedWeatherCode = cache?.weatherCode,
        cachedAt = cache?.cachedAt
    )
}