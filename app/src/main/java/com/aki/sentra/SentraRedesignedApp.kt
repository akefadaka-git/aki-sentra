package com.aki.sentra

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aki.sentra.permissions.OwnerControlsScreen
import com.aki.sentra.ui.SentraAvatar
import com.aki.sentra.ui.SentraFeatureCard
import com.aki.sentra.ui.SentraIcon
import com.aki.sentra.ui.SentraInfoCard
import com.aki.sentra.ui.SentraPill
import com.aki.sentra.ui.theme.SentraTheme

private enum class SentraDestination(val label: String, val icon: String) {
    HOME("Home", "home"), PHONE("Phone", "phone"), FAMILY("Family", "family"), ACTIVITY("Activity", "activity")
}
private enum class PhoneSection(val label: String, val icon: String) {
    CALLS("Calls", "phone"), CONTACTS("Contacts", "contacts"), MESSAGES("Messages", "messages")
}
private enum class UtilityPage { SETTINGS, PERMISSIONS, PRIVACY, HELP, ABOUT, MODULES, VAULT, INTELLIGENCE, LANGUAGE, DIAGNOSTICS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentraRedesignedApp(
    context: Context,
    modifier: Modifier = Modifier,
    smsComposerLauncher: (Intent) -> Boolean = { intent ->
        try { context.startActivity(intent); true } catch (_: ActivityNotFoundException) { false }
    },
    windowWidthOverride: androidx.compose.ui.unit.Dp? = null
) {
    var destination by rememberSaveable { mutableStateOf(SentraDestination.HOME) }
    var phoneSection by rememberSaveable { mutableStateOf(PhoneSection.CALLS) }
    var utilityPage by rememberSaveable { mutableStateOf<UtilityPage?>(null) }
    var profileOpen by remember { mutableStateOf(false) }
    var assistantOpen by remember { mutableStateOf(false) }
    var dark by rememberSaveable { mutableStateOf(true) }

    BackHandler(enabled = assistantOpen || profileOpen || utilityPage != null || destination != SentraDestination.HOME) {
        when {
            assistantOpen -> assistantOpen = false
            profileOpen -> profileOpen = false
            utilityPage != null -> utilityPage = null
            else -> destination = SentraDestination.HOME
        }
    }

    SentraTheme(dark = dark) {
        val colors = MaterialTheme.colorScheme
        BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
            val navigationWidth = windowWidthOverride ?: maxWidth
            val expanded = navigationWidth >= 1000.dp
            val medium = navigationWidth >= 700.dp
            Scaffold(
                containerColor = colors.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!medium && utilityPage == null) {
                        NavigationBar(
                            modifier = Modifier.testTag("sentra-bottom-navigation"),
                            containerColor = colors.surface,
                            tonalElevation = 0.dp
                        ) {
                            SentraDestination.entries.forEach { item ->
                                NavigationBarItem(
                                    selected = destination == item,
                                    onClick = { destination = item; utilityPage = null },
                                    modifier = Modifier.testTag("nav-" + item.name.lowercase()),
                                    icon = { SentraIcon(item.icon, tint = if (destination == item) colors.primary else colors.onSurfaceVariant) },
                                    label = { Text(item.label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (utilityPage == null) {
                        ExtendedFloatingActionButton(
                            onClick = { assistantOpen = true },
                            containerColor = Color(0xFF16465A),
                            contentColor = Color(0xFF8DEAF0),
                            icon = { SentraIcon("sparkles", tint = Color(0xFF8DEAF0)) },
                            text = { Text("SENTRA", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("sentra-assistant-entry")
                        )
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    SentraAppHeader(
                        title = utilityPage?.let { utilityTitle(it) } ?: destination.label,
                        subtitle = if (utilityPage == null) "YOUR LIFE · CONNECTED · UNDER YOUR CONTROL" else "AKI SENTRA · OWNER SPACE",
                        onProfile = { profileOpen = true },
                        onHelp = { utilityPage = UtilityPage.HELP }
                    )
                    Row(Modifier.fillMaxSize()) {
                        if (medium && !expanded && utilityPage == null) {
                            NavigationRail(
                                modifier = Modifier.testTag("sentra-navigation-rail"),
                                containerColor = colors.surface
                            ) {
                                Spacer(Modifier.height(10.dp))
                                SentraDestination.entries.forEach { item ->
                                    NavigationRailItem(
                                        selected = destination == item,
                                        onClick = { destination = item },
                                        modifier = Modifier.testTag("nav-" + item.name.lowercase()),
                                        icon = { SentraIcon(item.icon, tint = if (destination == item) colors.primary else colors.onSurfaceVariant) },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }
                        if (expanded && utilityPage == null) {
                            Column(
                                Modifier.width(204.dp).fillMaxHeight().background(colors.surface).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("YOUR SPACE", modifier = Modifier.testTag("sentra-expanded-navigation-title"), style = MaterialTheme.typography.labelSmall, color = colors.primary, letterSpacing = 1.5.sp)
                                SentraDestination.entries.forEach { item ->
                                    NavigationDrawerItem(
                                        label = { Text(item.label) },
                                        selected = destination == item,
                                        onClick = { destination = item },
                                        modifier = Modifier.fillMaxWidth().testTag("nav-" + item.name.lowercase()),
                                        icon = { SentraIcon(item.icon) }
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                NavigationDrawerItem(
                                    label = { Text("Settings & privacy") },
                                    selected = false,
                                    onClick = { utilityPage = UtilityPage.SETTINGS },
                                    icon = { SentraIcon("settings") }
                                )
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            when (utilityPage) {
                                UtilityPage.SETTINGS -> SettingsHub(dark, { dark = it }, { utilityPage = it })
                                UtilityPage.PERMISSIONS -> OwnerControlsScreen(context, Modifier.fillMaxSize())
                                UtilityPage.PRIVACY -> PrivacyCenter()
                                UtilityPage.HELP -> HelpCenter()
                                UtilityPage.ABOUT -> AboutSentra()
                                UtilityPage.MODULES -> ModuleDirectory { utilityPage = it }
                                UtilityPage.VAULT -> VaultStatus()
                                UtilityPage.INTELLIGENCE -> IrokaStatus()
                                UtilityPage.LANGUAGE -> LanguageCenter()
                                UtilityPage.DIAGNOSTICS -> DiagnosticsCenter()
                                null -> when (destination) {
                                    SentraDestination.HOME -> HomeCommandCenter(
                                        onOpenPhone = { destination = SentraDestination.PHONE; phoneSection = it },
                                        onOpenFamily = { destination = SentraDestination.FAMILY },
                                        onOpenActivity = { destination = SentraDestination.ACTIVITY; utilityPage = null },
                                        onPrivacy = { utilityPage = UtilityPage.PRIVACY },
                                        onAssistant = { assistantOpen = true },
                                        onModules = { utilityPage = UtilityPage.MODULES }
                                    )
                                    SentraDestination.PHONE -> PhoneHub(context, phoneSection, { phoneSection = it }, smsComposerLauncher)
                                    SentraDestination.FAMILY -> FamilyHub()
                                    SentraDestination.ACTIVITY -> ActivityCenter()
                                }
                            }
                        }
                    }
                }
            }
            if (profileOpen) {
                AlertDialog(
                    onDismissRequest = { profileOpen = false },
                    title = { Text("Owner space") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Manage your preferences, permissions and help resources.")
                            listOf(
                                "Modules" to UtilityPage.MODULES,
                                "Settings" to UtilityPage.SETTINGS,
                                "Permissions" to UtilityPage.PERMISSIONS,
                                "Privacy center" to UtilityPage.PRIVACY,
                                "Help & support" to UtilityPage.HELP,
                                "About AKI SENTRA" to UtilityPage.ABOUT
                            ).forEach { (label, page) ->
                                TextButton(onClick = { profileOpen = false; utilityPage = page }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { profileOpen = false }) { Text("Close") } }
                )
            }
            if (assistantOpen) {
                ModalBottomSheet(onDismissRequest = { assistantOpen = false }, containerColor = colors.surface) {
                    AssistantSurface()
                }
            }
        }
    }
}

@Composable
private fun SentraAppHeader(title: String, subtitle: String, onProfile: () -> Unit, onHelp: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().background(colors.surface).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFF1C7182), Color(0xFF102638)))), contentAlignment = Alignment.Center) {
            Text("S", color = Color(0xFF8DEAF0), fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, letterSpacing = .65.sp, maxLines = 1)
        }
        IconButton(onClick = onHelp, modifier = Modifier.size(48.dp).testTag("sentra-help")) { SentraIcon("help", tint = colors.onSurfaceVariant) }
        IconButton(onClick = onProfile, modifier = Modifier.size(48.dp).testTag("sentra-profile")) { SentraAvatar(size = 38.dp) }
    }
}

@Composable
private fun HomeCommandCenter(
    onOpenPhone: (PhoneSection) -> Unit,
    onOpenFamily: () -> Unit,
    onOpenActivity: () -> Unit,
    onPrivacy: () -> Unit,
    onAssistant: () -> Unit,
    onModules: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("sentra-home-command-center"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("PERSONAL COMMAND CENTER", color = colors.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                    Text("Your world, in one place.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("A calmer way to stay connected and in control.", color = colors.onSurfaceVariant)
                }
                SentraAvatar(size = 54.dp)
            }
        }
        item { SentraCorePanel(onAssistant) }
        item {
            OutlinedButton(onClick = onModules, modifier = Modifier.fillMaxWidth().testTag("home-module-directory")) {
                SentraIcon("workspace", tint = colors.primary)
                Spacer(Modifier.width(8.dp))
                Text("Explore module directory")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Call", "phone", Modifier.weight(1f)) { onOpenPhone(PhoneSection.CALLS) }
                QuickAction("Contacts", "contacts", Modifier.weight(1f)) { onOpenPhone(PhoneSection.CONTACTS) }
                QuickAction("Message", "messages", Modifier.weight(1f)) { onOpenPhone(PhoneSection.MESSAGES) }
                QuickAction("Family", "family", Modifier.weight(1f), onOpenFamily)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("YOUR SPACE", color = colors.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                    Text("At a glance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onOpenActivity) { Text("View activity") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusTile("Local-first", "Data stays on device", "shield", Modifier.weight(1f))
                StatusTile("Assistant", "Not connected", "sparkles", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TRUSTED CIRCLE", color = colors.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                TextButton(onClick = onOpenFamily) { Text("Open family") }
            }
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    TrustedAvatar("A", "Add", onOpenFamily)
                    TrustedAvatar("◎", "Contacts") { onOpenPhone(PhoneSection.CONTACTS) }
                    TrustedAvatar("⌂", "Family", onOpenFamily)
                    TrustedAvatar("+", "Manage", onOpenFamily)
                }
            }
        }
        item {
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF1A5261)), contentAlignment = Alignment.Center) {
                        SentraIcon("shield", tint = Color(0xFF8DEAF0))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Privacy & owner control", fontWeight = FontWeight.SemiBold)
                        Text("Review permissions and local-data boundaries.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = onPrivacy) { Text("Review") }
                }
            }
        }
    }
}

@Composable
private fun SentraCorePanel(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "sentra-core")
    val pulse by transition.animateFloat(
        initialValue = .90f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "core-pulse"
    )
    Box(
        Modifier.fillMaxWidth().height(226.dp).clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF102334), Color(0xFF17465A), Color(0xFF101C2C))))
            .border(1.dp, Color(0xFF3A9EAF).copy(alpha = .45f), RoundedCornerShape(28.dp))
            .clickable(onClick = onClick).padding(18.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width * .76f, size.height * .48f)
            for (i in 0..3) {
                drawCircle(Color(0xFF67E8F9).copy(alpha = .10f + i * .025f), size.minDimension * (.22f + i * .065f) * pulse, center, style = Stroke(width = (1.2f + i * .35f).dp.toPx()))
            }
            drawCircle(Brush.radialGradient(listOf(Color(0xFF8DEAF0).copy(alpha = .55f), Color(0xFF20C5D8).copy(alpha = .08f), Color.Transparent), center, size.minDimension * .34f), size.minDimension * .34f, center)
            for (i in 0..9) {
                val x = size.width * (.52f + (i % 5) * .105f)
                val y = size.height * (.18f + (i / 5) * .60f)
                drawCircle(Color(0xFF8DEAF0).copy(alpha = .65f), 2.2.dp.toPx(), androidx.compose.ui.geometry.Offset(x, y))
            }
        }
        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.62f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("INTELLIGENCE LAYER", color = Color(0xFF8DEAF0), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp)
            Text("SENTRA CORE", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("Your assistant, ready when you are.", color = Color(0xFFD3E8EF), style = MaterialTheme.typography.bodySmall)
            Surface(color = Color(0xFF1B5261), shape = CircleShape) {
                Text("OFFLINE · NO PROVIDER", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFFBDEFF4), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(colors.surface).border(1.dp, colors.outlineVariant.copy(alpha = .5f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(vertical = 14.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SentraIcon(icon, tint = colors.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun StatusTile(title: String, detail: String, icon: String, modifier: Modifier = Modifier) {
    GlassPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SentraIcon(icon)
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha = .92f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f), RoundedCornerShape(20.dp)).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun TrustedAvatar(initial: String, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF286477), Color(0xFF182D42))))
            .border(1.dp, Color(0xFF4AA6B5), CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Text(initial, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PhoneHub(context: Context, section: PhoneSection, onSection: (PhoneSection) -> Unit, onLaunchComposer: (Intent) -> Boolean) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PhoneSection.entries.forEach { item ->
                FilterChip(selected = section == item, onClick = { onSection(item) }, label = { Text(item.label) }, leadingIcon = { SentraIcon(item.icon) })
            }
        }
        when (section) {
            PhoneSection.CALLS -> CallsKeypad(context)
            PhoneSection.CONTACTS -> ContactsScreen(context)
            PhoneSection.MESSAGES -> MessagesScreen(onLaunchComposer)
        }
    }
}

@Composable
private fun CallsKeypad(context: Context) {
    var number by rememberSaveable { mutableStateOf("") }
    val keys = listOf("1" to "", "2" to "ABC", "3" to "DEF", "4" to "GHI", "5" to "JKL", "6" to "MNO", "7" to "PQRS", "8" to "TUV", "9" to "WXYZ", "*" to "", "0" to "+", "#" to "")
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CALLING WORKSPACE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp)
        Text(if (number.isBlank()) "Enter a number" else number, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 10.dp))
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { (digit, letters) ->
                    Column(
                        Modifier.weight(1f).height(62.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                            .clickable { number += digit },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                    ) {
                        Text(digit, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        if (letters.isNotEmpty()) Text(letters, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.2.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { if (number.isNotEmpty()) number = number.dropLast(1) }, modifier = Modifier.weight(1f)) { Text("Delete") }
            Button(
                onClick = {
                    if (number.isNotBlank()) {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))) }
                        catch (_: ActivityNotFoundException) { }
                    }
                },
                enabled = number.isNotBlank(),
                modifier = Modifier.weight(2f)
            ) { SentraIcon("phone", tint = Color.White); Spacer(Modifier.width(8.dp)); Text("Open dialer") }
        }
        Text("SENTRA opens Android's dialer. It does not place calls, read call history or request the default-dialer role.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MessageHandoff(context: Context) {
    var recipient by rememberSaveable { mutableStateOf("") }
    var draft by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("MESSAGE COMPOSER", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp)
        Text("Prepare a message", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(recipient, { recipient = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Recipient phone number") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        OutlinedTextField(draft, { draft = it }, modifier = Modifier.fillMaxWidth().weight(1f, fill = false), label = { Text("Message draft") }, minLines = 4)
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", recipient, null)).putExtra("sms_body", draft)
                try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
            },
            enabled = recipient.isNotBlank() && draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continue in Android Messages") }
        Text("This is an external-composer handoff. SENTRA does not read, send, receive, archive or verify SMS messages.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FamilyHub() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("TRUSTED CIRCLE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        Text("People who matter.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        SentraCorePanel(onClick = {})
        GlassPanel(Modifier.fillMaxWidth()) {
            Text("Family space", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Trusted-circle membership and family records are not configured in this build. No contacts are silently added to this space.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        GlassPanel(Modifier.fillMaxWidth()) {
            Text("Safety policy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Local deterministic safety policy remains independent of Assistant or remote services.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActivityCenter() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("sentra-activity-center"), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("YOUR TIMELINE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        Text("Activity", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        GlassPanel(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(92.dp)) {
                    drawCircle(Color(0xFF20C5D8).copy(alpha = .14f), style = Stroke(10.dp.toPx()))
                    drawArc(Color(0xFF20C5D8), -90f, 265f, false, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                }
                SentraIcon("activity", tint = Color(0xFF8DEAF0))
            }
            Text("Your activity stays yours", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("This timeline will contain only app events SENTRA explicitly records under its local privacy policy. No SMS inbox, call history or passive communication monitoring is accessed.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        GlassPanel(Modifier.fillMaxWidth()) {
            Text("Nothing to show yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("No Activity events have been recorded by this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AssistantSurface() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SentraCorePanel(onClick = {})
        Text("SENTRA Assistant", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("The Assistant entry point is integrated across Home, Phone, Family and Activity. The provider is currently offline; this screen does not transmit personal content.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        AssistChip(onClick = {}, label = { Text("Local assistant · offline") }, leadingIcon = { SentraIcon("shield") })
    }
}

@Composable
private fun SettingsHub(dark: Boolean, onDark: (Boolean) -> Unit, onOpen: (UtilityPage?) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("OWNER CONTROL", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        Text("Settings & preferences", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        listOf("Module directory" to UtilityPage.MODULES, "Permissions" to UtilityPage.PERMISSIONS, "Privacy center" to UtilityPage.PRIVACY, "Help & support" to UtilityPage.HELP, "About AKI SENTRA" to UtilityPage.ABOUT).forEach { (label, page) ->
            NavigationDrawerItem(label = { Text(label) }, selected = false, onClick = { onOpen(page) }, modifier = Modifier.fillMaxWidth())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("Dark Fusion", fontWeight = FontWeight.SemiBold); Text("Use the dark Fusion palette", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Switch(checked = dark, onCheckedChange = onDark)
        }
    }
}

@Composable
private fun PrivacyCenter() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("PRIVACY BY DESIGN", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        Text("Your data. Your control.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        listOf(
            "Local-first" to "No cloud sync, remote archive or backup is introduced by this UI.",
            "Contacts" to "Access remains permission-gated. External contact records are never mutated or deleted by SENTRA.",
            "SMS" to "Composition is handed to Android. SENTRA does not read, send, receive, archive or verify SMS.",
            "Calls" to "The keypad opens Android's dialer. No call log, recording or interception capability is enabled.",
            "Assistant" to "No remote provider is connected and no personal content is transmitted."
        ).forEach { (title, body) -> GlassPanel(Modifier.fillMaxWidth()) { Text(title, fontWeight = FontWeight.SemiBold); Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
    }
}

@Composable
private fun HelpCenter() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("HELP CENTER", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        Text("How can we help?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        listOf(
            "Phone" to "Use Calls, Contacts and Messages tabs. Calling and SMS actions are handed to Android apps.",
            "Contacts" to "Grant Contacts permission only if you want to use the on-device Contacts workspace.",
            "Activity" to "Only explicitly recorded SENTRA app events belong here; it is not a communications inbox.",
            "Assistant" to "Assistant controls are visible throughout the app. Remote intelligence is currently offline."
        ).forEach { (title, body) -> GlassPanel(Modifier.fillMaxWidth()) { Text(title, fontWeight = FontWeight.SemiBold); Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
    }
}

@Composable
private fun AboutSentra() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SentraCorePanel(onClick = {})
        Text("AKI SENTRA", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Secure personal communications and assistance.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("This build is a local-first foundation. Capabilities are shown with their actual implementation state; unavailable services are not simulated.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun utilityTitle(page: UtilityPage): String = when (page) {
    UtilityPage.SETTINGS -> "Settings"
    UtilityPage.PERMISSIONS -> "Permissions"
    UtilityPage.PRIVACY -> "Privacy"
    UtilityPage.HELP -> "Help"
    UtilityPage.ABOUT -> "About"
    UtilityPage.MODULES -> "Modules"
    UtilityPage.VAULT -> "Vault"
    UtilityPage.INTELLIGENCE -> "IROKA Intelligence"
    UtilityPage.LANGUAGE -> "Language"
    UtilityPage.DIAGNOSTICS -> "Diagnostics"
}


@Composable
private fun ModuleDirectory(onOpen: (UtilityPage) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("SENTRA MODULES", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        Text("Module directory", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Capabilities are shown with their current implementation state. Unavailable modules remain closed and do not collect personal content.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        SentraFeatureCard("Sentra Vault", "Secure-record storage is not implemented in this build.", "shield", "LOCKED · NOT IMPLEMENTED") { onOpen(UtilityPage.VAULT) }
        SentraFeatureCard("IROKA Intelligence", "Local assistant surface only; no provider is connected.", "sparkles", "OFFLINE · NOT CONNECTED") { onOpen(UtilityPage.INTELLIGENCE) }
        SentraFeatureCard("Language center", "English and Amharic readiness and localization status.", "globe", "LOCALIZATION INCOMPLETE") { onOpen(UtilityPage.LANGUAGE) }
        SentraFeatureCard("Diagnostics", "Privacy-scoped local diagnostics status; no personal content access.", "activity", "LOCAL FOUNDATION") { onOpen(UtilityPage.DIAGNOSTICS) }
    }
}

@Composable
private fun VaultStatus() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SentraPill("Locked · not implemented", color = Color(0xFFFFC56B))
        Text("Sentra Vault", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SentraInfoCard("Unavailable in this build", "Vault encryption, record management and secure storage have not been implemented or enabled.")
        SentraInfoCard("Storage boundary", "No sensitive vault records are created, imported, retained or stored by this build. This screen does not accept or persist sensitive content.")
    }
}

@Composable
private fun IrokaStatus() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SentraPill("Offline · not connected", color = Color(0xFFFFC56B))
        Text("IROKA Intelligence", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SentraInfoCard("Connection state", "IROKA is not connected. No remote endpoint, external AI provider execution or cloud inference is configured.")
        SentraInfoCard("Personal-data boundary", "This module does not transmit prompts, messages, contacts, credentials, diagnostics or other personal content to an external service.")
    }
}

@Composable
private fun LanguageCenter() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("LANGUAGE CENTER", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        Text("Language & localization", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SentraInfoCard("English", "Current interface language for this build.")
        SentraInfoCard("አማርኛ · Amharic", "Amharic is a planned interface language. Full translated resources and a persisted language-selection setting are not implemented yet.")
        SentraInfoCard("Selection status", "This page reports readiness only; it does not claim to switch or persist the application language.")
    }
}

@Composable
private fun DiagnosticsCenter() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("PRIVACY-SCOPED DIAGNOSTICS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        Text("Diagnostics", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SentraInfoCard("Foundation status", "Local diagnostics entry point only. No diagnostic upload, remote telemetry or background content collection is active.")
        SentraInfoCard("Excluded data", "Diagnostics does not read message or SMS content, contacts, credentials, call history, recordings or transcripts.")
        SentraInfoCard("Data handling", "No personal-content diagnostic records are generated or transmitted by this screen.")
    }
}
