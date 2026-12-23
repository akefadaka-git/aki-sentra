package com.aki.sentra.data

import android.content.Context
import androidx.room.Room

/**
 * Single process-wide Room database used by application repositories and background workers.
 * Keep the database name stable so scheduled maintenance operates on application data.
 */
object SentraDatabaseProvider {
    const val DATABASE_NAME = "aki-sentra.db"

    @Volatile
    private var instance: SentraDatabase? = null

    @Volatile
    private var testInstance: SentraDatabase? = null

    fun get(context: Context): SentraDatabase =
        testInstance ?: instance ?: synchronized(this) {
            testInstance ?: instance ?: Room.databaseBuilder(
                context.applicationContext,
                SentraDatabase::class.java,
                DATABASE_NAME
            ).addMigrations(SentraDatabase.MIGRATION_1_2).build().also { instance = it }
        }

    /**
     * Installs an explicitly owned database for instrumentation tests.
     * The production singleton is neither replaced nor closed.
     */
    @Synchronized
    fun installForTests(database: SentraDatabase) {
        testInstance?.close()
        testInstance = database
    }

    /** Closes only the instrumentation-test database; never touches application storage. */
    @Synchronized
    fun closeForTests() {
        testInstance?.close()
        testInstance = null
    }
}
