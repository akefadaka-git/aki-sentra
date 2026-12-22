package com.aki.sentra.permissions

enum class Capability {
    LOCAL_NOTES,
    LOCAL_EMERGENCY_HISTORY,
    POST_NOTIFICATIONS,
    EXACT_ALARM,
    CONTACTS
}

enum class PermissionState {
    NOT_REQUIRED,
    NOT_REQUESTED,
    GRANTED,
    DENIED,
    PERMANENTLY_DENIED,
    UNAVAILABLE
}

data class CapabilityAccess(
    val capability: Capability,
    val permissionState: PermissionState
) {
    val isAvailable: Boolean
        get() = permissionState == PermissionState.NOT_REQUIRED ||
            permissionState == PermissionState.GRANTED
}

enum class AndroidRole {
    DEFAULT_DIALER,
    DEFAULT_SMS,
    CALL_SCREENING
}

enum class RoleState {
    HELD,
    AVAILABLE_NOT_HELD,
    UNAVAILABLE,
    UNSUPPORTED
}

data class RoleAccess(
    val role: AndroidRole,
    val state: RoleState,
    val requestSupported: Boolean
)

object CapabilityPolicy {
    fun mayExecute(access: CapabilityAccess): Boolean = access.isAvailable

    fun shouldOfferFeatureTriggeredOnboarding(access: CapabilityAccess): Boolean =
        access.permissionState == PermissionState.NOT_REQUESTED

    fun shouldExplainSettingsRoute(access: CapabilityAccess): Boolean =
        access.permissionState == PermissionState.PERMANENTLY_DENIED

    fun mayRequestAtFirstLaunch(capability: Capability): Boolean = false

    fun mayOfferRoleRequest(access: RoleAccess): Boolean =
        access.requestSupported && access.state == RoleState.AVAILABLE_NOT_HELD
}
