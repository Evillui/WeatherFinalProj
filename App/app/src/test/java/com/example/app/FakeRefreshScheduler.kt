package com.example.app

import com.example.app.worker.RefreshScheduler

class FakeRefreshScheduler : RefreshScheduler {
    var enqueueCalls = 0
    var cancelCalls = 0

    override fun enqueue() {
        enqueueCalls++
    }

    override fun cancel() {
        cancelCalls++
    }

    override fun sync(enabled: Boolean) {
        if (enabled) enqueue() else cancel()
    }
}
