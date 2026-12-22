package com.aki.sentra.permissions

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Queries actual Android role state. Role requests stay disabled until the corresponding
 * Telecom/SMS service implementation and its platform contract are present in the app.
 */
class AndroidRoleAdapter(private val context: Context) {
    fun readState(role: AndroidRole): RoleAccess {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return RoleAccess(role, RoleState.UNAVAILABLE, requestSupported = false)
        }
        val manager = context.getSystemService(RoleManager::class.java)
            ?: return RoleAccess(role, RoleState.UNAVAILABLE, requestSupported = false)
        val roleName = roleName(role)
        if (!manager.isRoleAvailable(roleName)) {
            return RoleAccess(role, RoleState.UNAVAILABLE, requestSupported = false)
        }
        if (manager.isRoleHeld(roleName)) {
            return RoleAccess(role, RoleState.HELD, requestSupported = false)
        }
        return RoleAccess(role, RoleState.UNSUPPORTED, requestSupported = false)
    }

    fun mayUseRole(role: AndroidRole): Boolean = readState(role).state == RoleState.HELD

    fun requestIntent(role: AndroidRole): Intent? {
        val access = readState(role)
        if (!CapabilityPolicy.mayOfferRoleRequest(access)) return null
        val manager = context.getSystemService(RoleManager::class.java) ?: return null
        return manager.createRequestRoleIntent(roleName(role))
    }

    private fun roleName(role: AndroidRole): String = when (role) {
        AndroidRole.DEFAULT_DIALER -> RoleManager.ROLE_DIALER
        AndroidRole.DEFAULT_SMS -> RoleManager.ROLE_SMS
        AndroidRole.CALL_SCREENING -> RoleManager.ROLE_CALL_SCREENING
    }
}
