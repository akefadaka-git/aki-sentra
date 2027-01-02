package com.aki.sentra

import android.content.Context
import android.content.Intent
import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.aki.sentra.permissions.OwnerControlsScreen
import com.aki.sentra.ui.*
import com.aki.sentra.ui.assets.SentraFusionArtwork
import com.aki.sentra.ui.theme.SentraFusion
import com.aki.sentra.ui.theme.SentraTheme

private enum class SentraPage(val title: String, val icon: String) {
    HOME("Home","home"), PHONE("Phone","phone"), FAMILY("Family","family"), ACTIVITY("Activity","activity"),
    CONTACTS("Contacts","family"), CALLS("Calls","workspace"), MESSAGES("Messages","workspace"), VAULT("Sentra Vault","shield"),
    IROKA("IROKA Intelligence","workspace"), SETTINGS("Settings","settings"),
    PERMISSIONS("Permissions","shield"), PRIVACY("Privacy & data","shield"),
    APPEARANCE("Appearance","settings"), LANGUAGE("Language","workspace"), DIAGNOSTICS("Diagnostics","workspace")
}
private val primaryTabs = listOf(SentraPage.HOME, SentraPage.PHONE, SentraPage.FAMILY, SentraPage.ACTIVITY)

@Composable
fun SentraApp(context: Context, smsComposerLauncher: (Intent) -> Boolean = { intent ->
    try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}) {
    var page by rememberSaveable { mutableStateOf(SentraPage.HOME) }
    var dark by remember { mutableStateOf(true) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var dialogTitle by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = page != SentraPage.HOME) { page = SentraPage.HOME }

    SentraTheme(dark=dark) {
        val colors = MaterialTheme.colorScheme
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 600.dp
            val expanded = maxWidth >= 960.dp
            Scaffold(
                contentWindowInsets=WindowInsets.safeDrawing,
                containerColor=colors.background,
                bottomBar={
                    if (!wide) NavigationBar(modifier=Modifier.testTag("sentra-bottom-navigation"), containerColor=colors.surface, tonalElevation=0.dp) {
                        primaryTabs.forEach { tab ->
                            NavigationBarItem(
                                selected=page==tab || (tab==SentraPage.PHONE && page in listOf(SentraPage.CONTACTS,SentraPage.CALLS,SentraPage.MESSAGES)),
                                onClick={ page=tab; searchOpen=false },
                                icon={ SentraIcon(tab.icon, tint=if(page==tab) colors.primary else colors.onSurfaceVariant) },
                                label={ Text(tab.title,fontSize=10.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Surface(color=Color(0xFF17384A),shape=RoundedCornerShape(15.dp),modifier=Modifier.size(44.dp)) {
                            Box(contentAlignment=Alignment.Center) { Text("S",color=SentraFusion.Cyan,fontSize=25.sp,fontWeight=FontWeight.Black) }
                        }
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(1.dp)) {
                            Text(if(page==SentraPage.HOME) "Home" else if(page in primaryTabs) "AKI SENTRA" else page.title,fontWeight=FontWeight.Bold,fontSize=17.sp,color=colors.onSurface)
                            Text("YOUR LIFE. CONNECTED. PROTECTED.",color=colors.onSurfaceVariant,fontSize=8.sp,letterSpacing=1.1.sp)
                        }
                        IconButton(onClick={searchOpen=!searchOpen}, modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics { contentDescription = "Search SENTRA workspace" }) { Text(if(searchOpen) "×" else "⌕",fontSize=25.sp,color=colors.primary) }
                        IconButton(onClick={dialogTitle="Notification center"}, modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics { contentDescription = "Open notification center" }) { Text("◉",fontSize=21.sp,color=colors.primary) }
                        IconButton(onClick={page=SentraPage.SETTINGS},modifier=Modifier.size(48.dp).semantics { contentDescription = "Open settings and owner controls" }) { SentraAvatar(size=38.dp) }
                    }
                    if(searchOpen) {
                        OutlinedTextField(value=searchText,onValueChange={searchText=it},modifier=Modifier.fillMaxWidth().padding(horizontal=18.dp),singleLine=true,label={Text("Search SENTRA workspace")},placeholder={Text("Find a page or capability")})
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        if(wide && expanded) {
                            Column(Modifier.width(220.dp).fillMaxHeight().testTag("sentra-expanded-navigation").padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Text("AKI SENTRA", modifier=Modifier.padding(horizontal=12.dp, vertical=16.dp).testTag("sentra-expanded-navigation-title"), fontWeight=FontWeight.Black, color=colors.primary)
                                primaryTabs.forEach { tab ->
                                    NavigationDrawerItem(label={Text(tab.title)}, selected=page==tab || (tab==SentraPage.PHONE && page in listOf(SentraPage.CONTACTS,SentraPage.CALLS,SentraPage.MESSAGES)), onClick={page=tab}, icon={SentraIcon(tab.icon)})
                                }
                            }
                        } else if(wide) NavigationRail(modifier=Modifier.testTag("sentra-navigation-rail"), containerColor=colors.surface) {
                            primaryTabs.forEach { tab ->
                                NavigationRailItem(selected=page==tab || (tab==SentraPage.PHONE && page in listOf(SentraPage.CONTACTS,SentraPage.CALLS,SentraPage.MESSAGES)),onClick={page=tab},icon={SentraIcon(tab.icon)},label={Text(tab.title)})
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            when(page) {
                                SentraPage.HOME -> HomePage(open={page=it},notify={dialogTitle=it})
                                SentraPage.PHONE -> PhonePage(assistant={dialogTitle="Assistant · Phone"})
                                SentraPage.FAMILY -> FamilyPage(notify={dialogTitle=it})
                                SentraPage.ACTIVITY -> ActivityPage()
                                
                                SentraPage.CONTACTS -> ContactsScreen(context=context)
                                SentraPage.CALLS -> CapabilityPage("Smart calling","A focused calling workspace with owner-controlled integration boundaries.","NOT ACTIVE",listOf("No default-dialer role is requested.","No call screening, interception or recording is active.","Telecom integration requires a separately reviewed implementation."))
                                SentraPage.MESSAGES -> MessagesScreen(onLaunchComposer=smsComposerLauncher)
                                SentraPage.VAULT -> CapabilityPage("Sentra Vault","A private-space experience designed around explicit owner control.","LOCKED · NOT IMPLEMENTED",listOf("Production vault storage and encryption are not implemented.","No biometric unlock, key lifecycle or recovery flow is active.","Do not store sensitive records in this preview."))
                                SentraPage.IROKA -> CapabilityPage("IROKA Intelligence","Assistive intelligence that must remain subordinate to local safety policy.","OFFLINE · NOT CONNECTED",listOf("No remote IROKA endpoint or credentials are configured.","No personal content is sent to an AI provider.","Local deterministic safety and permission policies remain authoritative."))
                                SentraPage.SETTINGS -> SettingsPage(open={page=it},dark=dark,onDarkChange={dark=it})
                                SentraPage.PERMISSIONS -> OwnerControlsScreen(context=context,modifier=Modifier.fillMaxSize())
                                SentraPage.PRIVACY -> CapabilityPage("Privacy & data","Privacy controls are designed to make data boundaries visible and reviewable.","LOCAL-FIRST POLICY",listOf("Owner preferences are stored locally.","Cloud sync and cloud backup are disabled.","Recording, transcripts and passive communications archiving are disabled.","Sensitive access is explicit and revocable."))
                                SentraPage.APPEARANCE -> AppearancePage(dark=dark,onDarkChange={dark=it})
                                SentraPage.LANGUAGE -> LanguagePage()
                                SentraPage.DIAGNOSTICS -> DiagnosticsPage()
                            }
                        }
                    }
                }
            }
        }
        if(dialogTitle!=null) AlertDialog(onDismissRequest={dialogTitle=null},title={Text(dialogTitle!!)},text={Text(if(dialogTitle!!.startsWith("Assistant")) "Assistant is integrated contextually across SENTRA. This build keeps intelligence offline: no remote provider is connected and no personal content is transmitted. Local permissions and owner controls remain authoritative." else "This surface is part of the SENTRA interface foundation. No message delivery, external service, emergency alert or background action is performed by this preview.")},confirmButton={TextButton(onClick={dialogTitle=null}){Text("Close")}})
    }
}

@Composable
private fun PageFrame(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(15.dp),content=content)
}

@Composable
private fun HomePage(open:(SentraPage)->Unit,notify:(String)->Unit) {
    PageFrame {
        SentraFusionArtwork()
        Column(verticalArrangement=Arrangement.spacedBy(7.dp)) {
            SentraPill("Private by design",Color(0xFF53D6A0))
            Text("Your personal security space",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black)
            Text("One calm control center for the people, conversations and decisions that matter.",color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SentraSectionHeading("SYSTEM OVERVIEW","Your protection status")
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            SentraMetricCard("Local policy","READY","Deterministic foundation","shield",Modifier.weight(1f))
            SentraMetricCard("Cloud sync","OFF","No cloud transfer","workspace",Modifier.weight(1f))
        }
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            SentraMetricCard("IROKA","OFFLINE","No provider connected","workspace",Modifier.weight(1f))
            SentraMetricCard("Vault","LOCKED","Not implemented","shield",Modifier.weight(1f))
        }
        SentraSectionHeading("YOUR LIFE","Quick access")
        SentraFeatureCard("Family protection","Trusted circle and safety policy foundation","family","FOUNDATION"){open(SentraPage.FAMILY)}
        SentraFeatureCard("Phone","Calls, contacts and messages in one place","phone","COMMUNICATIONS"){open(SentraPage.PHONE)}
        SentraFeatureCard("Sentra Vault","Private records space · implementation pending","shield","LOCKED"){open(SentraPage.VAULT)}
        SentraFeatureCard("Owner controls","Permissions, privacy and device preferences","settings","READY"){open(SentraPage.SETTINGS)}
        SentraFeatureCard("Assistant","Contextual help with local-first boundaries","sparkles","OFFLINE PREVIEW"){notify("Assistant · Home")}
        SentraFeatureCard("Activity","A local-only record of events SENTRA is authorized to collect","workspace","LOCAL ONLY"){open(SentraPage.ACTIVITY)}
        OutlinedButton(onClick={open(SentraPage.ACTIVITY)},modifier=Modifier.fillMaxWidth().testTag("home-view-activity")){Text("View activity")}
        OutlinedButton(onClick={notify("Quick actions")},modifier=Modifier.fillMaxWidth()){Text("Open quick actions")}
    }
}


@Composable
private fun ActivityPage() {
    PageFrame {
        Column(Modifier.fillMaxWidth().testTag("sentra-activity-center"), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            SentraSectionHeading("LOCAL ACTIVITY","Your activity stays yours")
            Text("Only events SENTRA is explicitly authorized to collect may appear here. This build has not recorded any Activity events.", color=MaterialTheme.colorScheme.onSurfaceVariant)
            SentraInfoCard("Activity timeline","No Activity events have been recorded by this build.")
            SentraInfoCard("Privacy boundary","No SMS inbox, call history or passive communication monitoring is accessed.")
        }
    }
}

@Composable
private fun FamilyPage(notify:(String)->Unit) {
    PageFrame {
        SentraSectionHeading("PEOPLE FIRST","Family protection")
        Text("A trusted, owner-directed safety space. Membership, delivery and emergency workflows must be verified before they are presented as live.",color=MaterialTheme.colorScheme.onSurfaceVariant)
        SentraFusionArtwork()
        SentraInfoCard("Trusted circle","Family members and trusted contacts are not yet stored or managed by this build.")
        SentraInfoCard("Emergency readiness","Local safety-policy foundations remain separate from notification permission and any future alert-delivery service.")
        SentraInfoCard("Acknowledgement inbox","Emergency event inbox, delivery receipts and acknowledgement workflows are not active.")
        SentraInfoCard("Safety invariant","IROKA cannot change family membership, suppress local policy or authorize high-impact actions.")
        OutlinedButton(onClick={notify("Trusted circle setup")},modifier=Modifier.fillMaxWidth()){Text("Explore trusted-circle design")}
    }
}

@Composable
private fun PhonePage(assistant:()->Unit) {
    val phoneContext = LocalContext.current
    var section by rememberSaveable { mutableStateOf(SentraPage.CALLS) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=10.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    SentraSectionHeading("COMMUNICATIONS","Phone")
                    Text("Calls, contacts and messages—together.",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
                }
                FilledTonalIconButton(onClick=assistant,modifier=Modifier.size(48.dp)) { SentraIcon("sparkles",tint=MaterialTheme.colorScheme.primary) }
            }
            TabRow(selectedTabIndex=when(section){SentraPage.CALLS->0;SentraPage.CONTACTS->1;else->2}) {
                listOf(SentraPage.CALLS,SentraPage.CONTACTS,SentraPage.MESSAGES).forEach { destination ->
                    Tab(selected=section==destination,onClick={section=destination},text={Text(destination.title)},icon={SentraIcon(destination.icon)})
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when(section) {
                SentraPage.CONTACTS -> ContactsScreen(context=phoneContext)
                SentraPage.CALLS -> CapabilityPage("Calling","Start calls through Android's calling experience. SENTRA does not intercept or record calls.","CALLING WORKSPACE",listOf("No default-dialer role is requested.","No call screening, interception, recording or call-log access is introduced.","Select a contact to hand off a call to Android's dialer."))
                SentraPage.MESSAGES -> MessagesScreen(onLaunchComposer={ intent -> try { phoneContext.startActivity(intent); true } catch (_: android.content.ActivityNotFoundException) { false } })
                else -> Unit
            }
        }
    }
}

@Composable
private fun WorkspacePage(query:String,open:(SentraPage)->Unit) {
    val items=listOf(Triple(SentraPage.CONTACTS,"Contacts","Device address book · permission required"),Triple(SentraPage.CALLS,"Smart calling","Telecom workspace · no call service active"),Triple(SentraPage.MESSAGES,"Secure messages","Messaging workspace · no SMS service active"),Triple(SentraPage.VAULT,"Sentra Vault","Protected records · locked preview"),Triple(SentraPage.IROKA,"IROKA Intelligence","Personal intelligence · offline"))
        .filter { query.isBlank() || it.second.contains(query,true) || it.third.contains(query,true) }
    PageFrame {
        SentraSectionHeading("ONE CONNECTED EXPERIENCE","Your workspace")
        Text("Choose a module. Each module reports its real implementation state; unavailable services are never simulated.",color=MaterialTheme.colorScheme.onSurfaceVariant)
        items.forEach { item ->
            val target=item.first
            val state=when(target){SentraPage.CONTACTS->"DEVICE CONTACTS";SentraPage.VAULT->"LOCKED · NOT IMPLEMENTED";SentraPage.IROKA->"OFFLINE · NOT CONNECTED";else->"NOT ACTIVE"}
            SentraFeatureCard(item.second,item.third,if(target==SentraPage.VAULT)"shield" else "workspace",state){open(target)}
        }
        if(items.isEmpty()) SentraInfoCard("No matches","Try another search term.")
    }
}

@Composable
private fun SettingsPage(open:(SentraPage)->Unit,dark:Boolean,onDarkChange:(Boolean)->Unit) {
    PageFrame {
        SentraSectionHeading("OWNER CONTROL","Settings & preferences")
        Text("Your device, your permissions, your decisions.",color=MaterialTheme.colorScheme.onSurfaceVariant)
        SentraFeatureCard("Language","Amharic-first interface foundation","workspace","PLATFORM FALLBACK"){open(SentraPage.LANGUAGE)}
        SentraFeatureCard("Permissions & owner controls","Review Android permission state and optional preferences","shield","READY"){open(SentraPage.PERMISSIONS)}
        SentraFeatureCard("Privacy & data","Collection, storage and retention boundaries","shield","LOCAL-FIRST"){open(SentraPage.PRIVACY)}
        SentraFeatureCard("Appearance","Dark Fusion and Fusion Light themes","settings","SESSION"){open(SentraPage.APPEARANCE)}
        SentraFeatureCard("Diagnostics","Local device and app health information","workspace","BASIC"){open(SentraPage.DIAGNOSTICS)}
        SentraInfoCard("Security baseline","No cloud backup, remote IROKA, recording, transcripts, passive communications archive or production vault is enabled.")
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) { Text("Dark Fusion",fontWeight=FontWeight.SemiBold);Text("Apply this session's visual mode",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant) }
            Switch(checked=dark,onCheckedChange=onDarkChange)
        }
    }
}

