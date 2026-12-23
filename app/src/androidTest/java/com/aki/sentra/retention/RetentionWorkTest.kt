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
import com.aki.sentra.data.NotificationAttemptEntity
import com.aki.sentra.data.SentraDatabase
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
        val isolatedDatabase = Room.inMemoryDatabaseBuilder(
            context,
            SentraDatabase::class.java
        ).allowMainThreadQueries().build()
        SentraDatabaseProvider.installForTests(isolatedDatabase)
    }

    @After
    fun tearDown() {
        SentraDatabaseProvider.closeForTests()
    }

    @Test
    fun workerPurgesOnlyExpiredTerminalEventsFromIsolatedSharedDatabase() = runBlocking {
        val now = System.currentTimeMillis()
        val expired = now - TimeUnit.DAYS.toMillis(91)
        val recent = now - TimeUnit.DAYS.toMillis(89)
        val dao = database.emergencyEventDao()

        dao.insertBeforeAnyNotificationAttempt(event("expired", "RESOLVED", expired))
        dao.insertBeforeAnyNotificationAttempt(event("active", "ACTIVE", expired))
        dao.insertBeforeAnyNotificationAttempt(event("recent", "DISMISSED", recent))
        dao.insertNotificationAttempt(attempt("attempt-expired", "expired", expired))
        dao.insertNotificationAttempt(attempt("attempt-active", "active", expired))
        dao.insertNotificationAttempt(attempt("attempt-recent", "recent", recent))

        val result = TestListenableWorkerBuilder<RetentionWorker>(context).build().doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertNull(dao.findById("expired"))
        assertNotNull(dao.findById("active"))
        assertNotNull(dao.findById("recent"))
        assertEquals(0, dao.countAttemptsForEvent("expired"))
        assertEquals(1, dao.countAttemptsForEvent("active"))
        assertEquals(1, dao.countAttemptsForEvent("recent"))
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

    private fun attempt(id: String, eventId: String, timestamp: Long) = NotificationAttemptEntity(
        attemptId = id,
        eventId = eventId,
        attemptedAtEpochMillis = timestamp,
        outcome = "ATTEMPT_FAILED",
        platformAcceptedAtEpochMillis = null
    )
}
