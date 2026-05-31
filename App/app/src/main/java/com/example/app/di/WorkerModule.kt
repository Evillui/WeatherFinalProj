package com.example.app.di

import com.example.app.worker.RefreshScheduler
import com.example.app.worker.RefreshWorkScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerModule {

    @Binds
    @Singleton
    abstract fun bindRefreshScheduler(
        impl: RefreshWorkScheduler
    ): RefreshScheduler
}