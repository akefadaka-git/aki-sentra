package com.aki.sentra

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private data class DeviceContact(
    val id: Long,
    val lookupKey: String,
    val name: String,
    val phone: String?
)

@Composable
fun ContactsScreen(context: Context) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var contacts by remember { mutableStateOf(emptyList<DeviceContact>()) }
    var query by remember { mutableStateOf("") }
    var hasPermission by remember {
        mutableStateOf(context.checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) contacts = readDeviceContacts(context)
    }

    fun refresh() {
        hasPermission = context.checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        contacts = if (hasPermission) readDeviceContacts(context) else emptyList()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { refresh() }

    val visible = contacts.filter {
        query.isBlank() || it.name.contains(query, true) || it.phone.orEmpty().contains(query)
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CONTACTS", color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text("Your people, managed on this device", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Search contacts") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = {
                context.startActivity(Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI)
                    .setType(ContactsContract.Contacts.CONTENT_TYPE))
            }, modifier = Modifier.weight(1f)) { Text("Create contact") }
            OutlinedButton(onClick = { refresh() }) { Text("Refresh") }
        }
        if (!hasPermission) {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contacts permission required", fontWeight = FontWeight.SemiBold)
                    Text("SENTRA reads contacts only after you grant Android's READ_CONTACTS permission. Creating and editing are handled by the Android Contacts app.")
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) }) {
                        Text("Allow contacts access")
                    }
                }
            }
        } else if (visible.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (contacts.isEmpty()) "No contacts found" else "No matching contacts",
                        fontWeight = FontWeight.SemiBold)
                    Text(if (contacts.isEmpty()) "Create a contact to add someone to your device address book."
                        else "Try another name or phone number.")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visible, key = { it.id }) { contact ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(contact.name, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium)
                            Text(contact.phone ?: "No phone number",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    enabled = !contact.phone.isNullOrBlank(),
                                    onClick = {
                                        context.startActivity(Intent(Intent.ACTION_DIAL,
                                            Uri.fromParts("tel", contact.phone, null)))
                                    }
                                ) { Text("Call") }
                                OutlinedButton(onClick = {
                                    val uri = ContactsContract.Contacts.getLookupUri(contact.id, contact.lookupKey)
                                    context.startActivity(Intent(Intent.ACTION_EDIT, uri))
                                }) { Text("Edit") }
                                TextButton(onClick = {
                                    val uri = ContactsContract.Contacts.getLookupUri(contact.id, contact.lookupKey)
                                    context.startActivity(Intent(Intent.ACTION_DELETE, uri))
                                }) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        }
        Text("Privacy: contact data is queried from Android's local Contacts Provider. SENTRA does not upload or archive this list.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)
    }
}

private fun readDeviceContacts(context: Context): List<DeviceContact> {
    val result = mutableListOf<DeviceContact>()
    val resolver = context.contentResolver
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
        ContactsContract.Contacts.LOOKUP_KEY,
        ContactsContract.Contacts.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )
    resolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        projection, null, null,
        "${ContactsContract.Contacts.DISPLAY_NAME} COLLATE NOCASE ASC"
    )?.use { cursor ->
        val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
        val lookupIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
        val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
        val phoneIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val seen = mutableSetOf<Long>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idIndex)
            if (seen.add(id)) result += DeviceContact(
                id = id,
                lookupKey = cursor.getString(lookupIndex).orEmpty(),
                name = cursor.getString(nameIndex).orEmpty().ifBlank { "Unnamed contact" },
                phone = cursor.getString(phoneIndex)
            )
        }
    }
    return result
}
