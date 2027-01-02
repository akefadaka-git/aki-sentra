package com.aki.sentra.telecom

import android.telecom.Call
import android.telecom.VideoProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

data class SentraCallSnapshot(
    val id: String,
    val address: String?,
    val displayName: String?,
    val state: Int,
    val capabilities: Int
)

object SentraCallController {
    private val callsById = ConcurrentHashMap<String, Call>()
    private val callbacks = ConcurrentHashMap<String, Call.Callback>()
    private val mutableCalls = MutableStateFlow<List<SentraCallSnapshot>>(emptyList())
    val calls = mutableCalls.asStateFlow()

    fun idOf(call: Call) = System.identityHashCode(call).toString()

    fun attach(call: Call) {
        val id = idOf(call)
        callsById[id] = call
        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) = publish()
            override fun onDetailsChanged(call: Call, details: Call.Details) = publish()
        }
        callbacks.put(id, callback)?.let { call.unregisterCallback(it) }
        call.registerCallback(callback)
        publish()
    }

    fun detach(call: Call) {
        val id = idOf(call)
        callbacks.remove(id)?.let { call.unregisterCallback(it) }
        callsById.remove(id)
        publish()
    }

    fun answer(id: String): Boolean = callsById[id]?.let {
        if (it.state != Call.STATE_RINGING) false else { it.answer(VideoProfile.STATE_AUDIO_ONLY); true }
    } ?: false

    fun reject(id: String): Boolean = callsById[id]?.let {
        if (it.state != Call.STATE_RINGING) false else { it.reject(false, null); true }
    } ?: false

    fun disconnect(id: String): Boolean = callsById[id]?.let { it.disconnect(); true } ?: false

    fun hold(id: String): Boolean = callsById[id]?.let {
        if (!it.details.hasCapability(Call.Details.CAPABILITY_HOLD)) false else { it.hold(); true }
    } ?: false

    fun unhold(id: String): Boolean = callsById[id]?.let {
        if (!it.details.hasCapability(Call.Details.CAPABILITY_SUPPORT_HOLD)) false else { it.unhold(); true }
    } ?: false

    private fun publish() {
        mutableCalls.value = callsById.map { (id, call) ->
            val details = call.details
            SentraCallSnapshot(
                id = id,
                address = details.handle?.takeIf { uri -> uri.scheme == "tel" }?.schemeSpecificPart,
                displayName = details.callerDisplayName?.takeIf { name -> name.isNotBlank() },
                state = call.state,
                capabilities = details.callCapabilities
            )
        }.sortedBy { it.id }
    }
}