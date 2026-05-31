package com.example.app.worker

interface RefreshScheduler {
    fun enqueue()
    fun cancel()
    fun sync(enabled: Boolean)
}