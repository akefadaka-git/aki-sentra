package com.aki.sentra

import android.app.Application
import com.aki.sentra.retention.RetentionScheduler

class SentraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RetentionScheduler.ensureScheduled(this)
    }
}
