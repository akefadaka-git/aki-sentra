package com.aki.sentra.callers

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.callerIntelligenceStore by preferencesDataStore(name = "caller_intelligence")
private const val PROFILE_PREFIX = "caller_profile_"

enum class CallerAction(val label: String) {
    ALLOW("Allow"),
    SCREEN("Screen"),
    BLOCK("Block")
}

data class CallerProfile(
    val phoneNumber: String,
    val displayName: String?,
    val identitySource: String,
    val action: CallerAction,
    val userManaged: Boolean,
    val firstSeenAt: Long,
    val lastCallAt: Long?,
    val callCount: Int,
    val lastRepeatAt: Long?
)

enum class CallerOccasion(val label: String) {
    NONE("Off"),
    MEETING("Meeting"),
    CHURCH("Church"),
    CLASS("Class"),
    SLEEP("Sleep"),
    TRAVEL("Travel")
}

data class IncomingCallRecord(
    val profile: CallerProfile,
    val repeatWithinWindow: Boolean,
    val repeatEscalationEligible: Boolean
)

object CallerScreeningPolicy {
    const val REPEAT_WINDOW_MILLIS = 15L * 60L * 1000L
    const val HISTORY_RETENTION_MILLIS = 30L * 24L * 60L * 60L * 1000L

    fun normalizeNumber(raw: String): String = buildString {
        raw.forEach { char ->
            when {
                char in '0'..'9' -> append(char)
                char == '+' && isEmpty() -> append(char)
            }
        }
    }

    fun actionFor(profile: CallerProfile?): CallerAction = profile?.action ?: CallerAction.ALLOW

    fun mayEscalateRepeat(profile: CallerProfile, repeat: Boolean, occasion: CallerOccasion): Boolean =
        repeat && occasion != CallerOccasion.NONE && profile.action == CallerAction.ALLOW &&
            (profile.userManaged || profile.identitySource == "LOCAL_CONTACT")

    fun isRepeatCall(previousCallAt: Long?, now: Long): Boolean =
        previousCallAt != null && now >= previousCallAt && now - previousCallAt <= REPEAT_WINDOW_MILLIS

    fun isRecentlyRepeated(profile: CallerProfile, now: Long): Boolean =
        profile.lastRepeatAt != null && now >= profile.lastRepeatAt &&
            now - profile.lastRepeatAt <= REPEAT_WINDOW_MILLIS
}

/** App-private, offline caller rules and minimal incoming-call metadata. */
class CallerRulesRepository(context: Context) {
    private val store = context.applicationContext.callerIntelligenceStore

    val activeOccasion: Flow<CallerOccasion> = store.data.map { preferences ->
        runCatching { CallerOccasion.valueOf(preferences[OCCASION_KEY] ?: CallerOccasion.NONE.name) }
            .getOrDefault(CallerOccasion.NONE)
    }

    suspend fun setActiveOccasion(occasion: CallerOccasion) {
        store.edit { it[OCCASION_KEY] = occasion.name }
    }

    val profiles: Flow<List<CallerProfile>> = store.data.map { preferences ->
        preferences.asMap().keys
            .filter { it.name.startsWith(PROFILE_PREFIX) }
            .mapNotNull { key -> preferences[stringPreferencesKey(key.name)]?.let(::decode) }
            .sortedByDescending { it.lastCallAt ?: it.firstSeenAt }
    }

    suspend fun setRule(rawNumber: String, rawName: String, action: CallerAction, now: Long = System.currentTimeMillis()) {
        val number = CallerScreeningPolicy.normalizeNumber(rawNumber)
        require(number.length >= 3) { "Enter a valid phone number." }
        val key = profileKey(number)
        store.edit { preferences ->
            val previous = preferences[key]?.let(::decode)
            val name = rawName.trim().takeIf(String::isNotBlank) ?: previous?.displayName
            preferences[key] = encode(
                CallerProfile(
                    phoneNumber = number,
                    displayName = name,
                    identitySource = if (rawName.isNotBlank()) "OWNER_LABEL" else previous?.identitySource ?: "UNKNOWN",
                    action = action,
                    userManaged = true,
                    firstSeenAt = previous?.firstSeenAt ?: now,
                    lastCallAt = previous?.lastCallAt,
                    callCount = previous?.callCount ?: 0,
                    lastRepeatAt = previous?.lastRepeatAt
                )
            )
        }
    }

    suspend fun removeRule(rawNumber: String) {
        val number = CallerScreeningPolicy.normalizeNumber(rawNumber)
        if (number.isNotBlank()) store.edit { it.remove(profileKey(number)) }
    }

