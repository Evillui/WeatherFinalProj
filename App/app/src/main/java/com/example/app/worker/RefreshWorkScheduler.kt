package com.example.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefreshWorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : RefreshScheduler {

    companion object {
        private const val WORK_NAME = "refresh_weather_cache"
    }

    override fun enqueue() {
        val request = PeriodicWorkRequestBuilder<RefreshWeatherCacheWorker>(
            6, TimeUnit.HOURS
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    override fun sync(enabled: Boolean) {
        if (enabled) {
            enqueue()
        } else {
            cancel()
        }
    }
}