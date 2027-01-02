package com.aki.sentra.telecom

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Person
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.Call
import android.telecom.InCallService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SentraInCallService : InCallService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val manager by lazy { getSystemService(NotificationManager::class.java) }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "SENTRA calls", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Incoming and ongoing call controls"
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            })
        }
        scope.launch {
            SentraCallController.calls.collect { calls -> calls.forEach(::notifyCall) }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        SentraCallController.attach(call)
    }

    override fun onCallRemoved(call: Call) {
        SentraCallController.detach(call)
        manager.cancel(SentraCallController.idOf(call).hashCode())
        super.onCallRemoved(call)
    }

    override fun onBringToForeground(showDialpad: Boolean) {
        super.onBringToForeground(showDialpad)
        runCatching {
            startActivity(Intent(this, InCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun notifyCall(call: SentraCallSnapshot) {
        val number = call.address.orEmpty()
        val person = Person.Builder().setName(call.displayName ?: number.ifBlank { "Unknown caller" })
            .apply { if (number.isNotBlank()) setUri(Uri.fromParts("tel", number, null)) }.build()
        val id = call.id.hashCode()
        val open = PendingIntent.getActivity(this, id, Intent(this, InCallActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val answer = actionIntent(call.id, SentraCallActionReceiver.ACTION_ANSWER)
        val reject = actionIntent(call.id, SentraCallActionReceiver.ACTION_REJECT)
        val end = actionIntent(call.id, SentraCallActionReceiver.ACTION_END)
        val style = if (call.state == Call.STATE_RINGING) Notification.CallStyle.forIncomingCall(person, reject, answer)
            else Notification.CallStyle.forOngoingCall(person, end)
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.sym_action_call)
            .setContentTitle(call.displayName ?: number.ifBlank { "Unknown caller" })
            .setContentText(if (call.state == Call.STATE_RINGING) "Incoming call" else stateLabel(call.state))
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOngoing(true)
            .setContentIntent(open)
            .setStyle(style)
            .build()
        manager.notify(id, notification)
    }

    private fun actionIntent(id: String, action: String) = PendingIntent.getBroadcast(
        this, 31 * id.hashCode() + action.hashCode(),
        Intent(this, SentraCallActionReceiver::class.java).setAction(action).putExtra(SentraCallActionReceiver.EXTRA_CALL_ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun stateLabel(state: Int) = when (state) {
        Call.STATE_CONNECTING -> "Connecting"
        Call.STATE_DIALING -> "Dialing"
        Call.STATE_ACTIVE -> "In call"
        Call.STATE_HOLDING -> "On hold"
        Call.STATE_DISCONNECTING -> "Ending call"
        else -> "Call in progress"
    }

    companion object { private const val CHANNEL = "sentra_calls" }
}