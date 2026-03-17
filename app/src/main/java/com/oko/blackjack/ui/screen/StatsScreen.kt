package com.oko.blackjack.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.manager.AchievementManager
import com.oko.blackjack.manager.StatsManager
import com.oko.blackjack.model.RoundRecord
import com.oko.blackjack.ui.theme.*
import kotlin.math.abs

@Composable
fun StatsScreen(
    statsManager: StatsManager,
    achievementManager: AchievementManager,
    onBack: () -> Unit
) {
    val gamesPlayed by statsManager.gamesPlayed.collectAsState()
    val gamesWon by statsManager.gamesWon.collectAsState()
    val blackjacks by statsManager.blackjacks.collectAsState()
    val biggestWin by statsManager.biggestWin.collectAsState()
    val currentStreak by statsManager.currentStreak.collectAsState()
    val history by statsManager.history.collectAsState()
    val achievements by achievementManager.achievements.collectAsState()

    val winRate = statsManager.winRate
    val gamesLost = statsManager.gamesLost
    val ties = statsManager.ties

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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Statistiky", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Gold)
                TextButton(onClick = onBack) {
                    Text("✕", fontSize = 22.sp, color = Color.White.copy(alpha = 0.35f))
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Win rate card
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .border(1.dp, Gold.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Win rate circle
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { (winRate / 100).toFloat() },
                                modifier = Modifier.size(80.dp),
                                strokeWidth = 8.dp,
                                color = Color(0xFF33CC66),
                                trackColor = Color.White.copy(alpha = 0.1f)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${winRate.toInt()}%", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("Win", fontSize = 10.sp, color = Color.White.copy(alpha = 0.45f))
                            }
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥 ", fontSize = 13.sp)
                                val s = currentStreak
                                Text(
                                    when {
                                        s > 0 -> "Série ${s}× výher"
                                        s < 0 -> "Série ${abs(s)}× proher"
                                        else -> "Bez série"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        s > 0 -> Color.Green
                                        s < 0 -> Color.Red
                                        else -> Color.White.copy(alpha = 0.6f)
                                    }
                                )
                            }
                            Text("🏆 Největší výhra: $biggestWin Kč", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text("♣ Odehráno: $gamesPlayed kol", fontSize = 13.sp, color = Color.White.copy(alpha = 0.65f))
                        }
                    }
                }

                // Stats grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCell("$gamesWon", "Výhry", Color.Green, Modifier.weight(1f))
                        StatCell("$gamesLost", "Prohry", Color.Red, Modifier.weight(1f))
                        StatCell("$ties", "Remízy", Color.Yellow, Modifier.weight(1f))
                        StatCell("$blackjacks", "Blackjack", Gold, Modifier.weight(1f))
                    }
                }

                // Achievements
                item {
                    Text("ODZNAKY", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.35f), letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 4.dp))
                }
                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(((achievements.size / 4 + 1) * 80).dp)
                    ) {
                        items(achievements) { ach ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (ach.isUnlocked) Gold.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, if (ach.isUnlocked) Gold.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        achievementEmoji(ach.icon),
                                        fontSize = 18.sp,
                                        color = if (ach.isUnlocked) Gold else Color.White.copy(alpha = 0.2f)
                                    )
                                }
                                Text(ach.title, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = if (ach.isUnlocked) Color.White else Color.White.copy(alpha = 0.3f), textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }

                // History
                item {
                    Text("POSLEDNÍ KOLA", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.35f), letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 4.dp))
                }
                if (history.isEmpty()) {
                    item {
                        Text("Zatím žádné odehrané kolo", fontSize = 14.sp, color = Color.White.copy(alpha = 0.3f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                    }
                } else {
                    items(history.take(30)) { record ->
                        HistoryRow(record)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.45f), textAlign = TextAlign.Center)
    }
}

@Composable
private fun HistoryRow(record: RoundRecord) {
    val col = when {
        record.result.isPositive -> Color.Green
        record.result.isNegative -> Color.Red
        else -> Color.Yellow
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(record.result.emoji, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = col, modifier = Modifier.width(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(record.result.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = col)
        Spacer(Modifier.weight(1f))
        Text("Sázka ${record.bet} Kč", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
        Spacer(Modifier.width(8.dp))
        Text(
            if (record.net >= 0) "+${record.net} Kč" else "${record.net} Kč",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                record.net > 0 -> Color.Green
                record.net < 0 -> Color.Red
                else -> Color.Yellow
            }
        )
    }
}

private fun achievementEmoji(icon: String): String = when (icon) {
    "star" -> "⭐"
    "flame" -> "🔥"
    "bolt" -> "⚡"
    "hundred" -> "💯"
    "trophy" -> "🏆"
    "crown" -> "👑"
    "heart" -> "❤️"
    "dollar" -> "💰"
    "split" -> "✂️"
    "shield" -> "🛡️"
    else -> "🏅"
}
