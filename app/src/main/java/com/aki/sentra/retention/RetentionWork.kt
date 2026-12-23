package com.aki.sentra.retention

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.room.Room
import com.aki.sentra.data.SentraDatabase
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal const val RETENTION_DATABASE_NAME = "sentra-retention.db"
const val RETENTION_WORK_NAME = "aki-sentra-retention-daily"

object RetentionScheduler {
    /** WorkManager persists unique periodic work and restores it after device reboot. */
    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<RetentionWorker>(1, TimeUnit.DAYS)
            .addTag(RETENTION_WORK_NAME)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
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
        val database = Room.databaseBuilder(
            applicationContext,
            SentraDatabase::class.java,
            RETENTION_DATABASE_NAME
        ).addMigrations(SentraDatabase.MIGRATION_1_2).build()

        try {
            val now = System.currentTimeMillis()
            val retentionMillis = TimeUnit.DAYS.toMillis(90)
            val cutoff = (now - retentionMillis).coerceAtLeast(0L)
            database.emergencyEventDao().purgeClosedBefore(cutoff)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        } finally {
            database.close()
        }
    }
}
