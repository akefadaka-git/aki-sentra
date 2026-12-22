package com.aki.sentra.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SentraDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dbName = "sentra-migration-test.db"
    private var database: SentraDatabase? = null

    @Before fun createVersionOneDatabase() {
        context.deleteDatabase(dbName)
        val file = context.getDatabasePath(dbName)
        file.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.version = 1
            db.execSQL(
                """
                CREATE TABLE emergency_events (
                    id TEXT NOT NULL PRIMARY KEY,
                    kind TEXT NOT NULL,
                    state TEXT NOT NULL,
                    createdAtEpochMillis INTEGER NOT NULL,
                    updatedAtEpochMillis INTEGER NOT NULL,
                    ownerAcknowledgedAtEpochMillis INTEGER,
                    closedAtEpochMillis INTEGER,
                    note TEXT
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO emergency_events VALUES " +
                    "('legacy-1','USER_TRIGGERED','ACTIVE',1000,1000,NULL,NULL,NULL)"
            )
        }
    }

    @After fun closeDatabase() {
        database?.close()
        context.deleteDatabase(dbName)
    }

    @Test fun migrationPreservesEventsAndCreatesAttemptLedger() = runBlocking {
        database = Room.databaseBuilder(context, SentraDatabase::class.java, dbName)
            .addMigrations(SentraDatabase.MIGRATION_1_2)
            .build()
        val preserved = database!!.emergencyEventDao().findById("legacy-1")
        assertNotNull(preserved)
        assertEquals("ACTIVE", preserved!!.state)
        database!!.openHelper.writableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='notification_attempts'"
        ).use { cursor -> assertEquals(true, cursor.moveToFirst()) }
    }
}
