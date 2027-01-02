package com.aki.sentra.callers

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CallerRulesRepositoryTest {
    private val repository = CallerRulesRepository(ApplicationProvider.getApplicationContext<Context>())
    private val number = "+251900000041"

    @Before fun clearPriorRule() = runBlocking {
        repository.removeRule(number)
        repository.setActiveOccasion(CallerOccasion.NONE)
    }
    @After fun clearRule() = runBlocking {
        repository.removeRule(number)
        repository.setActiveOccasion(CallerOccasion.NONE)
    }

    @Test fun unknownIncomingCallerIsRecordedButAllowedByDefault() = runBlocking {
        val first = repository.recordIncomingCall(number, null, now = 1_000L)
        assertEquals(CallerAction.ALLOW, first.profile.action)
        assertFalse(first.repeatWithinWindow)
        val second = repository.recordIncomingCall(number, null, now = 2_000L)
        assertEquals(CallerAction.ALLOW, second.profile.action)
        assertTrue(second.repeatWithinWindow)
        assertEquals(2, second.profile.callCount)
    }

    @Test fun repeatedCallNeverOverridesExplicitBlockRule() = runBlocking {
        repository.recordIncomingCall(number, null, now = 1_000L)
        repository.setRule(number, "Owner-blocked number", CallerAction.BLOCK, now = 1_500L)
        val result = repository.recordIncomingCall(number, null, now = 2_000L)
        assertTrue(result.repeatWithinWindow)
        assertFalse(result.repeatEscalationEligible)
        assertEquals(CallerAction.BLOCK, result.profile.action)
    }

    @Test fun unknownCallIsScreenedDuringAnActiveOccasionAndNeverEscalatesByRepetition() = runBlocking {
        repository.setActiveOccasion(CallerOccasion.CHURCH)
        val first = repository.recordIncomingCall(number, null, now = 1_000L)
        assertEquals(CallerAction.SCREEN, first.profile.action)
        val second = repository.recordIncomingCall(number, null, now = 2_000L)
        assertTrue(second.repeatWithinWindow)
        assertFalse(second.repeatEscalationEligible)
        assertEquals(CallerAction.SCREEN, second.profile.action)
        repository.setActiveOccasion(CallerOccasion.NONE)
        val outsideOccasion = repository.recordIncomingCall(number, null, now = 3_000L)
        assertEquals(CallerAction.ALLOW, outsideOccasion.profile.action)
        assertFalse(outsideOccasion.repeatEscalationEligible)
    }

    @Test fun trustedAllowedRepeatCallerIsEligibleOnlyDuringAnActiveOccasion() = runBlocking {
        repository.setActiveOccasion(CallerOccasion.MEETING)
        repository.setRule(number, "Trusted caller", CallerAction.ALLOW, now = 1_000L)
        repository.recordIncomingCall(number, null, now = 1_000L)
        val repeat = repository.recordIncomingCall(number, null, now = 2_000L)
        assertTrue(repeat.repeatEscalationEligible)
        repository.setActiveOccasion(CallerOccasion.NONE)
        val outsideOccasion = repository.recordIncomingCall(number, null, now = 3_000L)
        assertFalse(outsideOccasion.repeatEscalationEligible)
    }

    @Test fun localContactCanBeEligibleForRepeatEscalationButUnknownCannot() = runBlocking {
        repository.setActiveOccasion(CallerOccasion.CLASS)
        val first = repository.recordIncomingCall(number, "Local contact", now = 1_000L)
        assertEquals(CallerAction.ALLOW, first.profile.action)
        val repeat = repository.recordIncomingCall(number, "Local contact", now = 2_000L)
        assertTrue(repeat.repeatEscalationEligible)
    }

    @Test fun observedHistoryExpiresButOwnerRuleRemains() = runBlocking {
        repository.recordIncomingCall(number, null, now = 1_000L)
        repository.purgeExpiredHistory(now = 1_000L + CallerScreeningPolicy.HISTORY_RETENTION_MILLIS + 1)
        assertFalse(repository.profiles.first().any { it.phoneNumber == number })

        repository.setRule(number, "Trusted caller", CallerAction.ALLOW, now = 2_000L)
        repository.recordIncomingCall(number, null, now = 2_000L)
        repository.purgeExpiredHistory(now = 2_000L + CallerScreeningPolicy.HISTORY_RETENTION_MILLIS + 1)
        val retained = repository.profiles.first().single { it.phoneNumber == number }
        assertEquals(CallerAction.ALLOW, retained.action)
        assertEquals(0, retained.callCount)
        assertNull(retained.lastCallAt)
    }
}