@Composable
private fun CapabilityPage(title:String,description:String,status:String,details:List<String>) {
    PageFrame {
        SentraSectionHeading("CAPABILITY CENTER",title)
        SentraFusionArtwork()
        Text(status,color=Color(0xFFFFC56B),fontWeight=FontWeight.Bold,fontSize=12.sp,letterSpacing=.5.sp)
        Text(description,color=MaterialTheme.colorScheme.onSurfaceVariant)
        details.forEachIndexed { index,detail -> SentraInfoCard("0" + (index+1) + " · " + if(index==0) "Current boundary" else "Implementation note",detail) }
        SentraInfoCard("Trust promise","The interface does not claim that an inactive capability is operational. Enabling a future service will require explicit consent, implementation, security review and acceptance tests.")
    }
}

@Composable
private fun AppearancePage(dark:Boolean,onDarkChange:(Boolean)->Unit) {
    PageFrame {
        SentraSectionHeading("DESIGN SYSTEM","AKI Fusion appearance")
        SentraFusionArtwork()
        SentraInfoCard("Dark Fusion","Sentra Navy, Trust Silver and Intelligence Cyan.")
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Text("Use Dark Fusion",fontWeight=FontWeight.SemiBold);Switch(checked=dark,onCheckedChange=onDarkChange)
        }
        SentraInfoCard("Fusion Light","Bright surfaces, deep ink and high-contrast controls.")
        SentraInfoCard("Typography","The interface uses Android's sans-serif font family and platform fallback for Ethiopic glyphs. A separately bundled Amharic font pack is not claimed in this build.")
        SentraInfoCard("Motion & accessibility","Motion is intentionally restrained; controls use Material touch targets and semantic text labels.")
    }
}

