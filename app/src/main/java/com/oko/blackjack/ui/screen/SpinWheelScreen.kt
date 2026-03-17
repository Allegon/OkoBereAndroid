package com.oko.blackjack.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*

private data class Segment(val value: Int, val color: Color)

private val segments = listOf(
    Segment(25, Color(0xFF2E61E6)),
    Segment(50, Color(0xFF148E3D)),
    Segment(25, Color(0xFFD6610F)),
    Segment(100, Color(0xFFBF1420)),
    Segment(25, Color(0xFF2E61E6)),
    Segment(50, Color(0xFF148E3D)),
    Segment(200, Color(0xFFBF1420)),
    Segment(500, Color(0xFFB38C14)),
)

@Composable
fun SpinWheelScreen(
    onBack: () -> Unit,
    onReward: (Int) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("spin", android.content.Context.MODE_PRIVATE) }

    val canSpin = remember {
        val last = prefs.getLong("lastSpinDate", 0L)
        if (last == 0L) true
        else System.currentTimeMillis() - last >= 86400_000L
    }

    var isSpinning by remember { mutableStateOf(false) }
    var wonAmount by remember { mutableIntStateOf(0) }
    var showResult by remember { mutableStateOf(false) }

    val rotation = remember { Animatable(0f) }
    val segAngle = 45f

    fun spin() {
        if (!canSpin || isSpinning) return
        isSpinning = true
        wonAmount = 0
        showResult = false

        val targetSeg = (0 until 8).random()
        val segCenter = targetSeg * segAngle + segAngle / 2
        val totalSpins = ((6..10).random()) * 360f
        val jitter = (-segAngle / 4..segAngle / 4).let { kotlin.random.Random.nextFloat() * (segAngle / 2) - segAngle / 4 }
        val target = rotation.value + totalSpins - segCenter + jitter

        kotlinx.coroutines.MainScope().launch {
            rotation.animateTo(
                target,
                animationSpec = tween(4500, easing = CubicBezierEasing(0.17f, 0.67f, 0.35f, 1.0f))
            )
            isSpinning = false
            wonAmount = segments[targetSeg].value
            showResult = true
            prefs.edit().putLong("lastSpinDate", System.currentTimeMillis()).apply()
            onReward(wonAmount)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x99124119), CasinoBlack),
                    radius = 600f
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Kolo štěstí", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Gold)
                    if (!canSpin && !showResult) {
                        Text("Další otočení za 24 hodin", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
                    }
                }
                TextButton(onClick = onBack) {
                    Text("✕", fontSize = 22.sp, color = Color.White.copy(alpha = 0.35f))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Wheel
            Box(contentAlignment = Alignment.TopCenter) {
                WheelCanvas(
                    rotation = rotation.value,
                    modifier = Modifier.size(300.dp)
                )
                // Pointer
                Text("▼", fontSize = 34.sp, color = Gold, modifier = Modifier.offset(y = (-6).dp))
            }

            Spacer(Modifier.height(24.dp))

            // Result
            if (showResult && wonAmount > 0) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xF0143814))
                        .border(1.5.dp, GoldLight, RoundedCornerShape(20.dp))
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Výhra!", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.55f), letterSpacing = 2.sp)
                        Text("+$wonAmount Kč", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Gold)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Spin button
            val enabled = canSpin && !isSpinning
            Button(
                onClick = { spin() },
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (enabled) Gold else Color.White.copy(alpha = 0.07f),
                    disabledContainerColor = Color.White.copy(alpha = 0.07f)
                ),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                if (isSpinning) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.Black.copy(alpha = 0.6f))
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    when {
                        isSpinning -> "Točím…"
                        canSpin -> "🎰  Točit kolo!"
                        else -> "Již zatočeno"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color.Black else Color.White.copy(alpha = 0.25f)
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun WheelCanvas(rotation: Float, modifier: Modifier) {
    Canvas(modifier = modifier.rotate(rotation)) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r = min(cx, cy) - 6f
        val segAngle = 45f

        for ((i, seg) in segments.withIndex()) {
            val startAngle = i * segAngle - 90f

            // Segment
            drawArc(
                color = seg.color,
                startAngle = startAngle,
                sweepAngle = segAngle,
                useCenter = true,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2)
            )

            // Divider
            drawArc(
                color = Color.White.copy(alpha = 0.28f),
                startAngle = startAngle,
                sweepAngle = segAngle,
                useCenter = true,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 2f)
            )

            // Value label
            val mid = (i * segAngle + segAngle / 2 - 90f) * PI.toFloat() / 180f
            val tr = r * 0.64f
            val tx = cx + cos(mid) * tr
            val ty = cy + sin(mid) * tr

            drawContext.canvas.nativeCanvas.drawText(
                "${seg.value}",
                tx, ty + 8f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = r * 0.135f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }
            )

            // Pin
            val pinAngle = (i * segAngle - 90f) * PI.toFloat() / 180f
            val pr = r - 11f
            drawCircle(
                color = Color(0xFFF2D959),
                radius = 5f,
                center = Offset(cx + cos(pinAngle) * pr, cy + sin(pinAngle) * pr)
            )
        }

        // Outer ring
        drawCircle(color = Color(0xFFF2D959), radius = r, center = Offset(cx, cy), style = Stroke(width = 4f))

        // Hub
        val ir = r * 0.16f
        drawCircle(color = Color(0xFFD9B333), radius = ir, center = Offset(cx, cy))
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = ir, center = Offset(cx, cy), style = Stroke(width = 2.5f))
    }
}
