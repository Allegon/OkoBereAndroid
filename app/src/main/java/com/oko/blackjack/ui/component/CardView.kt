package com.oko.blackjack.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.model.Card
import com.oko.blackjack.ui.theme.*

@Composable
fun CardView(card: Card, faceDown: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(9.dp)
    if (faceDown) {
        FaceDownCard(modifier.size(60.dp, 88.dp))
    } else {
        FaceUpCard(card, modifier.size(60.dp, 88.dp))
    }
}

@Composable
private fun FaceDownCard(modifier: Modifier) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF8C0F14), Color(0xFF5C0508))
                )
            )
            .border(1.dp, Gold.copy(alpha = 0.5f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text("♦", fontSize = 14.sp, color = Gold.copy(alpha = 0.35f))
    }
}

@Composable
private fun FaceUpCard(card: Card, modifier: Modifier) {
    val shape = RoundedCornerShape(9.dp)
    val suitColor = if (card.isRed) CardRed else CardBlack

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Color.Black.copy(alpha = 0.2f), shape)
    ) {
        // Top-left corner
        Column(
            modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(card.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = suitColor, lineHeight = 14.sp)
            Text(card.suitSymbol, fontSize = 10.sp, color = suitColor, lineHeight = 10.sp)
        }

        // Center suit
        Text(
            card.suitSymbol,
            fontSize = 32.sp,
            color = suitColor,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom-right corner (rotated)
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(card.suitSymbol, fontSize = 10.sp, color = suitColor, lineHeight = 10.sp)
            Text(card.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = suitColor, lineHeight = 14.sp)
        }
    }
}
