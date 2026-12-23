package com.aki.sentra.retention

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import com.aki.sentra.data.EmergencyEventEntity
import com.aki.sentra.data.SentraDatabase
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RetentionWorkTest {
    private lateinit var context: Context
    private lateinit var database: SentraDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(RETENTION_DATABASE_NAME)
        database = Room.databaseBuilder(
            context,
            SentraDatabase::class.java,
            RETENTION_DATABASE_NAME
        ).addMigrations(SentraDatabase.MIGRATION_1_2).build()
    }

    @After
    fun tearDown() {
        database.close()
        WorkManager.getInstance(context).cancelAllWork()
        context.deleteDatabase(RETENTION_DATABASE_NAME)
    }

    @Test
    fun workerPurgesExpiredTerminalEventsAndPreservesActiveEvents() = runBlocking {
        val now = System.currentTimeMillis()
        val expired = now - TimeUnit.DAYS.toMillis(91)
        val dao = database.emergencyEventDao()
        dao.insertBeforeAnyNotificationAttempt(event("expired", "RESOLVED", expired))
        dao.insertBeforeAnyNotificationAttempt(event("active", "ACTIVE", expired))

        val result = TestListenableWorkerBuilder<RetentionWorker>(context).build().doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertNull(dao.findById("expired"))
        assertNotNull(dao.findById("active"))
    }

    @Test
    fun schedulerKeepsOneUniquePeriodicWorkAcrossRepeatedStartupReconciliation() {
        RetentionScheduler.ensureScheduled(context)
        RetentionScheduler.ensureScheduled(context)

        val infos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(RETENTION_WORK_NAME).get()
        assertEquals(1, infos.size)
        assertEquals(WorkInfo.State.ENQUEUED, infos.single().state)
    }

    private fun event(id: String, state: String, timestamp: Long) = EmergencyEventEntity(
        id = id,
        kind = "USER_TRIGGERED",
        state = state,
        createdAtEpochMillis = timestamp,
        updatedAtEpochMillis = timestamp,
        ownerAcknowledgedAtEpochMillis = null,
        closedAtEpochMillis = if (state == "ACTIVE") null else timestamp,
        note = null
    )
}
