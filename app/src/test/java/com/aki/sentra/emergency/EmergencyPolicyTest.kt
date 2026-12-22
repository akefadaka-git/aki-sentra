package com.aki.sentra.emergency

import org.junit.Assert.*
import org.junit.Test

class EmergencyPolicyTest {
    private fun active() = EmergencyEvent(
        id = "evt-1", kind = EmergencyKind.USER_TRIGGERED, state = EmergencyState.ACTIVE,
        createdAtEpochMillis = 1_000, updatedAtEpochMillis = 1_000
    )

    @Test fun acknowledgementIsRecordedWithoutClosingEvent() {
        val result = EmergencyPolicy.apply(active(), EmergencyAction.Acknowledge(2_000))
        assertEquals(EmergencyState.ACTIVE, result.state)
        assertEquals(2_000L, result.ownerAcknowledgedAtEpochMillis)
        assertNull(result.closedAtEpochMillis)
    }

    @Test fun resolveClosesEventAtSpecifiedTime() {
        val result = EmergencyPolicy.apply(active(), EmergencyAction.Resolve(3_000))
        assertEquals(EmergencyState.RESOLVED, result.state)
        assertEquals(3_000L, result.closedAtEpochMillis)
    }

    @Test fun dismissClosesEventAtSpecifiedTime() {
        val result = EmergencyPolicy.apply(active(), EmergencyAction.Dismiss(3_000))
        assertEquals(EmergencyState.DISMISSED, result.state)
    }

    @Test fun duplicateAcknowledgementIsRejected() {
        val acknowledged = EmergencyPolicy.apply(active(), EmergencyAction.Acknowledge(2_000))
        assertThrows(IllegalArgumentException::class.java) {
            EmergencyPolicy.apply(acknowledged, EmergencyAction.Acknowledge(2_000))
        }
    }

    @Test fun closedEventsAreImmutable() {
        val closed = EmergencyPolicy.apply(active(), EmergencyAction.Resolve(3_000))
        assertThrows(IllegalArgumentException::class.java) {
            EmergencyPolicy.apply(closed, EmergencyAction.Dismiss(4_000))
        }
    }

    @Test fun eventCannotMoveBackwardsInTime() {
        assertThrows(IllegalArgumentException::class.java) {
            EmergencyPolicy.apply(active(), EmergencyAction.Resolve(999))
        }
    }

    @Test fun activeEventsAreRetainedIndefinitelyUntilClosed() {
        assertTrue(EmergencyPolicy.shouldRetain(active(), Long.MAX_VALUE))
    }

    @Test fun resolvedEventsExpireAfterNinetyDays() {
        val closed = EmergencyPolicy.apply(active(), EmergencyAction.Resolve(2_000))
        assertTrue(EmergencyPolicy.shouldRetain(closed, 2_000 + EmergencyPolicy.RESOLVED_RETENTION_MILLIS - 1))
        assertFalse(EmergencyPolicy.shouldRetain(closed, 2_000 + EmergencyPolicy.RESOLVED_RETENTION_MILLIS))
    }

    @Test fun approvedRetentionWindowsAreStable() {
        assertEquals(30L * 24 * 60 * 60 * 1000, EmergencyPolicy.DIAGNOSTIC_RETENTION_MILLIS)
        assertEquals(180L * 24 * 60 * 60 * 1000, EmergencyPolicy.SECURITY_AUDIT_RETENTION_MILLIS)
    }
}
