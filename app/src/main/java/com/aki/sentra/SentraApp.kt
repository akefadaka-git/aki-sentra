package com.aki.sentra

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aki.sentra.permissions.OwnerControlsScreen

private val Navy = Color(0xFF101C2C)
private val Cyan = Color(0xFF20C5D8)
private val Silver = Color(0xFF172536)
private val Light = Color(0xFFF6F8FA)
private val Mint = Color(0xFF53D6A0)
private val Amber = Color(0xFFFFC56B)

private enum class Page(val title: String, val glyph: String) {
    HOME("Home", "⌂"), FAMILY("Family", "♡"), HUB("Workspace", "◈"),
    CALLS("Calls", "☎"), MESSAGES("Messages", "✉"), VAULT("Sentra Vault", "▣"),
    IROKA("Intelligence", "✧"), SETTINGS("Settings", "⚙"),
    PERMISSIONS("Permissions & Owner Controls", "◉"), PRIVACY("Privacy & Data", "◇"),
    APPEARANCE("Appearance", "◐"), LANGUAGE("Language", "文"), DIAGNOSTICS("Diagnostics", "⌁")
}

@Composable
fun SentraApp(context: Context) {
    var page by remember { mutableStateOf(Page.HOME) }
    var dark by remember { mutableStateOf(true) }
    val scheme = if (dark) darkColorScheme(
        primary = Cyan, onPrimary = Navy, secondary = Color(0xFFB9C8D5),
        background = Navy, surface = Silver, onSurface = Color(0xFFEAF2F7),
        surfaceVariant = Color(0xFF24384A), onSurfaceVariant = Color(0xFF9FB1C0)
    ) else lightColorScheme(
        primary = Color(0xFF087F91), background = Light, surface = Color.White,
        onSurface = Color(0xFF142536), surfaceVariant = Color(0xFFE8EEF3),
        onSurfaceVariant = Color(0xFF526678)
    )

    MaterialTheme(colorScheme = scheme) {
        val rootPages = listOf(Page.HOME, Page.FAMILY, Page.HUB, Page.SETTINGS)
        val back = {
            page = when (page) {
                Page.CALLS, Page.MESSAGES, Page.VAULT, Page.IROKA -> Page.HUB
                Page.PERMISSIONS, Page.PRIVACY, Page.APPEARANCE, Page.LANGUAGE, Page.DIAGNOSTICS -> Page.SETTINGS
                else -> Page.HOME
            }
        }
        Scaffold(
            containerColor = scheme.background,
            bottomBar = {
                NavigationBar(containerColor = scheme.surface, tonalElevation = 0.dp) {
                    listOf(Page.HOME, Page.FAMILY, Page.HUB, Page.SETTINGS).forEach { tab ->
                        NavigationBarItem(
                            selected = page == tab || (tab == Page.HUB && page in listOf(Page.CALLS, Page.MESSAGES, Page.VAULT, Page.IROKA)),
                            onClick = { page = tab },
                            icon = { Text(tab.glyph, fontSize = 21.sp) },
                            label = { Text(tab.title, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (page !in rootPages) {
                        Surface(
                            color = scheme.surfaceVariant, shape = RoundedCornerShape(13.dp),
                            modifier = Modifier.size(42.dp).clickable { back() }
                        ) { Box(contentAlignment = Alignment.Center) { Text("‹", fontSize = 30.sp) } }
                        Spacer(Modifier.width(12.dp))
                    } else {
                        Surface(color = Color(0xFF17384A), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text("S", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (page in rootPages) "AKI SENTRA" else page.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("YOUR LIFE. CONNECTED. PROTECTED.", color = scheme.onSurfaceVariant, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Surface(color = Color(0xFF173B3F), shape = RoundedCornerShape(50)) {
                        Text("  LOCAL  ", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 7.dp))
                    }
                }
                when (page) {
                    Page.HOME -> HomePage(scheme.surface, scheme.onSurface, scheme.onSurfaceVariant) { page = it }
                    Page.FAMILY -> FamilyPage(scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.HUB -> HubPage(scheme.surface, scheme.onSurface, scheme.onSurfaceVariant) { page = it }
                    Page.CALLS -> ModulePage("Smart calling", "☎", "Dedicated calling workspace; Android Telecom integration is not active.", "NOT ACTIVE", listOf("No default-dialer role is requested.", "No call screening or interception is active.", "Required Android services must be implemented and verified first."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.MESSAGES -> ModulePage("Secure messages", "✉", "Messaging workspace with explicit platform-role onboarding.", "NOT ACTIVE", listOf("No SMS provider access or message interception is active.", "No message bodies are collected or archived.", "Default SMS integration requires separate implementation and approval."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.VAULT -> ModulePage("Sentra Vault", "▣", "A protected space for owner-selected private records.", "LOCKED — NOT IMPLEMENTED", listOf("Production vault storage and encryption are not implemented.", "No biometric unlock, key lifecycle or recovery flow is active.", "Do not store sensitive records in this preview."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.IROKA -> ModulePage("IROKA Intelligence", "✧", "Optional intelligence designed to assist, not control, your device.", "OFFLINE / NOT CONNECTED", listOf("No remote IROKA endpoint or credentials are configured.", "No personal content is sent to an AI provider.", "Local deterministic safety and permission policies remain authoritative."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.SETTINGS -> SettingsPage(scheme.surface, scheme.onSurface, scheme.onSurfaceVariant) { page = it }
                    Page.PERMISSIONS -> OwnerControlsScreen(context = context, modifier = Modifier.fillMaxSize())
                    Page.PRIVACY -> ModulePage("Privacy & Data", "◇", "Privacy controls and local data lifecycle.", "LOCAL-FIRST POLICY", listOf("Owner preferences are stored locally.", "Cloud sync and cloud backup are disabled.", "Recording, transcripts and passive communications archiving are disabled.", "Sensitive access is explicit and revocable."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.APPEARANCE -> AppearancePage(scheme.surface, scheme.onSurface, scheme.onSurfaceVariant, dark) { dark = it }
                    Page.LANGUAGE -> ModulePage("Language", "文", "Amharic-first language foundation.", "NOT YET PERSISTED", listOf("Amharic and English are the planned interface languages.", "Language selection is not yet persisted in this build."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                    Page.DIAGNOSTICS -> ModulePage("Diagnostics", "⌁", "Device and application health information.", "BASIC DIAGNOSTICS ONLY", listOf("No diagnostics are uploaded from this page.", "No message content, contacts or credentials are collected.", "Full diagnostic export and audit browsing are not implemented."), scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun HomePage(surface: Color, fg: Color, muted: Color, open: (Page) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17384A)), shape = RoundedCornerShape(25.dp)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("YOUR PERSONAL\nSECURITY SPACE", color = Color.White, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
                Text("A calm, local-first control center for the things that matter.", color = Color(0xFFB8D0DC), fontSize = 14.sp)
                Text("DEVICE-FIRST  •  PRIVATE BY DESIGN", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        SectionTitle("SECURITY OVERVIEW", "Core status", fg, muted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusCard("Local policies", "FOUNDATION", "✓", Mint, surface, Modifier.weight(1f))
            StatusCard("Cloud sync", "DISABLED", "—", Amber, surface, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusCard("IROKA", "NOT CONNECTED", "✧", Amber, surface, Modifier.weight(1f))
            StatusCard("Vault", "NOT ACTIVE", "▣", Amber, surface, Modifier.weight(1f))
        }
        SectionTitle("YOUR WORKSPACE", "Quick access", fg, muted)
        FeatureTile("Family protection", "Local safety-policy foundation", "♡", surface, fg, muted) { open(Page.FAMILY) }
        FeatureTile("Communications", "Calls and messages workspaces", "◈", surface, fg, muted) { open(Page.HUB) }
        FeatureTile("Sentra Vault", "Protected records — not active yet", "▣", surface, fg, muted) { open(Page.VAULT) }
        FeatureTile("Owner controls", "Permissions, roles and feature access", "⚙", surface, fg, muted) { open(Page.PERMISSIONS) }
    }
}

@Composable
private fun FamilyPage(surface: Color, fg: Color, muted: Color) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        PageIntro("Family protection", "Safety decisions remain deterministic and independent of remote AI.", surface, fg, "♡")
        StatusBanner("POLICY FOUNDATION", "Local emergency policy is part of the foundation. Trusted-contact workflows and alert delivery are not active here.", Cyan)
        InfoCard("Trusted circle", "Trusted contacts and family membership management are not implemented in this build.", surface, fg, muted)
        InfoCard("Emergency events", "This page does not report an active emergency. Event inbox and acknowledgement UI are future work.", surface, fg, muted)
        InfoCard("Alert delivery", "Notification permission is separate from delivery. Android, device and channel restrictions may block alerts.", surface, fg, muted)
        InfoCard("Safety invariant", "IROKA cannot change family membership, suppress local policy or authorize high-impact actions.", surface, fg, muted)
    }
}

@Composable
private fun HubPage(surface: Color, fg: Color, muted: Color, open: (Page) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        PageIntro("Your workspace", "Open a dedicated module. Each page reports its real implementation state.", surface, fg, "◈")
        FeatureTile("Smart calling", "Telecom integration pending", "☎", surface, fg, muted) { open(Page.CALLS) }
        FeatureTile("Secure messages", "SMS role integration pending", "✉", surface, fg, muted) { open(Page.MESSAGES) }
        FeatureTile("Sentra Vault", "Vault implementation unavailable", "▣", surface, fg, muted) { open(Page.VAULT) }
        FeatureTile("IROKA Intelligence", "No provider connected", "✧", surface, fg, muted) { open(Page.IROKA) }
    }
}

@Composable
private fun SettingsPage(surface: Color, fg: Color, muted: Color, open: (Page) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        PageIntro("Control your experience", "Sensitive access is never enabled silently.", surface, fg, "⚙")
        FeatureTile("Permissions & Owner Controls", "Contacts, notifications and Android roles", "◉", surface, fg, muted) { open(Page.PERMISSIONS) }
        FeatureTile("Privacy & Data", "Local storage, collection and retention boundaries", "◇", surface, fg, muted) { open(Page.PRIVACY) }
        FeatureTile("Appearance", "AKI Fusion dark and light presentation", "◐", surface, fg, muted) { open(Page.APPEARANCE) }
        FeatureTile("Language", "Amharic-first and English foundation", "文", surface, fg, muted) { open(Page.LANGUAGE) }
        FeatureTile("Diagnostics", "Privacy-safe device health information", "⌁", surface, fg, muted) { open(Page.DIAGNOSTICS) }
        InfoCard("Security boundary", "No cloud backup, remote IROKA, recording, transcripts or passive communication archive is enabled.", surface, fg, muted)
    }
}

@Composable
private fun AppearancePage(surface: Color, fg: Color, muted: Color, dark: Boolean, change: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageIntro("AKI Fusion appearance", "Choose a visual mode for this session. Persistent theme preferences are not implemented yet.", surface, fg, "◐")
        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Dark Fusion", color = fg, fontWeight = FontWeight.SemiBold)
                        Text("Sentra Navy • Intelligence Cyan", color = muted, fontSize = 12.sp)
                    }
                    Button(onClick = { change(true) }) { Text(if (dark) "Selected" else "Apply") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Fusion Light", color = fg, fontWeight = FontWeight.SemiBold)
                        Text("Clean light • Trust Silver", color = muted, fontSize = 12.sp)
                    }
                    Button(onClick = { change(false) }) { Text(if (!dark) "Selected" else "Apply") }
                }
            }
        }
    }
}

@Composable
private fun ModulePage(title: String, glyph: String, summary: String, status: String, details: List<String>, surface: Color, fg: Color, muted: Color) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        PageIntro(title, summary, surface, fg, glyph)
        StatusBanner(status, "This is an honest capability status, not an active service claim.", Amber)
        details.forEachIndexed { index, detail -> InfoCard("0" + (index + 1), detail, surface, fg, muted) }
    }
}

@Composable
private fun PageIntro(title: String, description: String, surface: Color, fg: Color, glyph: String) {
    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(glyph, color = Cyan, fontSize = 34.sp, modifier = Modifier.padding(end = 14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(eyebrow: String, title: String, fg: Color, muted: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(eyebrow, color = muted, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
        Text(title, color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusCard(title: String, value: String, glyph: String, accent: Color, surface: Color, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(glyph, color = accent, fontSize = 22.sp)
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(value, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeatureTile(title: String, description: String, glyph: String, surface: Color, fg: Color, muted: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF1C3A4B), shape = RoundedCornerShape(14.dp), modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(glyph, color = Cyan, fontSize = 23.sp) }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, color = muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text("›", color = Cyan, fontSize = 26.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String, surface: Color, fg: Color, muted: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun StatusBanner(status: String, message: String, accent: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(status, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(message, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}
