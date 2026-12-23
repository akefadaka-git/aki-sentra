package com.aki.sentra.retention

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import com.aki.sentra.data.EmergencyEventEntity
import com.aki.sentra.data.SentraDatabaseProvider
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RetentionWorkTest {
    private lateinit var context: Context
    private val database get() = SentraDatabaseProvider.get(context)

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        WorkManager.getInstance(context).cancelAllWork().result.get(30, TimeUnit.SECONDS)
        SentraDatabaseProvider.closeForTests()
        context.deleteDatabase(SentraDatabaseProvider.DATABASE_NAME)
    }

    @After
    fun tearDown() {
        WorkManager.getInstance(context).cancelAllWork().result.get(30, TimeUnit.SECONDS)
        SentraDatabaseProvider.closeForTests()
        context.deleteDatabase(SentraDatabaseProvider.DATABASE_NAME)
    }

    @Test
    fun workerPurgesExpiredTerminalEventsFromSharedApplicationDatabaseAndPreservesActiveEvents() = runBlocking {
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
        RetentionScheduler.ensureScheduled(context).result.get(30, TimeUnit.SECONDS)
        RetentionScheduler.ensureScheduled(context).result.get(30, TimeUnit.SECONDS)

        val infos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(RETENTION_WORK_NAME).get(30, TimeUnit.SECONDS)
        assertEquals(1, infos.size)
        val state = infos.single().state
        assertTrue(
            "Periodic work may be ENQUEUED or RUNNING when queried; actual state was $state",
            state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.RUNNING
        )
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
