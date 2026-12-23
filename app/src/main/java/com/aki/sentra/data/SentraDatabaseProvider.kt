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

    fun get(context: Context): SentraDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                SentraDatabase::class.java,
                DATABASE_NAME
            ).addMigrations(SentraDatabase.MIGRATION_1_2).build().also { instance = it }
        }

    @Synchronized
    fun closeForTests() {
        instance?.close()
        instance = null
    }
}
