package com.oko.blackjack.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private fun chipColor(value: Int, disabled: Boolean): Color {
    if (disabled) return Color(0xFF4D4D4D)
    return when (value) {
        10 -> Color(0xFF2E61E6)
        25 -> Color(0xFF148E3D)
        50 -> Color(0xFFD6610F)
        100 -> Color(0xFFCC1420)
        else -> Color.Gray
    }
}

@Composable
fun CasinoChipFace(value: Int, size: Dp, disabled: Boolean = false) {
    val base = chipColor(value, disabled)
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2
        val cy = this.size.height / 2
        val r = min(cx, cy)

        // Outer circle
        drawCircle(base, radius = r, center = Offset(cx, cy))

        // Edge spots
        val spotR = r - r * 0.12f
        for (i in 0 until 6) {
            val angle = (i.toDouble() / 6.0 * 2 * PI - PI / 2).toFloat()
            val sx = cx + cos(angle) * spotR
            val sy = cy + sin(angle) * spotR
            drawCircle(
                Color.White.copy(alpha = if (disabled) 0.12f else 0.88f),
                radius = r * 0.1f,
                center = Offset(sx, sy)
            )
        }

        // Inner circle
        drawCircle(base.copy(alpha = 0.9f), radius = r * 0.5f, center = Offset(cx, cy))
        drawCircle(
            Color.White.copy(alpha = if (disabled) 0.15f else 0.72f),
            radius = r * 0.5f,
            center = Offset(cx, cy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )

        // Gloss
        drawCircle(
            Color.White.copy(alpha = if (disabled) 0.04f else 0.22f),
            radius = r * 0.28f,
            center = Offset(cx * 0.76f, cy * 0.56f)
        )
    }
}

@Composable
fun ChipButton(value: Int, disabled: Boolean, onClick: () -> Unit) {
    val alpha = if (disabled) 0.5f else 1f
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(66.dp)
            .then(if (!disabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        CasinoChipFace(value = value, size = 60.dp, disabled = disabled)
        androidx.compose.material3.Text(
            "$value",
            fontSize = if (value == 100) 14.sp else 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            color = Color.White.copy(alpha = if (disabled) 0.22f else 1f)
        )
    }
}

private val sp = androidx.compose.ui.unit.sp
