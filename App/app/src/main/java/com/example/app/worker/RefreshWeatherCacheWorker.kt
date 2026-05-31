package com.example.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.app.data.preferences.SettingsRepository
import com.example.app.data.repository.WeatherRepositoryContract
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RefreshWeatherCacheWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: WeatherRepositoryContract,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val settings = settingsRepository.getSettings()

            if (!settings.backgroundRefreshEnabled) {
                return Result.success()
            }

            repository.clearExpiredWeatherCache(settings.cacheTtlHours)

            val savedPlaces = repository.getSavedPlaces()

            savedPlaces.forEach { savedPlace ->
                repository.refreshWeatherCacheForLocation(savedPlace.location)
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}