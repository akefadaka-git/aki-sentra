package com.aki.sentra.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyEventDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBeforeAnyNotificationAttempt(event: EmergencyEventEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotificationAttempt(attempt: NotificationAttemptEntity)

    @Query("SELECT * FROM emergency_events ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<EmergencyEventEntity>>

    @Query("SELECT * FROM emergency_events WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): EmergencyEventEntity?

    @Query("SELECT COUNT(*) FROM notification_attempts WHERE eventId = :eventId")
    suspend fun countAttemptsForEvent(eventId: String): Int

    @Update
    suspend fun update(event: EmergencyEventEntity)

    @Query("DELETE FROM emergency_events WHERE state IN ('RESOLVED', 'DISMISSED') AND closedAtEpochMillis <= :cutoff")
    suspend fun deleteClosedBefore(cutoff: Long): Int

    @Query(
        "DELETE FROM notification_attempts WHERE eventId IN " +
            "(SELECT id FROM emergency_events WHERE state IN ('RESOLVED', 'DISMISSED') " +
            "AND closedAtEpochMillis <= :cutoff)"
    )
    suspend fun deleteAttemptsForClosedBefore(cutoff: Long): Int

    /** Purges expired terminal events and their attempt ledger rows atomically. */
    @Transaction
    suspend fun purgeClosedBefore(cutoff: Long): Int {
        deleteAttemptsForClosedBefore(cutoff)
        return deleteClosedBefore(cutoff)
    }

    @Query("DELETE FROM notification_attempts WHERE attemptedAtEpochMillis <= :cutoff")
    suspend fun deleteNotificationAttemptsBefore(cutoff: Long): Int
}