@Composable
private fun LanguagePage() {
    PageFrame {
        SentraSectionHeading("LANGUAGE","Language preferences")
        SentraInfoCard("Amharic-first foundation","Amharic is the intended primary localization; translated resources and persisted language selection are not yet implemented.")
        SentraInfoCard("አማርኛ","የቋንቋ ምርጫ እና የተተረጎሙ የጽሑፍ ሀብቶች በቀጣይ የትርጉም ደረጃ ይጨመራሉ።")
        SentraInfoCard("English","English is the current interface language. Language selection is not yet persisted.")
        SentraInfoCard("Font rendering","Ethiopic text relies on Android system font fallback; custom font binaries are not bundled.")
    }
}

@Composable
private fun DiagnosticsPage() {
    PageFrame {
        SentraSectionHeading("DEVICE HEALTH","Diagnostics")
        SentraPill("Local only",Color(0xFF53D6A0))
        SentraInfoCard("Application state","This screen provides a privacy-safe diagnostic placeholder. It does not read message content, contacts or credentials.")
        SentraInfoCard("Network state","No network permission or remote telemetry has been introduced by this UI layer.")
        SentraInfoCard("Export & audit","Diagnostic export, event browsing and tamper-evident audit UI are not implemented.")
        SentraInfoCard("Support","Capture only the minimum logs needed to diagnose a reproducible issue; review and redact before sharing.")
    }
}
