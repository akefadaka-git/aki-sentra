package com.aki.sentra

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.net.toUri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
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

    fun refresh(force: Boolean = false) {
        readAllowed = context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        writeAllowed = context.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (!readAllowed) { contacts = emptyList(); return }
        if (force) repository.invalidateCache()
        scope.launch {
            loading = true
            error = null
            try { contacts = withContext(Dispatchers.IO) { repository.readAll() } }
            catch (_: SecurityException) { contacts = emptyList(); error = "Android denied Contacts access. Review permissions and try again." }
            catch (failure: Exception) { error = failure.message ?: "Contacts could not be loaded. Try again." }
            finally { loading = false }
        }
    }

    var pendingMutation by remember { mutableStateOf<(() -> Unit)?>(null) }
    val readPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh() }
    val writePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        writeAllowed = granted
        val action = pendingMutation
        pendingMutation = null
        if (granted) action?.invoke()
        else error = "Write access was not granted. Contacts remain available in read-only mode."
        refresh()
    }
    fun requireWrite(action: () -> Unit) {
        writeAllowed = context.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (writeAllowed) action()
        else {
            pendingMutation = action
            writePermissionLauncher.launch(Manifest.permission.WRITE_CONTACTS)
        }
    }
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
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text("Contacts",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
                Text("Your on-device address book",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
            }
            FilledTonalButton(enabled=readAllowed,onClick={requireWrite { editing=null;name="";phone="";email="";editorOpen=true }},modifier=Modifier.testTag("contacts-create")) { Text("Add") }
        }
        if (readAllowed && !writeAllowed) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Read-only Contacts", fontWeight = FontWeight.SemiBold)
                    Text("Browsing and search are available. Android will request write access only when you start a contact change.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().testTag("contacts-search"), singleLine = true, label = { Text("Search contacts") })
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Text("${visible.size} ${if(visible.size==1) "contact" else "contacts"}",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.labelMedium)
            TextButton(onClick={refresh(force=true)},enabled=!loading) { Text("Refresh") }
        }
        if (!readAllowed) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contacts permission required", fontWeight = FontWeight.SemiBold)
                    Text("SENTRA needs READ_CONTACTS to browse your on-device address book. Write access is requested separately only when you choose to create, edit or delete a contact.")
                    Button(onClick = { readPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) }) { Text("Allow read-only contacts access") }
                }
            }
        } else if (loading && contacts.isEmpty()) CircularProgressIndicator()
        else if (error != null && contacts.isEmpty()) {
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
            if (loading && contacts.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { contact ->
                    var menuExpanded by remember(contact.id) { mutableStateOf(false) }
                    Card(Modifier.fillMaxWidth().testTag("contact-row-${contact.id}")) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Column(Modifier.weight(1f).clickable { details = contact }.testTag("contact-details-${contact.id}"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(contact.name, fontWeight = FontWeight.SemiBold, maxLines = 1, style = MaterialTheme.typography.titleMedium)
                                Text(contact.phones.firstOrNull() ?: contact.emails.firstOrNull() ?: "No contact details", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                if (contact.starred) Text("Favorite", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                            }
                             Box {
                                TextButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("contacts-actions-${contact.id}")) { Text("⋮") }
                                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                    DropdownMenuItem(text = { Text("Call") }, enabled = !contact.phone.isNullOrBlank(), onClick = {
                                        menuExpanded = false
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", contact.phone, null)))
                                    })
                                    DropdownMenuItem(text = { Text("Edit") }, onClick = {
                                        menuExpanded = false
                                        requireWrite {
                                            editing = contact; name = contact.name
                                            phone = contact.phones.joinToString("\n"); email = contact.emails.joinToString("\n")
                                            editorOpen = true
                                        }
                                    })
                                    DropdownMenuItem(text = { Text("Delete") }, enabled = contact.sentraManaged, onClick = {
                                        menuExpanded = false
                                        requireWrite { deleting = contact }
                                    })
                                }
                            }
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
        confirmButton = { Button(enabled = name.isNotBlank() && !loading && writeAllowed, onClick = {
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
        confirmButton = { Button(enabled = writeAllowed, modifier = Modifier.testTag("contacts-delete-confirm"), onClick = {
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
                            update = { image -> runCatching { image.setImageURI(contact.photoUri?.toUri()) } },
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
