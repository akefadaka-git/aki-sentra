package com.aki.sentra.ui.assets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable

/** Original procedural Fusion artwork; no network image or third-party asset is loaded. */
@Composable
fun SentraFusionArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(26.dp))) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF102538), Color(0xFF173C50), Color(0xFF101C2C))))
        val cyan = Color(0xFF20C5D8)
        drawCircle(cyan.copy(alpha=.14f), size.minDimension*.46f, Offset(size.width*.82f,size.height*.22f))
        drawCircle(cyan.copy(alpha=.32f), size.minDimension*.28f, Offset(size.width*.82f,size.height*.22f), style=Stroke(width=2.dp.toPx()))
        drawCircle(Color(0xFF8DEAF0).copy(alpha=.48f), size.minDimension*.13f, Offset(size.width*.82f,size.height*.22f), style=Stroke(width=1.dp.toPx()))
        for (i in 0..5) {
            val y = size.height*.54f + i*size.height*.065f
            drawLine(cyan.copy(alpha=.16f-i*.015f), Offset(size.width*.42f,y), Offset(size.width*.96f,y-size.height*.19f), strokeWidth=1.dp.toPx())
        }
        drawRoundRect(Color.White.copy(alpha=.06f), Offset(size.width*.59f,size.height*.54f), Size(size.width*.31f,size.height*.29f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()), style=Stroke(width=1.dp.toPx()))
        drawCircle(Color.White.copy(alpha=.2f), 3.dp.toPx(), Offset(size.width*.69f,size.height*.68f))
        drawCircle(cyan.copy(alpha=.7f), 3.dp.toPx(), Offset(size.width*.79f,size.height*.68f))
        drawCircle(Color.White.copy(alpha=.3f), 3.dp.toPx(), Offset(size.width*.89f,size.height*.68f))
    }
}
