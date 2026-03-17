package com.oko.blackjack.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.manager.ChallengeManager
import com.oko.blackjack.model.DailyChallenge
import com.oko.blackjack.ui.theme.*

@Composable
fun ChallengeScreen(
    challengeManager: ChallengeManager,
    onBack: () -> Unit
) {
    val challenges by challengeManager.challenges.collectAsState()
    val allRewardClaimed by challengeManager.allRewardClaimed.collectAsState()
    val allDone = challenges.all { it.isComplete }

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
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Denní výzvy", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Gold)
                TextButton(onClick = onBack) {
                    Text("✕", fontSize = 22.sp, color = Color.White.copy(alpha = 0.35f))
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(challenges) { ch ->
                    ChallengeCard(ch)
                }
                item {
                    AllBonusCard(allDone)
                }
            }
        }
    }
}

@Composable
private fun ChallengeCard(ch: DailyChallenge) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (ch.isComplete) 0.10f else 0.06f))
            .border(
                1.dp,
                if (ch.isComplete) Gold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.10f),
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    ch.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ch.isComplete) Gold else Color.White
                )
                Text(ch.description, fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f))
            }
            if (ch.isComplete) {
                Text("✅", fontSize = 22.sp)
            } else {
                Text(
                    "${ch.progress}/${ch.target}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ch.progressRatio)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF33CC66), Color(0xFF1A9940))
                        )
                    )
            )
        }

        Text(
            "Odměna: +100 Kč",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Gold.copy(alpha = 0.75f),
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
private fun AllBonusCard(allDone: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (allDone) Gold.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f)
            )
            .border(
                1.dp,
                if (allDone) Gold.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🎁", fontSize = 26.sp, color = if (allDone) Gold else Color.White.copy(alpha = 0.25f))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Splňte všechny výzvy",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (allDone) Color.White else Color.White.copy(alpha = 0.4f)
            )
            Text(
                "Bonus: +300 Kč navíc",
                fontSize = 12.sp,
                color = if (allDone) Gold else Color.White.copy(alpha = 0.3f)
            )
        }
        if (allDone) {
            Text("🏅", fontSize = 22.sp)
        }
    }
}
