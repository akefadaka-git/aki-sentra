package com.aki.sentra.emergency

import com.aki.sentra.data.EmergencyEventDao
import com.aki.sentra.data.EmergencyEventEntity
import com.aki.sentra.data.NotificationAttemptEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EmergencyEventHandlerTest {
    @Test fun eventIsPersistedBeforeNotifierIsInvoked() = runBlocking {
        val order = mutableListOf<String>()
        val dao = FakeDao(order)
        val notifier = EmergencyNotifier {
            order += "notify"
            NotificationAttemptResult("attempt-1", 2_000, NotificationOutcome.ATTEMPT_FAILED)
        }
        EmergencyEventHandler(dao, notifier).recordTrigger(event())
        assertEquals(listOf("event-persisted", "notify", "attempt-persisted"), order)
    }

    @Test fun notifierIsNeverCalledWhenEventPersistenceFails() = runBlocking {
        val order = mutableListOf<String>()
        val dao = object : FakeDao(order) {
            override suspend fun insertBeforeAnyNotificationAttempt(event: EmergencyEventEntity) {
                order += "event-persist-failed"
                error("disk failure")
            }
        }
        assertThrows(IllegalStateException::class.java) {
            runBlocking { EmergencyEventHandler(dao, EmergencyNotifier {
                order += "notify"
                NotificationAttemptResult("a", 2_000, NotificationOutcome.ATTEMPT_FAILED)
            }).recordTrigger(event()) }
        }
        assertEquals(listOf("event-persist-failed"), order)
    }

    private fun event() = EmergencyEvent(
        "evt-1", EmergencyKind.USER_TRIGGERED, EmergencyState.ACTIVE, 1_000, 1_000
    )

    private open class FakeDao(private val order: MutableList<String>) : EmergencyEventDao {
        override suspend fun insertBeforeAnyNotificationAttempt(event: EmergencyEventEntity) {
            order += "event-persisted"
        }
        override suspend fun insertNotificationAttempt(attempt: NotificationAttemptEntity) {
            order += "attempt-persisted"
        }
        override fun observeAll(): kotlinx.coroutines.flow.Flow<List<EmergencyEventEntity>> =
            kotlinx.coroutines.flow.emptyFlow()
        override suspend fun findById(id: String): EmergencyEventEntity? = null
        override suspend fun countAttemptsForEvent(eventId: String): Int = 0
        override suspend fun update(event: EmergencyEventEntity) = Unit
        override suspend fun deleteClosedBefore(cutoff: Long): Int = 0
        override suspend fun deleteAttemptsForClosedBefore(cutoff: Long): Int = 0
        override suspend fun deleteNotificationAttemptsBefore(cutoff: Long): Int = 0
    }
}
