package com.aki.sentra.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyEventDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBeforeAnyNotificationAttempt(event: EmergencyEventEntity)

    @Query("SELECT * FROM emergency_events ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<EmergencyEventEntity>>

    @Query("SELECT * FROM emergency_events WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): EmergencyEventEntity?

    @androidx.room.Update
    suspend fun update(event: EmergencyEventEntity)

    @Query("DELETE FROM emergency_events WHERE state IN ('RESOLVED', 'DISMISSED') AND closedAtEpochMillis < :cutoff")
    suspend fun deleteClosedBefore(cutoff: Long): Int
}
