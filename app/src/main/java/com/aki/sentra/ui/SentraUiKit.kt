package com.aki.sentra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas

private val FusionCyan = Color(0xFF20C5D8)
private val FusionNavy = Color(0xFF101C2C)

@Composable
fun SentraIcon(name: String, modifier: Modifier = Modifier, tint: Color = FusionCyan) {
    Canvas(modifier.size(24.dp)) {
        val s = size.minDimension
        val w = s * .085f
        val c = Offset(s / 2f, s / 2f)
        fun line(a: Offset, b: Offset) = drawLine(tint, a, b, w, StrokeCap.Round)
        when (name) {
            "home" -> {
                line(Offset(s*.12f,s*.48f), Offset(s*.5f,s*.14f)); line(Offset(s*.5f,s*.14f),Offset(s*.88f,s*.48f))
                line(Offset(s*.22f,s*.43f),Offset(s*.22f,s*.86f)); line(Offset(s*.78f,s*.43f),Offset(s*.78f,s*.86f))
                line(Offset(s*.22f,s*.86f),Offset(s*.78f,s*.86f)); line(Offset(s*.43f,s*.86f),Offset(s*.43f,s*.59f)); line(Offset(s*.57f,s*.59f),Offset(s*.57f,s*.86f))
            }
            "family" -> {
                drawCircle(tint, s*.13f, Offset(s*.34f,s*.34f), style=Stroke(w)); drawCircle(tint,s*.13f,Offset(s*.68f,s*.34f),style=Stroke(w))
                line(Offset(s*.12f,s*.83f),Offset(s*.12f,s*.72f)); line(Offset(s*.12f,s*.72f),Offset(s*.34f,s*.57f)); line(Offset(s*.34f,s*.57f),Offset(s*.56f,s*.72f)); line(Offset(s*.56f,s*.72f),Offset(s*.56f,s*.83f))
                line(Offset(s*.48f,s*.83f),Offset(s*.48f,s*.72f)); line(Offset(s*.48f,s*.72f),Offset(s*.68f,s*.57f)); line(Offset(s*.68f,s*.57f),Offset(s*.9f,s*.72f)); line(Offset(s*.9f,s*.72f),Offset(s*.9f,s*.83f))
            }
            "workspace" -> {
                drawRoundRect(tint,Offset(s*.12f,s*.12f),androidx.compose.ui.geometry.Size(s*.76f,s*.76f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.16f),style=Stroke(w))
                line(Offset(s*.5f,s*.22f),Offset(s*.5f,s*.78f)); line(Offset(s*.22f,s*.5f),Offset(s*.78f,s*.5f))
            }
            "phone" -> {
                drawRoundRect(tint, Offset(s*.25f,s*.12f), androidx.compose.ui.geometry.Size(s*.5f,s*.76f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.12f), style=Stroke(w))
                line(Offset(s*.40f,s*.22f),Offset(s*.60f,s*.22f)); drawCircle(tint,s*.025f,Offset(s*.5f,s*.78f))
            }
            "contacts" -> {
                drawCircle(tint,s*.18f,Offset(s*.5f,s*.32f),style=Stroke(w))
                line(Offset(s*.18f,s*.85f),Offset(s*.18f,s*.72f)); line(Offset(s*.18f,s*.72f),Offset(s*.32f,s*.58f)); line(Offset(s*.32f,s*.58f),Offset(s*.68f,s*.58f)); line(Offset(s*.68f,s*.58f),Offset(s*.82f,s*.72f)); line(Offset(s*.82f,s*.72f),Offset(s*.82f,s*.85f))
            }
            "messages" -> {
                drawRoundRect(tint,Offset(s*.12f,s*.16f),androidx.compose.ui.geometry.Size(s*.76f,s*.58f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.14f),style=Stroke(w))
                line(Offset(s*.30f,s*.38f),Offset(s*.70f,s*.38f)); line(Offset(s*.30f,s*.52f),Offset(s*.58f,s*.52f)); line(Offset(s*.30f,s*.74f),Offset(s*.20f,s*.88f))
            }
            "activity" -> {
                line(Offset(s*.10f,s*.53f),Offset(s*.29f,s*.53f)); line(Offset(s*.29f,s*.53f),Offset(s*.41f,s*.25f)); line(Offset(s*.41f,s*.25f),Offset(s*.58f,s*.78f)); line(Offset(s*.58f,s*.78f),Offset(s*.70f,s*.47f)); line(Offset(s*.70f,s*.47f),Offset(s*.90f,s*.47f))
            }
            "sparkles" -> {
                line(Offset(s*.5f,s*.08f),Offset(s*.5f,s*.55f)); line(Offset(s*.27f,s*.31f),Offset(s*.73f,s*.31f))
                line(Offset(s*.78f,s*.60f),Offset(s*.78f,s*.92f)); line(Offset(s*.62f,s*.76f),Offset(s*.94f,s*.76f))
                line(Offset(s*.20f,s*.67f),Offset(s*.20f,s*.88f)); line(Offset(s*.10f,s*.78f),Offset(s*.30f,s*.78f))
            }
            "help" -> {
                drawCircle(tint,s*.39f,c,style=Stroke(w))
                line(Offset(s*.39f,s*.36f),Offset(s*.45f,s*.27f)); line(Offset(s*.45f,s*.27f),Offset(s*.58f,s*.27f)); line(Offset(s*.58f,s*.27f),Offset(s*.64f,s*.36f)); line(Offset(s*.64f,s*.36f),Offset(s*.50f,s*.53f))
                drawCircle(tint,s*.035f,Offset(s*.5f,s*.70f))
            }
            "settings" -> {
                drawCircle(tint,s*.31f,c,style=Stroke(w)); drawCircle(tint,s*.1f,c)
                for (i in 0..7) { val a=i*0.785398f; line(Offset(c.x+kotlin.math.cos(a)*s*.36f,c.y+kotlin.math.sin(a)*s*.36f),Offset(c.x+kotlin.math.cos(a)*s*.45f,c.y+kotlin.math.sin(a)*s*.45f)) }
            }
            "shield" -> {
                line(Offset(s*.5f,s*.1f),Offset(s*.84f,s*.24f)); line(Offset(s*.84f,s*.24f),Offset(s*.78f,s*.62f)); line(Offset(s*.78f,s*.62f),Offset(s*.5f,s*.9f)); line(Offset(s*.5f,s*.9f),Offset(s*.22f,s*.62f)); line(Offset(s*.22f,s*.62f),Offset(s*.16f,s*.24f)); line(Offset(s*.16f,s*.24f),Offset(s*.5f,s*.1f))
                line(Offset(s*.34f,s*.5f),Offset(s*.46f,s*.62f)); line(Offset(s*.46f,s*.62f),Offset(s*.68f,s*.38f))
            }
            else -> { drawCircle(tint,s*.34f,c,style=Stroke(w)); line(Offset(s*.5f,s*.05f),Offset(s*.5f,s*.95f)); line(Offset(s*.05f,s*.5f),Offset(s*.95f,s*.5f)) }
        }
    }
}

