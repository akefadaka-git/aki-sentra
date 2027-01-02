package com.aki.sentra.telecom

import android.os.Bundle
import android.telecom.Call
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        setContent { InCallScreen() }
    }
}

@Composable
private fun InCallScreen() {
    val calls by SentraCallController.calls.collectAsState()
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (calls.isEmpty()) {
                Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("No active calls", style = MaterialTheme.typography.headlineSmall)
                    Text("Call controls appear here when Android Telecom reports a call.")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    item {
                        Text("SENTRA PHONE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        Text("Call controls", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    items(calls, key = { it.id }) { call -> CallControlCard(call) }
                }
            }
        }
    }
}

@Composable
private fun CallControlCard(call: SentraCallSnapshot) {
    val title = call.displayName ?: call.address ?: "Unknown caller"
    val label = when (call.state) {
        Call.STATE_CONNECTING -> "Connecting"
        Call.STATE_DIALING -> "Dialing"
        Call.STATE_RINGING -> "Incoming call"
        Call.STATE_ACTIVE -> "Connected"
        Call.STATE_HOLDING -> "On hold"
        Call.STATE_DISCONNECTING -> "Ending"
        Call.STATE_DISCONNECTED -> "Disconnected"
        else -> "Call state " + call.state
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(call.address.orEmpty(), style = MaterialTheme.typography.bodyLarge)
        Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        if (call.state == Call.STATE_RINGING) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { SentraCallController.answer(call.id) }) { Text("Answer") }
                OutlinedButton(onClick = { SentraCallController.reject(call.id) }) { Text("Decline") }
            }
        } else if (call.state != Call.STATE_DISCONNECTED) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (call.capabilities and Call.Details.CAPABILITY_HOLD != 0) OutlinedButton(onClick = { SentraCallController.hold(call.id) }) { Text("Hold") }
                if (call.capabilities and Call.Details.CAPABILITY_SUPPORT_HOLD != 0) OutlinedButton(onClick = { SentraCallController.unhold(call.id) }) { Text("Resume") }
                Button(onClick = { SentraCallController.disconnect(call.id) }) { Text("End call") }
            }
        }
    }
}