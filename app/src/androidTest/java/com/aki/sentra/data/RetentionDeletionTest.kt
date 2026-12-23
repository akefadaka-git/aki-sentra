package com.aki.sentra.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RetentionDeletionTest {
    private lateinit var database: SentraDatabase
    private lateinit var dao: EmergencyEventDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SentraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.emergencyEventDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun purgeRemovesExpiredTerminalEventsAndTheirAttemptsButPreservesActiveAndRecentEvents() = runBlocking {
        val cutoff = 1_000_000L
        dao.insertBeforeAnyNotificationAttempt(event("active-old", "ACTIVE", 10L, null))
        dao.insertBeforeAnyNotificationAttempt(event("resolved-expired", "RESOLVED", 20L, cutoff - 1))
        dao.insertBeforeAnyNotificationAttempt(event("dismissed-at-boundary", "DISMISSED", 30L, cutoff))
        dao.insertBeforeAnyNotificationAttempt(event("resolved-recent", "RESOLVED", 40L, cutoff + 1))

        dao.insertNotificationAttempt(attempt("attempt-active", "active-old", 50L))
        dao.insertNotificationAttempt(attempt("attempt-expired", "resolved-expired", 60L))
        dao.insertNotificationAttempt(attempt("attempt-boundary", "dismissed-at-boundary", 70L))
        dao.insertNotificationAttempt(attempt("attempt-recent", "resolved-recent", 80L))

        assertEquals(2, dao.purgeClosedBefore(cutoff))
        assertNotNull(dao.findById("active-old"))
        assertNull(dao.findById("resolved-expired"))
        assertNull(dao.findById("dismissed-at-boundary"))
        assertNotNull(dao.findById("resolved-recent"))
        assertEquals(1, dao.countAttemptsForEvent("active-old"))
        assertEquals(0, dao.countAttemptsForEvent("resolved-expired"))
        assertEquals(0, dao.countAttemptsForEvent("dismissed-at-boundary"))
        assertEquals(1, dao.countAttemptsForEvent("resolved-recent"))

        // Re-running the same cutoff is safe and does not delete additional rows.
        assertEquals(0, dao.purgeClosedBefore(cutoff))
    }

    @Test
    fun attemptLedgerDeletionIsIdempotentAtInclusiveCutoff() = runBlocking {
        val cutoff = 500L
        dao.insertNotificationAttempt(attempt("old-attempt", "event-a", cutoff - 1))
        dao.insertNotificationAttempt(attempt("boundary-attempt", "event-b", cutoff))
        dao.insertNotificationAttempt(attempt("new-attempt", "event-c", cutoff + 1))

        assertEquals(2, dao.deleteNotificationAttemptsBefore(cutoff))
        assertEquals(0, dao.deleteNotificationAttemptsBefore(cutoff))
        assertEquals(0, dao.countAttemptsForEvent("event-a"))
        assertEquals(0, dao.countAttemptsForEvent("event-b"))
        assertEquals(1, dao.countAttemptsForEvent("event-c"))
    }

    private fun event(
        id: String,
        state: String,
        createdAt: Long,
        closedAt: Long?
    ) = EmergencyEventEntity(
        id = id,
        kind = "USER_TRIGGERED",
        state = state,
        createdAtEpochMillis = createdAt,
        updatedAtEpochMillis = closedAt ?: createdAt,
        ownerAcknowledgedAtEpochMillis = null,
        closedAtEpochMillis = closedAt,
        note = null
    )

    private fun attempt(id: String, eventId: String, at: Long) = NotificationAttemptEntity(
        attemptId = id,
        eventId = eventId,
        attemptedAtEpochMillis = at,
        outcome = "ATTEMPT_FAILED",
        platformAcceptedAtEpochMillis = null
    )
}
