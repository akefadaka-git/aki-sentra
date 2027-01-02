package com.aki.sentra.callers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallerScreeningPolicyTest {
    @Test fun normalizesNumbersWithoutGuessingCountryCodes() {
        assertEquals("+251911223344", CallerScreeningPolicy.normalizeNumber("+251 911-223-344"))
        assertEquals("0911223344", CallerScreeningPolicy.normalizeNumber("(0911) 223 344"))
    }

    @Test fun unknownNumbersAreAllowedUntilOwnerCreatesARule() {
        assertEquals(CallerAction.ALLOW, CallerScreeningPolicy.actionFor(null))
    }

    @Test fun explicitOwnerRulesDetermineTheScreeningAction() {
        assertEquals(CallerAction.ALLOW, CallerScreeningPolicy.actionFor(profile(CallerAction.ALLOW)))
        assertEquals(CallerAction.SCREEN, CallerScreeningPolicy.actionFor(profile(CallerAction.SCREEN)))
        assertEquals(CallerAction.BLOCK, CallerScreeningPolicy.actionFor(profile(CallerAction.BLOCK)))
    }

    @Test fun repeatCallWindowIncludesFifteenMinuteBoundary() {
        val now = 2_000_000L
        assertTrue(CallerScreeningPolicy.isRepeatCall(now - CallerScreeningPolicy.REPEAT_WINDOW_MILLIS, now))
        assertFalse(CallerScreeningPolicy.isRepeatCall(now - CallerScreeningPolicy.REPEAT_WINDOW_MILLIS - 1, now))
        assertFalse(CallerScreeningPolicy.isRepeatCall(now + 1, now))
        assertFalse(CallerScreeningPolicy.isRepeatCall(null, now))
    }

    @Test fun repeatEscalationRequiresAnActiveOccasionAndTrustedAllowedCaller() {
        val trusted = profile(CallerAction.ALLOW)
        assertTrue(CallerScreeningPolicy.mayEscalateRepeat(trusted, true, CallerOccasion.MEETING))
        assertFalse(CallerScreeningPolicy.mayEscalateRepeat(trusted, true, CallerOccasion.NONE))
        assertFalse(CallerScreeningPolicy.mayEscalateRepeat(profile(CallerAction.BLOCK), true, CallerOccasion.MEETING))
        assertFalse(CallerScreeningPolicy.mayEscalateRepeat(profile(CallerAction.SCREEN), true, CallerOccasion.MEETING))
    }

    @Test fun repeatBadgeExpiresAfterFifteenMinutes() {
        val now = 2_000_000L
        val repeated = profile(CallerAction.SCREEN).copy(lastRepeatAt = now - CallerScreeningPolicy.REPEAT_WINDOW_MILLIS)
        assertTrue(CallerScreeningPolicy.isRecentlyRepeated(repeated, now))
        assertFalse(CallerScreeningPolicy.isRecentlyRepeated(repeated, now + 1))
    }

    private fun profile(action: CallerAction) = CallerProfile(
        phoneNumber = "+251911223344", displayName = "Local profile", identitySource = "OWNER_LABEL",
        action = action, userManaged = true, firstSeenAt = 1_000, lastCallAt = 1_000, callCount = 2, lastRepeatAt = null
    )
}
