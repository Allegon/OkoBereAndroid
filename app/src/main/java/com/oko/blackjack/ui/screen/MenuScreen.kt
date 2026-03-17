package com.oko.blackjack.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.ui.theme.*

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onToggleMusic: () -> Unit,
    isMusicEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xBF124119), CasinoBlack),
                    radius = 550f
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Music toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onToggleMusic) {
                    Text(if (isMusicEnabled) "🔊" else "🔇", fontSize = 22.sp)
                }
            }

            Spacer(Modifier.weight(1f))

            // Logo
            Text("🃏", fontSize = 88.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                "Oko bere",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )
            Text(
                "BLACKJACK",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.45f),
                letterSpacing = 3.sp
            )

            Spacer(Modifier.weight(1f))

            // Play button
            Column(
                modifier = Modifier.padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFEBCC38), Color(0xFFB8941E))
                            )
                        )
                ) {
                    Text("Hrát", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            Spacer(Modifier.weight(1f))

            // Rules card
            Column(
                modifier = Modifier
                    .padding(horizontal = 36.dp, vertical = 40.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Gold.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ℹ️", fontSize = 12.sp)
                    Spacer(Modifier.width(6.dp))
                    Text("Hodnoty karet", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "2–10 = nominální hodnota, J/Q/K = 10, A = 1 nebo 11",
                    fontSize = 11.sp, color = Color.White.copy(alpha = 0.45f)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Cíl: Získat 21 bodů nebo se přiblížit více než dealer, aniž byste přehodili.",
                    fontSize = 11.sp, color = Color.White.copy(alpha = 0.45f)
                )
            }
        }
    }
}
