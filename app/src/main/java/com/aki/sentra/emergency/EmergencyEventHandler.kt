package com.aki.sentra.emergency

import com.aki.sentra.data.EmergencyEventDao
import com.aki.sentra.data.EmergencyEventEntity
import com.aki.sentra.data.NotificationAttemptEntity

enum class NotificationOutcome { ATTEMPT_FAILED, PLATFORM_ACCEPTED }

data class NotificationAttemptResult(
    val attemptId: String,
    val attemptedAtEpochMillis: Long,
    val outcome: NotificationOutcome,
    val platformAcceptedAtEpochMillis: Long? = null
)

fun interface EmergencyNotifier {
    suspend fun attempt(event: EmergencyEvent): NotificationAttemptResult
}

/**
 * Persists the emergency event before invoking any notification adapter.
 * Notification delivery is intentionally injected and has no platform implementation in A3.1.
 */
class EmergencyEventHandler(
    private val dao: EmergencyEventDao,
    private val notifier: EmergencyNotifier
) {
    suspend fun recordTrigger(event: EmergencyEvent): NotificationAttemptResult {
        require(event.state == EmergencyState.ACTIVE)
        dao.insertBeforeAnyNotificationAttempt(EmergencyEventEntity.from(event))

        val result = notifier.attempt(event)
        require(result.attemptId.isNotBlank())
        require(result.attemptedAtEpochMillis >= event.createdAtEpochMillis)
        if (result.outcome == NotificationOutcome.PLATFORM_ACCEPTED) {
            require(result.platformAcceptedAtEpochMillis != null)
            require(result.platformAcceptedAtEpochMillis >= result.attemptedAtEpochMillis)
        } else {
            require(result.platformAcceptedAtEpochMillis == null)
        }

        dao.insertNotificationAttempt(
            NotificationAttemptEntity(
                attemptId = result.attemptId,
                eventId = event.id,
                attemptedAtEpochMillis = result.attemptedAtEpochMillis,
                outcome = result.outcome.name,
                platformAcceptedAtEpochMillis = result.platformAcceptedAtEpochMillis
            )
        )
        return result
    }
}
