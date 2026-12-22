package com.aki.sentra.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [EmergencyEventEntity::class], version = 1, exportSchema = true)
abstract class SentraDatabase : RoomDatabase() {
    abstract fun emergencyEventDao(): EmergencyEventDao
}
