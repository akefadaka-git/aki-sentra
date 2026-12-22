package com.aki.sentra.permissions

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ownerControlsDataStore by preferencesDataStore(name = "owner_controls")

enum class OwnerFeature(val preferenceKey: String) {
    CONTACT_IMPORT("contact_import_enabled"),
    FAMILY_NOTIFICATIONS("family_notifications_enabled")
}

/** Stores only owner-selected feature switches and permission-request metadata; never content or secrets. */
class OwnerControlRepository(context: Context) {
    private val store = context.applicationContext.ownerControlsDataStore

    val enabledFeatures: Flow<Set<OwnerFeature>> = store.data.map { preferences ->
        OwnerFeature.entries.filterTo(mutableSetOf()) { feature ->
            preferences[booleanPreferencesKey(feature.preferenceKey)] == true
        }
    }

    suspend fun setEnabled(feature: OwnerFeature, enabled: Boolean) {
        store.edit { preferences ->
            preferences[booleanPreferencesKey(feature.preferenceKey)] = enabled
        }
    }

    suspend fun wasPermissionRequested(capability: Capability): Boolean =
        store.data.first()[booleanPreferencesKey(requestedKey(capability))] == true

    suspend fun markPermissionRequested(capability: Capability) {
        store.edit { it[booleanPreferencesKey(requestedKey(capability))] = true }
    }

    private fun requestedKey(capability: Capability) = "permission_requested_${capability.name.lowercase()}"
}
