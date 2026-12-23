package com.aki.sentra.emergency

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetentionPolicyTest {
    @Test fun ninetyDayEmergencyRetentionExpiresAtBoundary() {
        val start = 10_000L
        val duration = EmergencyPolicy.RESOLVED_RETENTION_MILLIS
        assertTrue(RetentionPolicy.shouldRetain(start, start + duration - 1, duration))
        assertFalse(RetentionPolicy.shouldRetain(start, start + duration, duration))
    }

    @Test fun thirtyDayDiagnosticRetentionExpiresAtBoundary() {
        val start = 10_000L
        val duration = EmergencyPolicy.DIAGNOSTIC_RETENTION_MILLIS
        assertTrue(RetentionPolicy.shouldRetain(start, start + duration - 1, duration))
        assertFalse(RetentionPolicy.shouldRetain(start, start + duration, duration))
    }

    @Test fun oneHundredEightyDayAuditRetentionExpiresAtBoundary() {
        val start = 10_000L
        val duration = EmergencyPolicy.SECURITY_AUDIT_RETENTION_MILLIS
        assertTrue(RetentionPolicy.shouldRetain(start, start + duration - 1, duration))
        assertFalse(RetentionPolicy.shouldRetain(start, start + duration, duration))
    }

    @Test fun retentionDoesNotOverflowNearMaximumTimestamp() {
        assertTrue(RetentionPolicy.shouldRetain(Long.MAX_VALUE - 10, Long.MAX_VALUE - 1, 100))
        assertFalse(RetentionPolicy.shouldRetain(Long.MAX_VALUE - 10, Long.MAX_VALUE, 100))
    }
}
