package com.aki.sentra.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch

@Composable
fun OwnerControlsScreen(context: Context, modifier: Modifier = Modifier) {
    val activity = context as? Activity
    val repository = remember(context) { OwnerControlRepository(context) }
    val permissionAdapter = remember(context) { AndroidPermissionAdapter(context, repository) }
    val roleAdapter = remember(context) { AndroidRoleAdapter(context) }
    val enabled by repository.enabledFeatures.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var contactsState by remember { mutableStateOf(PermissionState.NOT_REQUESTED) }
    var notificationsState by remember { mutableStateOf(PermissionState.NOT_REQUESTED) }

    suspend fun refresh() {
        if (activity != null) {
            contactsState = permissionAdapter.readState(activity, Capability.CONTACTS)
            notificationsState = permissionAdapter.readState(activity, Capability.POST_NOTIFICATIONS)
            if (contactsState != PermissionState.GRANTED) repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false)
            if (notificationsState != PermissionState.GRANTED) repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, false)
        }
    }

    LaunchedEffect(activity) { refresh() }
    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) scope.launch { refresh() }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val contactsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        scope.launch {
            permissionAdapter.markRequested(Capability.CONTACTS)
            repository.setEnabled(OwnerFeature.CONTACT_IMPORT, granted)
            refresh()
        }
    }
    val notificationsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        scope.launch {
            permissionAdapter.markRequested(Capability.POST_NOTIFICATIONS)
            repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, granted)
            refresh()
        }
    }

    fun requestContacts() {
        when (contactsState) {
            PermissionState.GRANTED -> scope.launch { repository.setEnabled(OwnerFeature.CONTACT_IMPORT, true) }
            PermissionState.NOT_REQUESTED, PermissionState.DENIED -> contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
            PermissionState.PERMANENTLY_DENIED -> context.startActivity(permissionAdapter.settingsIntent(Capability.CONTACTS))
            else -> Unit
        }
    }

    fun requestNotifications() {
        when (notificationsState) {
            PermissionState.GRANTED -> scope.launch { repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, true) }
            PermissionState.NOT_REQUESTED, PermissionState.DENIED -> {
                if (Build.VERSION.SDK_INT >= 33) notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else context.startActivity(permissionAdapter.settingsIntent(Capability.POST_NOTIFICATIONS))
            }
            PermissionState.PERMANENTLY_DENIED -> context.startActivity(permissionAdapter.settingsIntent(Capability.POST_NOTIFICATIONS))
            else -> Unit
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Permission center", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Review each Android permission independently. A permission grant is checked from Android every time the screen resumes; an owner preference is never treated as platform authorization.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OwnerFeatureCard(
            title = "Contacts access",
            description = "Optional read-only access for the on-device Contacts workspace. Browsing requires READ_CONTACTS only; WRITE_CONTACTS is requested separately only when you initiate create, edit or delete. Editing an account-owned contact creates a separate SENTRA-managed local copy; the original synced record is never changed or deleted.",
            state = contactsState,
            enabled = OwnerFeature.CONTACT_IMPORT in enabled,
            onToggle = { checked ->
                if (!checked) scope.launch { repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false) } else requestContacts()
            },
            onRequest = ::requestContacts
        )
        OwnerFeatureCard(
            title = "Notifications",
            description = "Permission for ordinary app notifications. This setting does not itself implement alert delivery; Android notification channels, Do Not Disturb and device policy remain separate. Delivery is never guaranteed.",
            state = notificationsState,
            enabled = OwnerFeature.FAMILY_NOTIFICATIONS in enabled,
            onToggle = { checked ->
                if (!checked) scope.launch { repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, false) } else requestNotifications()
            },
            onRequest = ::requestNotifications
        )
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Android roles", style = MaterialTheme.typography.titleMedium)
                Text("Default dialer: " + roleAdapter.readState(AndroidRole.DEFAULT_DIALER).state)
                Text("Default SMS: " + roleAdapter.readState(AndroidRole.DEFAULT_SMS).state)
                Text("Call screening: " + roleAdapter.readState(AndroidRole.CALL_SCREENING).state)
                Text(
                    "Role acquisition remains unavailable until the required Android Telecom and SMS services are implemented and verified. No role request is issued.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Text(
            "Local notes and local emergency policy remain permission-free. Recording, transcripts, cloud sync, backup, remote IROKA and production vault controls remain disabled in this foundation.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun OwnerFeatureCard(
    title: String,
    description: String,
    state: PermissionState,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onRequest: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text("Android state: " + state.name.replace('_', ' '), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Switch(checked = enabled, onCheckedChange = onToggle)
            }
            Text(description, style = MaterialTheme.typography.bodySmall)
            when (state) {
                PermissionState.NOT_REQUESTED, PermissionState.DENIED ->
                    OutlinedButton(onClick = onRequest, modifier = Modifier.fillMaxWidth()) { Text("Request permission") }
                PermissionState.PERMANENTLY_DENIED -> {
                    Button(onClick = onRequest, modifier = Modifier.fillMaxWidth()) { Text("Open Android settings") }
                    Text(
                        "Android has blocked the in-app request. Review this permission in system settings.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                PermissionState.GRANTED -> Text(
                    "Permission is granted by Android. The feature switch remains separately controlled by you.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                else -> Text(
                    "This capability is not available on the current platform configuration.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
