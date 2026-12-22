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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
fun OwnerControlsScreen(context: Context) {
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
            if (contactsState != PermissionState.GRANTED) {
                repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false)
            }
            if (notificationsState != PermissionState.GRANTED) {
                repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, false)
            }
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

    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionAdapter.markRequested(Capability.CONTACTS)
            repository.setEnabled(OwnerFeature.CONTACT_IMPORT, granted)
            refresh()
        }
    }
    val notificationsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionAdapter.markRequested(Capability.POST_NOTIFICATIONS)
            repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, granted)
            refresh()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AKI SENTRA", style = MaterialTheme.typography.headlineMedium)
        Text("Owner controls", style = MaterialTheme.typography.titleLarge)
        Text(
            "Sensitive access is off until you enable it. Android permission state is rechecked whenever this screen resumes. Revocation disables the dependent preference; local notes and local emergency policy remain available."
        )

        OwnerFeatureCard(
            title = "Contact access",
            description = "Allow the contacts permission for a future owner-triggered address-book matching flow. Contact import is not implemented yet; this control records opt-in only. Manually entered contacts and unrelated local features remain available.",
            state = contactsState,
            enabled = OwnerFeature.CONTACT_IMPORT in enabled,
            onToggle = { checked ->
                if (!checked) scope.launch { repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false) }
                else when (contactsState) {
                    PermissionState.GRANTED -> scope.launch { repository.setEnabled(OwnerFeature.CONTACT_IMPORT, true) }
                    PermissionState.NOT_REQUESTED, PermissionState.DENIED -> contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                    PermissionState.PERMANENTLY_DENIED -> context.startActivity(permissionAdapter.settingsIntent(Capability.CONTACTS))
                    else -> Unit
                }
            }
        )

        OwnerFeatureCard(
            title = "Notification permission",
            description = "Allow ordinary app notifications for a future alert-delivery integration. This preference does not send notifications; delivery, channels, Do Not Disturb and device policy remain separate and alerts are never guaranteed.",
            state = notificationsState,
            enabled = OwnerFeature.FAMILY_NOTIFICATIONS in enabled,
            onToggle = { checked ->
                if (!checked) scope.launch { repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, false) }
                else when (notificationsState) {
                    PermissionState.GRANTED -> scope.launch { repository.setEnabled(OwnerFeature.FAMILY_NOTIFICATIONS, true) }
                    PermissionState.NOT_REQUESTED, PermissionState.DENIED -> {
                        if (Build.VERSION.SDK_INT >= 33) notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else context.startActivity(permissionAdapter.settingsIntent(Capability.POST_NOTIFICATIONS))
                    }
                    PermissionState.PERMANENTLY_DENIED -> context.startActivity(permissionAdapter.settingsIntent(Capability.POST_NOTIFICATIONS))
                    else -> Unit
                }
            }
        )

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Android roles", style = MaterialTheme.typography.titleMedium)
                Text("Default dialer: ${roleAdapter.readState(AndroidRole.DEFAULT_DIALER).state}")
                Text("Default SMS: ${roleAdapter.readState(AndroidRole.DEFAULT_SMS).state}")
                Text("Call screening: ${roleAdapter.readState(AndroidRole.CALL_SCREENING).state}")
                Text("These role transitions remain unavailable until the required Android service integrations are implemented and verified. No role request is issued.")
            }
        }
        Text("No recording, transcripts, cloud sync, backup, remote IROKA, or production vault controls are enabled in this v1 foundation.")
    }
}

@Composable
private fun OwnerFeatureCard(
    title: String,
    description: String,
    state: PermissionState,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Switch(checked = enabled, onCheckedChange = onToggle)
            }
            Text(description)
            Text("Android permission state: $state")
            if (state == PermissionState.PERMANENTLY_DENIED) {
                Text("Permission is blocked. Use the app settings route to review it.")
            }
        }
    }
}
