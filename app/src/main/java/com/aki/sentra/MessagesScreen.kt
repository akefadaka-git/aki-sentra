package com.aki.sentra

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aki.sentra.ui.SentraInfoCard
import com.aki.sentra.ui.SentraSectionHeading

internal fun createSmsComposerIntent(recipient: String, message: String): Intent =
    Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.fromParts("smsto", recipient.trim(), null)
        putExtra("sms_body", message)
    }

private fun isValidRecipient(value: String): Boolean {
    val candidate = value.trim()
    return candidate.matches(Regex("^\\+?[0-9][0-9() .-]*$")) &&
        candidate.count(Char::isDigit) >= 3
}

@Composable
internal fun MessagesScreen(onLaunchComposer: (Intent) -> Boolean) {
    // Deliberately use remember, not rememberSaveable: recipient and message are transient.
    var recipient by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var attempted by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SentraSectionHeading("MESSAGING WORKSPACE", "Compose a message")
        Text(
            "Prepare a text message, then review and send it in your device's messaging app.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = recipient,
            onValueChange = { recipient = it; status = null },
            modifier = Modifier.fillMaxWidth().testTag("messages-recipient"),
            label = { Text("Recipient phone number") },
            placeholder = { Text("+251 9XX XXX XXX") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = attempted && !isValidRecipient(recipient)
        )
        if (attempted && !isValidRecipient(recipient)) {
            Text("Enter a valid phone number with at least three digits.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        OutlinedTextField(
            value = message,
            onValueChange = { message = it; status = null },
            modifier = Modifier.fillMaxWidth().testTag("messages-body"),
            label = { Text("Message") },
            placeholder = { Text("Write your message…") },
            minLines = 4,
            maxLines = 8
        )
        Button(
            onClick = {
                attempted = true
                if (isValidRecipient(recipient) && message.isNotBlank()) {
                    status = if (onLaunchComposer(createSmsComposerIntent(recipient, message))) {
                        "Messaging app opened. Review and send there; SENTRA cannot verify delivery."
                    } else {
                        "No compatible messaging app is available on this device."
                    }
                } else if (message.isBlank()) {
                    status = "Write a message before continuing."
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("messages-open-composer"),
            enabled = true
        ) {
            Text("Continue in messaging app")
        }
        if (status != null) {
            Text(status!!, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, modifier = Modifier.testTag("messages-status"))
        }
        SentraInfoCard(
            "Local-first boundary",
            "SENTRA does not send, read, receive, or archive SMS. Your recipient and message stay in this screen's temporary state and are handed to the messaging app only when you continue."
        )
        SentraInfoCard(
            "Owner-controlled delivery",
            "Review the recipient and message in your messaging app and press Send there. SENTRA receives no delivery receipt."
        )
    }
}
