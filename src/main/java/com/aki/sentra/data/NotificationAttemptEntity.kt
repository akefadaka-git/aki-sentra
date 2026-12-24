package com.aki.sentra.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notification_attempts",
    indices = [Index(value = ["eventId", "attemptedAtEpochMillis"])]
)
data class NotificationAttemptEntity(
    @PrimaryKey val attemptId: String,
    val eventId: String,
    val attemptedAtEpochMillis: Long,
    val outcome: String,
    val platformAcceptedAtEpochMillis: Long?
)
