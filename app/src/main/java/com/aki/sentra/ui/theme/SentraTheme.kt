package com.aki.sentra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

object SentraFusion {
    val Navy = Color(0xFF101C2C)
    val Deep = Color(0xFF172536)
    val Cyan = Color(0xFF20C5D8)
    val Mint = Color(0xFF53D6A0)
    val Amber = Color(0xFFFFC56B)
    val Light = Color(0xFFF6F8FA)
    val Ink = Color(0xFF142536)
}

private val FusionDark = darkColorScheme(
    primary=SentraFusion.Cyan, onPrimary=SentraFusion.Navy,
    secondary=Color(0xFFB9C8D5), background=SentraFusion.Navy,
    surface=SentraFusion.Deep, onSurface=Color(0xFFEAF2F7),
    surfaceVariant=Color(0xFF24384A), onSurfaceVariant=Color(0xFF9FB1C0),
    outlineVariant=Color(0xFF3A5367)
)
private val FusionLight = lightColorScheme(
    primary=Color(0xFF087F91), onPrimary=Color.White,
    secondary=Color(0xFF526678), background=SentraFusion.Light,
    surface=Color.White, onSurface=SentraFusion.Ink,
    surfaceVariant=Color(0xFFE8EEF3), onSurfaceVariant=Color(0xFF526678),
    outlineVariant=Color(0xFFD3DEE6)
)

/** Uses Android's sans-serif fallback chain, including platform Ethiopic glyph fallback. */
@Composable
fun SentraTheme(dark: Boolean, content: @Composable () -> Unit) {
    val base = Typography()
    val type = base.copy(
        headlineLarge=base.headlineLarge.copy(fontFamily=FontFamily.SansSerif,fontWeight=FontWeight.Bold),
        headlineMedium=base.headlineMedium.copy(fontFamily=FontFamily.SansSerif,fontWeight=FontWeight.Bold),
        titleLarge=base.titleLarge.copy(fontFamily=FontFamily.SansSerif,fontWeight=FontWeight.SemiBold),
        bodyLarge=base.bodyLarge.copy(fontFamily=FontFamily.SansSerif),
        bodyMedium=base.bodyMedium.copy(fontFamily=FontFamily.SansSerif),
        bodySmall=base.bodySmall.copy(fontFamily=FontFamily.SansSerif)
    )
    MaterialTheme(colorScheme=if(dark) FusionDark else FusionLight, typography=type, content=content)
}
