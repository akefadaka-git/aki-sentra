package com.aki.sentra.permissions

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityPolicyTest {
    @Test fun unrelatedLocalFeaturesRemainAvailableWithoutPrivilegedPermissions() {
        assertTrue(CapabilityPolicy.mayExecute(
            CapabilityAccess(Capability.LOCAL_NOTES, PermissionState.NOT_REQUIRED)
        ))
        assertTrue(CapabilityPolicy.mayExecute(
            CapabilityAccess(Capability.LOCAL_EMERGENCY_HISTORY, PermissionState.NOT_REQUIRED)
        ))
    }

    @Test fun deniedPermissionBlocksOnlyItsCapability() {
        val notification = CapabilityAccess(Capability.POST_NOTIFICATIONS, PermissionState.DENIED)
        val localNotes = CapabilityAccess(Capability.LOCAL_NOTES, PermissionState.NOT_REQUIRED)
        assertFalse(CapabilityPolicy.mayExecute(notification))
        assertTrue(CapabilityPolicy.mayExecute(localNotes))
    }

    @Test fun onboardingIsFeatureTriggeredOnlyWhenPermissionHasNotBeenRequested() {
        assertTrue(CapabilityPolicy.shouldOfferFeatureTriggeredOnboarding(
            CapabilityAccess(Capability.POST_NOTIFICATIONS, PermissionState.NOT_REQUESTED)
        ))
        assertFalse(CapabilityPolicy.shouldOfferFeatureTriggeredOnboarding(
            CapabilityAccess(Capability.POST_NOTIFICATIONS, PermissionState.DENIED)
        ))
    }

    @Test fun permanentlyDeniedPermissionExplainsSettingsRoute() {
        assertTrue(CapabilityPolicy.shouldExplainSettingsRoute(
            CapabilityAccess(Capability.POST_NOTIFICATIONS, PermissionState.PERMANENTLY_DENIED)
        ))
    }

    @Test fun noSensitivePermissionIsRequestedAtFirstLaunch() {
        Capability.entries.forEach { assertFalse(CapabilityPolicy.mayRequestAtFirstLaunch(it)) }
    }

    @Test fun unavailableCapabilityDoesNotBecomeGrantedByAssumption() {
        assertFalse(CapabilityPolicy.mayExecute(
            CapabilityAccess(Capability.EXACT_ALARM, PermissionState.UNAVAILABLE)
        ))
    }

    @Test fun incompleteAndroidRolesCannotBeRequested() {
        AndroidRole.entries.forEach { role ->
            val access = RoleAccess(role, RoleState.UNSUPPORTED, requestSupported = false)
            assertFalse(CapabilityPolicy.mayOfferRoleRequest(access))
        }
    }

    @Test fun roleRequestRequiresSupportedIntegrationAndAvailableUnheldRole() {
        val access = RoleAccess(AndroidRole.DEFAULT_DIALER, RoleState.AVAILABLE_NOT_HELD, requestSupported = true)
        assertTrue(CapabilityPolicy.mayOfferRoleRequest(access))
        assertFalse(CapabilityPolicy.mayOfferRoleRequest(access.copy(requestSupported = false)))
        assertFalse(CapabilityPolicy.mayOfferRoleRequest(access.copy(state = RoleState.HELD)))
    }
}