    suspend fun recordIncomingCall(rawNumber: String, contactName: String?, now: Long = System.currentTimeMillis()): IncomingCallRecord {
        val number = CallerScreeningPolicy.normalizeNumber(rawNumber)
        require(number.length >= 3) { "Caller number is unavailable." }
        var result: IncomingCallRecord? = null
        val key = profileKey(number)
        store.edit { preferences ->
            val previous = preferences[key]?.let(::decode)
            val occasion = runCatching { CallerOccasion.valueOf(preferences[OCCASION_KEY] ?: CallerOccasion.NONE.name) }
                .getOrDefault(CallerOccasion.NONE)
            val repeat = CallerScreeningPolicy.isRepeatCall(previous?.lastCallAt, now)
            val withinRetention = previous?.lastCallAt?.let { now >= it && now - it <= CallerScreeningPolicy.HISTORY_RETENTION_MILLIS } == true
            val resolvedName = if (previous?.userManaged == true) previous.displayName
                else contactName?.trim()?.takeIf(String::isNotBlank) ?: previous?.displayName
            val updated = CallerProfile(
                phoneNumber = number,
                displayName = resolvedName,
                identitySource = if (previous?.userManaged == true) previous.identitySource
                    else if (!contactName.isNullOrBlank()) "LOCAL_CONTACT" else previous?.identitySource ?: "UNKNOWN",
                action = if (previous?.userManaged == true) previous.action else when {
                    !contactName.isNullOrBlank() -> CallerAction.ALLOW
                    occasion != CallerOccasion.NONE -> CallerAction.SCREEN
                    else -> CallerAction.ALLOW
                },
                userManaged = previous?.userManaged ?: false,
                firstSeenAt = previous?.firstSeenAt ?: now,
                lastCallAt = now,
                callCount = if (withinRetention) (previous?.callCount ?: 0) + 1 else 1,
                lastRepeatAt = if (repeat) now else previous?.lastRepeatAt
            )
            preferences[key] = encode(updated)
            result = IncomingCallRecord(
                updated,
                repeat,
                CallerScreeningPolicy.mayEscalateRepeat(updated, repeat, occasion)
            )
        }
        return requireNotNull(result)
    }

    /** Expires observed-only profiles after 30 days; owner-created rules survive with history cleared. */
    suspend fun purgeExpiredHistory(now: Long = System.currentTimeMillis()) {
        store.edit { preferences ->
            val keys = preferences.asMap().keys
                .filter { it.name.startsWith(PROFILE_PREFIX) }
                .map { stringPreferencesKey(it.name) }
            keys.forEach { key ->
                val profile = preferences[key]?.let(::decode) ?: return@forEach
                val lastCall = profile.lastCallAt ?: return@forEach
                if (now >= lastCall && now - lastCall > CallerScreeningPolicy.HISTORY_RETENTION_MILLIS) {
                    if (profile.userManaged) {
                        preferences[key] = encode(profile.copy(lastCallAt = null, callCount = 0, lastRepeatAt = null))
                    } else {
                        preferences.remove(key)
                    }
                }
            }
        }
    }

    private fun profileKey(number: String) = stringPreferencesKey(PROFILE_PREFIX + number)

    private companion object {
        val OCCASION_KEY = stringPreferencesKey("active_occasion")
    }

    private fun encode(profile: CallerProfile): String = JSONObject().apply {
        put("phoneNumber", profile.phoneNumber)
        put("displayName", profile.displayName)
        put("identitySource", profile.identitySource)
        put("action", profile.action.name)
        put("userManaged", profile.userManaged)
        put("firstSeenAt", profile.firstSeenAt)
        put("lastCallAt", profile.lastCallAt)
        put("callCount", profile.callCount)
        put("lastRepeatAt", profile.lastRepeatAt)
    }.toString()

    private fun decode(value: String): CallerProfile = JSONObject(value).let { json ->
        CallerProfile(
            phoneNumber = json.getString("phoneNumber"),
            displayName = json.optString("displayName").takeIf(String::isNotBlank),
            identitySource = json.optString("identitySource", "UNKNOWN"),
            action = runCatching { CallerAction.valueOf(json.optString("action", "ALLOW")) }.getOrDefault(CallerAction.ALLOW),
            userManaged = json.optBoolean("userManaged", false),
            firstSeenAt = json.optLong("firstSeenAt"),
            lastCallAt = json.optLong("lastCallAt").takeIf { json.has("lastCallAt") && !json.isNull("lastCallAt") },
            callCount = json.optInt("callCount").coerceAtLeast(0),
            lastRepeatAt = json.optLong("lastRepeatAt").takeIf { json.has("lastRepeatAt") && !json.isNull("lastRepeatAt") }
        )
    }
}
