package com.aki.sentra

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aki.sentra.communications.AndroidContactsRepository
import com.aki.sentra.communications.ContactRecord
import com.aki.sentra.communications.ContactsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ContactsScreen(context: Context, repository: ContactsRepository = remember(context) { AndroidContactsRepository(context) }) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var contacts by remember { mutableStateOf(emptyList<ContactRecord>()) }
    var query by rememberSaveable { mutableStateOf("") }
    var readAllowed by remember { mutableStateOf(context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) }
    var writeAllowed by remember { mutableStateOf(context.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<ContactRecord?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ContactRecord?>(null) }
    var details by remember { mutableStateOf<ContactRecord?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }

    fun refresh() {
        readAllowed = context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        writeAllowed = context.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (!readAllowed) { contacts = emptyList(); return }
        scope.launch {
            loading = true
            error = null
            try { contacts = withContext(Dispatchers.IO) { repository.readAll() } }
            catch (_: SecurityException) { contacts = emptyList(); error = "Android denied Contacts access. Review permissions and try again." }
            catch (failure: Exception) { error = failure.message ?: "Contacts could not be loaded. Try again." }
            finally { loading = false }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh() }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { refresh() }

    val visible = contacts.filter {
        query.isBlank() || it.name.contains(query, true) || it.phones.any { value -> value.contains(query, true) } || it.emails.any { value -> value.contains(query, true) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CONTACTS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text("Your people, managed on this device", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().testTag("contacts-search"), singleLine = true, label = { Text("Search contacts") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(enabled = readAllowed && writeAllowed, onClick = {
                editing = null; name = ""; phone = ""; email = ""; editorOpen = true
            }, modifier = Modifier.weight(1f).testTag("contacts-create")) { Text("Create contact") }
            OutlinedButton(onClick = ::refresh, enabled = !loading) { Text("Refresh") }
        }
        if (!readAllowed || !writeAllowed) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contacts permission required", fontWeight = FontWeight.SemiBold)
                    Text("SENTRA needs Android READ_CONTACTS and WRITE_CONTACTS permissions to display and manage your address book. Access is requested only after you choose to enable it.")
                    Button(onClick = { permissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS)) }) { Text("Allow contacts access") }
                }
            }
        } else if (loading) CircularProgressIndicator()
        else if (error != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contacts unavailable", fontWeight = FontWeight.SemiBold)
                    Text(error.orEmpty())
                    OutlinedButton(onClick = ::refresh) { Text("Try again") }
                }
            }
        } else if (visible.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (contacts.isEmpty()) "No contacts found" else "No matching contacts", fontWeight = FontWeight.SemiBold)
                    Text(if (contacts.isEmpty()) "Create a contact to add someone to your device address book." else "Try another name, phone number or email address.")
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { contact ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(contact.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                            Text(contact.phones.firstOrNull() ?: contact.emails.firstOrNull() ?: "No phone number or email", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (contact.phones.size > 1 || contact.emails.size > 1) {
                                Text(
                                    listOfNotNull(
                                        if (contact.phones.size > 1) "+${contact.phones.size - 1} phone numbers" else null,
                                        if (contact.emails.size > 1) "+${contact.emails.size - 1} email addresses" else null
                                    ).joinToString(" · "),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (contact.starred) Text("★ Favorite", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { details = contact }, modifier = Modifier.testTag("contacts-details-${contact.id}")) { Text("Details") }
                                OutlinedButton(enabled = !contact.phone.isNullOrBlank(), onClick = {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", contact.phone, null)))
                                }) { Text("Call") }
                                OutlinedButton(onClick = {
                                    editing = contact; name = contact.name; phone = contact.phones.joinToString("\n"); email = contact.emails.joinToString("\n"); editorOpen = true
                                }) { Text("Edit") }
                                TextButton(enabled = contact.sentraManaged, onClick = { deleting = contact }) { Text("Delete") }
                            }
                            if (!contact.sentraManaged) Text("Managed by another device account. Editing saves a separate SENTRA-managed local copy; the original synced record is not changed or deleted.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        Text("Privacy: contacts are read and written through Android's local Contacts Provider. SENTRA does not upload, sync or archive this list.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }

    if (editorOpen) AlertDialog(
        onDismissRequest = { editorOpen = false },
        title = { Text(if (editing == null) "Create contact" else "Edit contact") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (editing?.sentraManaged == false) {
                Text("This contact belongs to another device account. Saving creates a separate SENTRA-managed local copy; the original synced record is left unchanged.")
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, supportingText = { Text("Add multiple numbers on separate lines") })
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, supportingText = { Text("Add multiple addresses on separate lines") })
        } },
        confirmButton = { Button(enabled = name.isNotBlank() && !loading, onClick = {
            val target = editing; val newName = name; val newPhone = phone; val newEmail = email
            scope.launch {
                loading = true; error = null
                try {
                    withContext(Dispatchers.IO) {
                        if (target == null) repository.create(newName, newPhone, newEmail)
                        else repository.update(target, newName, newPhone, newEmail)
                    }
                    editorOpen = false
                    refresh()
                } catch (failure: Exception) { error = failure.message ?: "The contact could not be saved." }
                finally { loading = false }
            }
        }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { editorOpen = false }) { Text("Cancel") } }
    )

    deleting?.let { target -> AlertDialog(
        onDismissRequest = { deleting = null },
        title = { Text("Delete local SENTRA contact?") },
        text = { Text("This removes only the SENTRA-managed device-local record. Other synced or account-owned contact records are not changed.") },
        confirmButton = { Button(modifier = Modifier.testTag("contacts-delete-confirm"), onClick = {
            scope.launch {
                loading = true; error = null
                try { withContext(Dispatchers.IO) { repository.delete(target) }; deleting = null; refresh() }
                catch (failure: Exception) { error = failure.message ?: "The contact could not be deleted." }
                finally { loading = false }
            }
        }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
    ) }
    details?.let { contact ->
        AlertDialog(
            onDismissRequest = { details = null },
            title = { Text(contact.name) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!contact.photoUri.isNullOrBlank()) {
                        AndroidView(
                            factory = { viewContext -> ImageView(viewContext).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
                            update = { image -> runCatching { image.setImageURI(Uri.parse(contact.photoUri)) } },
                            modifier = Modifier.size(96.dp)
                        )
                    }
                    Text("Phone numbers", fontWeight = FontWeight.SemiBold)
                    if (contact.phones.isEmpty()) Text("No phone numbers")
                    contact.phones.forEach { number ->
                        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))) }) {
                            Text("Call $number")
                        }
                    }
                    Text("Email addresses", fontWeight = FontWeight.SemiBold)
                    if (contact.emails.isEmpty()) Text("No email addresses")
                    contact.emails.forEach { address ->
                        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", address, null))) }) {
                            Text("Email $address")
                        }
                    }
                    if (contact.starred) Text("★ Favorite", color = MaterialTheme.colorScheme.primary)
                    if (!contact.sentraManaged) Text("This contact is managed by its device account.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { details = null }) { Text("Close") } }
        )
    }

}
