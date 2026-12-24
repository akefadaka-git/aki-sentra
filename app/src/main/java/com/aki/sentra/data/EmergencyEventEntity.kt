package com.aki.sentra.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aki.sentra.emergency.EmergencyEvent
import com.aki.sentra.emergency.EmergencyKind
import com.aki.sentra.emergency.EmergencyState

@Entity(tableName = "emergency_events")
data class EmergencyEventEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val state: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val ownerAcknowledgedAtEpochMillis: Long?,
    val closedAtEpochMillis: Long?,
    val note: String?
) {
    fun toDomain() = EmergencyEvent(
        id, EmergencyKind.valueOf(kind), EmergencyState.valueOf(state),
        createdAtEpochMillis, updatedAtEpochMillis,
        ownerAcknowledgedAtEpochMillis, closedAtEpochMillis, note
    )

    companion object {
        fun from(event: EmergencyEvent) = EmergencyEventEntity(
            event.id, event.kind.name, event.state.name, event.createdAtEpochMillis,
            event.updatedAtEpochMillis, event.ownerAcknowledgedAtEpochMillis,
            event.closedAtEpochMillis, event.note
        )
    }
}
