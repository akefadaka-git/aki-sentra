package com.aki.sentra.emergency

enum class EmergencyState { ACTIVE, RESOLVED, DISMISSED }
enum class EmergencyKind { USER_TRIGGERED, FAMILY_CHECK_IN, DEVICE_SIGNAL }

data class EmergencyEvent(
    val id: String,
    val kind: EmergencyKind,
    val state: EmergencyState,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val ownerAcknowledgedAtEpochMillis: Long? = null,
    val closedAtEpochMillis: Long? = null,
    val note: String? = null
) {
    init {
        require(id.isNotBlank())
        require(createdAtEpochMillis >= 0)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
        require(ownerAcknowledgedAtEpochMillis == null || ownerAcknowledgedAtEpochMillis >= createdAtEpochMillis)
        require(closedAtEpochMillis == null || closedAtEpochMillis >= createdAtEpochMillis)
        require((state == EmergencyState.ACTIVE) == (closedAtEpochMillis == null))
    }
}
