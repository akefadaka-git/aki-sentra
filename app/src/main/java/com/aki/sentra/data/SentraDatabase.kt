package com.aki.sentra.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EmergencyEventEntity::class, NotificationAttemptEntity::class],
    version = 2,
    exportSchema = true
)
abstract class SentraDatabase : RoomDatabase() {
    abstract fun emergencyEventDao(): EmergencyEventDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_attempts (
                        attemptId TEXT NOT NULL PRIMARY KEY,
                        eventId TEXT NOT NULL,
                        attemptedAtEpochMillis INTEGER NOT NULL,
                        outcome TEXT NOT NULL,
                        platformAcceptedAtEpochMillis INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notification_attempts_eventId_attemptedAtEpochMillis " +
                        "ON notification_attempts (eventId, attemptedAtEpochMillis)"
                )
            }
        }
    }
}
