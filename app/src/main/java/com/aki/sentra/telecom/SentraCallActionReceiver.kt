package com.aki.sentra.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SentraCallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getStringExtra(EXTRA_CALL_ID) ?: return
        when (intent.action) {
            ACTION_ANSWER -> SentraCallController.answer(id)
            ACTION_REJECT -> SentraCallController.reject(id)
            ACTION_END -> SentraCallController.disconnect(id)
        }
    }

    companion object {
        const val EXTRA_CALL_ID = "com.aki.sentra.telecom.CALL_ID"
        const val ACTION_ANSWER = "com.aki.sentra.telecom.ANSWER"
        const val ACTION_REJECT = "com.aki.sentra.telecom.REJECT"
        const val ACTION_END = "com.aki.sentra.telecom.END"
    }
}