@Composable
fun SentraAvatar(initials: String = "AK", size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF1D6478), FusionNavy, Color(0xFF29445D)))),
        contentAlignment = Alignment.Center
    ) {
        Text(initials.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * .31f).sp)
    }
}

@Composable
fun SentraPill(text: String, color: Color = FusionCyan) {
    Surface(color=color.copy(alpha=.13f), shape=RoundedCornerShape(50), border=androidx.compose.foundation.BorderStroke(1.dp,color.copy(alpha=.34f))) {
        Text(text.uppercase(), modifier=Modifier.padding(horizontal=11.dp,vertical=6.dp), color=color, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=.7.sp)
    }
}

@Composable
fun SentraSectionHeading(eyebrow: String, title: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Text(eyebrow.uppercase(), color=MaterialTheme.colorScheme.primary, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
        Text(title, color=MaterialTheme.colorScheme.onSurface, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Bold)
    }
}

@Composable
fun SentraMetricCard(label: String, value: String, note: String, icon: String, modifier: Modifier = Modifier) {
    Card(modifier, colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), shape=RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
                Text(label, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=11.sp)
                SentraIcon(icon, tint=MaterialTheme.colorScheme.primary)
            }
            Text(value, color=MaterialTheme.colorScheme.onSurface, fontSize=20.sp, fontWeight=FontWeight.Bold)
            Text(note, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=10.sp)
        }
    }
}

@Composable
fun SentraFeatureCard(title: String, description: String, icon: String, state: String, onClick: () -> Unit) {
    Card(onClick=onClick, modifier=Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), shape=RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(FusionCyan.copy(alpha=.12f)), contentAlignment=Alignment.Center) {
                SentraIcon(icon, tint=MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text(title, color=MaterialTheme.colorScheme.onSurface, fontWeight=FontWeight.SemiBold)
                Text(description, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp)
                SentraPill(state, color=if(state.contains("READY")) Color(0xFF53D6A0) else Color(0xFFFFC56B))
            }
            Text("›", color=MaterialTheme.colorScheme.primary, fontSize=25.sp)
        }
    }
}

@Composable
fun SentraInfoCard(title: String, body: String, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), shape=RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(title, color=MaterialTheme.colorScheme.onSurface, fontWeight=FontWeight.SemiBold)
            Text(body, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp, lineHeight=18.sp)
        }
    }
}
