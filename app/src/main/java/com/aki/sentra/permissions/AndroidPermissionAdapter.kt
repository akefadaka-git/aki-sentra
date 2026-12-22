package com.aki.sentra.permissions

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

/** Reads live Android permission state. A cached grant is never treated as authoritative. */
class AndroidPermissionAdapter(
    private val context: Context,
    private val ownerControls: OwnerControlRepository
) {
    suspend fun readState(activity: Activity, capability: Capability): PermissionState {
        if (capability == Capability.LOCAL_NOTES ||
            capability == Capability.LOCAL_EMERGENCY_HISTORY
        ) return PermissionState.NOT_REQUIRED

        if (capability == Capability.EXACT_ALARM) {
            // Exact alarms are not part of the enabled v1 reminder implementation.
            return PermissionState.UNAVAILABLE
        }

        if (capability == Capability.POST_NOTIFICATIONS && Build.VERSION.SDK_INT < 33) {
            val enabled = context.getSystemService(NotificationManager::class.java)
                ?.areNotificationsEnabled() == true
            return if (enabled) PermissionState.GRANTED else PermissionState.PERMANENTLY_DENIED
        }

        val permission = when (capability) {
            Capability.CONTACTS -> Manifest.permission.READ_CONTACTS
            Capability.POST_NOTIFICATIONS -> Manifest.permission.POST_NOTIFICATIONS
            else -> return PermissionState.UNAVAILABLE
        }
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            return PermissionState.GRANTED
        }
        if (!ownerControls.wasPermissionRequested(capability)) return PermissionState.NOT_REQUESTED
        return if (activity.shouldShowRequestPermissionRationale(permission)) {
            PermissionState.DENIED
        } else {
            PermissionState.PERMANENTLY_DENIED
        }
    }

    suspend fun mayExecute(activity: Activity, capability: Capability): Boolean =
        CapabilityPolicy.mayExecute(CapabilityAccess(capability, readState(activity, capability)))

    suspend fun markRequested(capability: Capability) {
        ownerControls.markPermissionRequested(capability)
    }

    fun settingsIntent(capability: Capability): Intent =
        if (capability == Capability.POST_NOTIFICATIONS) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
}
