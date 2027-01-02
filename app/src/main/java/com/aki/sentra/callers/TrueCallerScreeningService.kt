package com.aki.sentra.callers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Android's user-selected call-screening role. Only explicit owner BLOCK rules reject calls. */
class TrueCallerScreeningService : CallScreeningService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onScreenCall(details: Call.Details) {
        val number = details.handle?.takeIf { it.scheme == "tel" }?.schemeSpecificPart?.takeIf(String::isNotBlank)
        if (number == null) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        serviceScope.launch {
            val record = try {
                withTimeoutOrNull(SCREENING_TIMEOUT_MILLIS) {
                    withContext(Dispatchers.IO) {
                        val repository = CallerRulesRepository(applicationContext)
                        repository.purgeExpiredHistory()
                        val contactName = LocalCallerContactMatcher.findName(applicationContext, number)
                        repository.recordIncomingCall(number, contactName)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w(TAG, "Local caller lookup failed; allowing call without a rule decision.", failure)
                null
            }
            val response = when (CallerScreeningPolicy.actionFor(record?.profile)) {
                CallerAction.ALLOW -> CallResponse.Builder().build()
                CallerAction.SCREEN -> CallResponse.Builder().setSilenceCall(true).build()
                CallerAction.BLOCK -> CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipNotification(true)
                    .build()
            }
            respondToCall(details, response)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "TrueCallerScreening"
        const val SCREENING_TIMEOUT_MILLIS = 1_800L
    }
}

/** Optional local contact-name match; never requests permission or accesses call logs. */
private object LocalCallerContactMatcher {
    fun findName(context: Context, number: String): String? {
        if (context.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return null
        val lookup = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        return runCatching {
            context.contentResolver.query(lookup, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0)?.trim()?.takeIf(String::isNotBlank) else null
            }
        }.getOrNull()
    }
}
