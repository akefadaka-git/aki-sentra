package com.aki.sentra.retention

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.aki.sentra.data.SentraDatabaseProvider
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val RETENTION_WORK_NAME = "aki-sentra-retention-daily"

object RetentionScheduler {
    /** WorkManager persists unique periodic work and restores it after device reboot. */
    fun ensureScheduled(context: Context): Operation {
        val request = PeriodicWorkRequestBuilder<RetentionWorker>(1, TimeUnit.DAYS)
            .addTag(RETENTION_WORK_NAME)
            .build()
        return WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            RETENTION_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

class RetentionWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val retentionMillis = TimeUnit.DAYS.toMillis(90)
            val cutoff = (now - retentionMillis).coerceAtLeast(0L)
            SentraDatabaseProvider.get(applicationContext)
                .emergencyEventDao()
                .purgeClosedBefore(cutoff)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
