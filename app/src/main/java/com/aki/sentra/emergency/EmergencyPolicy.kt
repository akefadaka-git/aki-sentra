package com.aki.sentra.emergency

sealed interface EmergencyAction {
    data class Acknowledge(val at: Long) : EmergencyAction
    data class Resolve(val at: Long) : EmergencyAction
    data class Dismiss(val at: Long) : EmergencyAction
}

object EmergencyPolicy {
    fun apply(event: EmergencyEvent, action: EmergencyAction): EmergencyEvent {
        val at = when (action) {
            is EmergencyAction.Acknowledge -> action.at
            is EmergencyAction.Resolve -> action.at
            is EmergencyAction.Dismiss -> action.at
        }
        require(at >= event.updatedAtEpochMillis) { "Action time cannot precede the last event update." }
        require(event.state == EmergencyState.ACTIVE) { "Closed events are immutable." }
        return when (action) {
            is EmergencyAction.Acknowledge -> {
                require(event.ownerAcknowledgedAtEpochMillis == null) { "Event already acknowledged." }
                event.copy(ownerAcknowledgedAtEpochMillis = at, updatedAtEpochMillis = at)
            }
            is EmergencyAction.Resolve -> event.copy(
                state = EmergencyState.RESOLVED,
                closedAtEpochMillis = at,
                updatedAtEpochMillis = at
            )
            is EmergencyAction.Dismiss -> event.copy(
                state = EmergencyState.DISMISSED,
                closedAtEpochMillis = at,
                updatedAtEpochMillis = at
            )
        }
    }

    fun shouldRetain(event: EmergencyEvent, nowEpochMillis: Long): Boolean {
        require(nowEpochMillis >= 0)
        return when (event.state) {
            EmergencyState.ACTIVE -> true
            EmergencyState.RESOLVED, EmergencyState.DISMISSED ->
                event.closedAtEpochMillis?.let {
                    RetentionPolicy.shouldRetain(it, nowEpochMillis, RESOLVED_RETENTION_MILLIS)
                } ?: false
        }
    }

    const val RESOLVED_RETENTION_MILLIS: Long = 90L * 24 * 60 * 60 * 1000
    const val DIAGNOSTIC_RETENTION_MILLIS: Long = 30L * 24 * 60 * 60 * 1000
    const val SECURITY_AUDIT_RETENTION_MILLIS: Long = 180L * 24 * 60 * 60 * 1000
}
