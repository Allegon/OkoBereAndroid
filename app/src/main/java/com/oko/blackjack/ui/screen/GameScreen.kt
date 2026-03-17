package com.oko.blackjack.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oko.blackjack.model.GameState
import com.oko.blackjack.model.isSoft
import com.oko.blackjack.model.totalValue
import com.oko.blackjack.ui.component.CardView
import com.oko.blackjack.ui.component.CasinoChipFace
import com.oko.blackjack.ui.component.ChipButton
import com.oko.blackjack.ui.theme.*
import com.oko.blackjack.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    vm: GameViewModel,
    onNavigateStats: () -> Unit,
    onNavigateChallenges: () -> Unit,
    onNavigateSpin: () -> Unit,
    onToggleMusic: () -> Unit,
    isMusicEnabled: Boolean
) {
    val playerCards by vm.playerCards.collectAsState()
    val dealerCards by vm.dealerCards.collectAsState()
    val gameState by vm.gameState.collectAsState()
    val message by vm.message.collectAsState()
    val isDealerDrawing by vm.isDealerDrawing.collectAsState()
    val balance by vm.balance.collectAsState()
    val currentBet by vm.currentBet.collectAsState()
    val lastWin by vm.lastWin.collectAsState()
    val roundsPlayed by vm.roundsPlayed.collectAsState()
    val splitHand by vm.splitHand.collectAsState()
    val activeHand by vm.activeHand.collectAsState()
    val splitState by vm.splitState.collectAsState()
    val insuranceAvailable by vm.insuranceAvailable.collectAsState()
    val pendingBanner by vm.achievementManager.pendingBanner.collectAsState()
    val dailyBonusAvailable by vm.statsManager.dailyBonusAvailable.collectAsState()

    var showDailyBonus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.newRound()
        vm.statsManager.checkDailyBonus()
        delay(800)
        if (vm.statsManager.dailyBonusAvailable.value) showDailyBonus = true
    }

    // Auto-dismiss achievement banner
    LaunchedEffect(pendingBanner) {
        if (pendingBanner != null) {
            delay(3000)
            vm.achievementManager.dismissBanner()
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
            modifier = Modifier.fillMaxSize()
        ) {
            // Toolbar
            TopBar(
                balance = balance,
                currentBet = currentBet,
                roundsPlayed = roundsPlayed,
                onStats = onNavigateStats,
                onChallenges = onNavigateChallenges,
                onSpin = onNavigateSpin,
                onToggleMusic = onToggleMusic,
                isMusicEnabled = isMusicEnabled
            )

            // Table area
            TableArea(
                dealerCards = dealerCards,
                playerCards = playerCards,
                splitHand = splitHand,
                gameState = gameState,
                isDealerDrawing = isDealerDrawing,
                message = message,
                dealerEmoji = vm.dealerEmoji,
                playerScore = vm.playerScore,
                dealerScore = vm.dealerScore,
                splitScore = vm.splitScore,
                activeHand = activeHand,
                splitState = splitState,
                currentBet = currentBet,
                isBetting = vm.isBetting,
                isSplit = vm.isSplit,
                isPlayerSoft = playerCards.isSoft(),
                isSplitSoft = splitHand.isSoft(),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            )

            Spacer(Modifier.height(6.dp))

            // Controls
            ControlsPanel(
                vm = vm,
                gameState = gameState,
                isDealerDrawing = isDealerDrawing,
                insuranceAvailable = insuranceAvailable,
                currentBet = currentBet,
                balance = balance,
                lastWin = lastWin,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
            )
        }

        // Daily bonus banner
        AnimatedVisibility(
            visible = showDailyBonus,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            DailyBonusBanner(
                onClaim = {
                    vm.applyDailyBonus()
                    showDailyBonus = false
                }
            )
        }

        // Achievement banner
        AnimatedVisibility(
            visible = pendingBanner != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        ) {
            pendingBanner?.let { ach ->
                AchievementBanner(title = ach.title, description = ach.description)
            }
        }
    }
}

@Composable
private fun TopBar(
    balance: Int, currentBet: Int, roundsPlayed: Int,
    onStats: () -> Unit, onChallenges: () -> Unit, onSpin: () -> Unit,
    onToggleMusic: () -> Unit, isMusicEnabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Balance
        Column {
            Text("ZŮSTATEK", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f), letterSpacing = 1.5.sp)
            Text("$balance Kč", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Gold)
        }
        Spacer(Modifier.weight(1f))
        if (currentBet > 0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SÁZKA", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f), letterSpacing = 1.5.sp)
                Text("$currentBet Kč", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Yellow)
            }
            Spacer(Modifier.weight(1f))
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("KOLO", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f), letterSpacing = 1.5.sp)
            Text("${roundsPlayed + 1}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
        }
    }

    // Toolbar icons
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onStats) { Text("📊", fontSize = 20.sp) }
            TextButton(onClick = onChallenges) { Text("🚩", fontSize = 20.sp) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onSpin) { Text("🎰", fontSize = 20.sp) }
            TextButton(onClick = onToggleMusic) {
                Text(if (isMusicEnabled) "🔊" else "🔇", fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun TableArea(
    dealerCards: List<com.oko.blackjack.model.Card>,
    playerCards: List<com.oko.blackjack.model.Card>,
    splitHand: List<com.oko.blackjack.model.Card>,
    gameState: GameState,
    isDealerDrawing: Boolean,
    message: String,
    dealerEmoji: String,
    playerScore: Int,
    dealerScore: Int,
    splitScore: Int,
    activeHand: Int,
    splitState: GameState?,
    currentBet: Int,
    isBetting: Boolean,
    isSplit: Boolean,
    isPlayerSoft: Boolean,
    isSplitSoft: Boolean,
    modifier: Modifier
) {
    val isPlaying = gameState == GameState.PLAYING
    val hideSecond = isPlaying || isDealerDrawing

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CasinoGreen, CasinoGreenDark)
                )
            )
            .border(2.dp, GoldLight.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Dealer + message bubble
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                // Dealer button
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(3.dp, Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dealerEmoji, fontSize = 18.sp)
                        Text("DEALER", fontSize = 6.sp, fontWeight = FontWeight.Black, color = Color.Black.copy(alpha = 0.55f), letterSpacing = 1.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                // Message bubble
                Text(
                    message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(11.dp))
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // Dealer cards
            CardRow(
                label = "DEALER",
                cards = dealerCards,
                scoreText = if (hideSecond) "?" else "$dealerScore",
                hideSecond = hideSecond,
                isActive = isDealerDrawing,
                isBust = false
            )

            // Divider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.15f)))
                Text(" ✦ ", fontSize = 8.sp, color = Gold.copy(alpha = 0.6f))
                Spacer(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.15f)))
            }

            // Bet chips on table
            if (currentBet > 0 && !isBetting) {
                BetChipsOnTable(currentBet)
                Spacer(Modifier.height(6.dp))
            }

            // Player cards
            if (isSplit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        CardRow(
                            label = "RUKA 1",
                            cards = playerCards,
                            scoreText = if (playerCards.isEmpty()) "" else "$playerScore${if (isPlayerSoft) "*" else ""}",
                            hideSecond = false,
                            isActive = isPlaying && activeHand == 0,
                            isBust = playerScore > 21
                        )
                    }
                    Box(Modifier.weight(1f)) {
                        CardRow(
                            label = "RUKA 2",
                            cards = splitHand,
                            scoreText = if (splitHand.isEmpty()) "" else "$splitScore${if (isSplitSoft) "*" else ""}",
                            hideSecond = false,
                            isActive = isPlaying && activeHand == 1,
                            isBust = splitScore > 21
                        )
                    }
                }
            } else {
                CardRow(
                    label = "VY",
                    cards = playerCards,
                    scoreText = if (playerCards.isEmpty()) "" else "$playerScore${if (isPlayerSoft) " měkká" else ""}",
                    hideSecond = false,
                    isActive = false,
                    isBust = playerScore > 21
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CardRow(
    label: String,
    cards: List<com.oko.blackjack.model.Card>,
    scoreText: String,
    hideSecond: Boolean,
    isActive: Boolean,
    isBust: Boolean
) {
    val borderColor = if (isActive) Gold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.08f)
    val bgColor = if (isActive) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.18f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (isActive) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f), letterSpacing = 1.8.sp)
            if (scoreText.isNotEmpty()) {
                ScoreBadge(scoreText, highlight = false, bust = isBust)
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
        ) {
            items(cards.mapIndexed { idx, card -> idx to card }, key = { it.second.id }) { (idx, card) ->
                CardView(card = card, faceDown = hideSecond && idx == 1)
            }
        }
    }
}

@Composable
private fun ScoreBadge(text: String, highlight: Boolean, bust: Boolean) {
    val color = when {
        bust -> Color.Red
        highlight -> Color.Yellow
        else -> Color.White
    }
    Text(
        text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = if (bust) 0.2f else 0.12f))
            .border(1.5.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

@Composable
private fun BetChipsOnTable(currentBet: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CasinoChipFace(value = currentBet.coerceAtMost(100), size = 30.dp)
        Column {
            Text("SÁZKA", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f), letterSpacing = 1.4.sp)
            Text("$currentBet Kč", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Gold)
        }
    }
}

@Composable
private fun ControlsPanel(
    vm: GameViewModel,
    gameState: GameState,
    isDealerDrawing: Boolean,
    insuranceAvailable: Boolean,
    currentBet: Int,
    balance: Int,
    lastWin: Int,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Gold.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        when {
            vm.isBetting -> BettingPanel(vm, currentBet, balance)
            vm.isPlaying || vm.isDealerTurn -> PlayingPanel(vm, insuranceAvailable, currentBet)
            else -> ResultPanel(vm, lastWin)
        }
    }
}

@Composable
private fun BettingPanel(vm: GameViewModel, currentBet: Int, balance: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (chip in vm.chipValues) {
                ChipButton(value = chip, disabled = balance < chip) { vm.addChip(chip) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CasinoButton(
                "Smazat sázku",
                colors = listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.07f)),
                disabled = currentBet == 0,
                modifier = Modifier.weight(1f)
            ) { vm.clearBet() }
            CasinoButton(
                "Rozdat",
                colors = listOf(Color(0xFFE6C833), Color(0xFFB38F1A)),
                textColor = Color.Black,
                disabled = !vm.canDeal,
                modifier = Modifier.weight(1f)
            ) { vm.deal() }
        }
    }
}

@Composable
private fun PlayingPanel(vm: GameViewModel, insuranceAvailable: Boolean, currentBet: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (insuranceAvailable) {
            InsurancePanel(vm, currentBet)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CasinoButton(
                "Líznout",
                colors = listOf(Color(0xFF3380FF), Color(0xFF1A51CC)),
                disabled = !vm.isPlaying || insuranceAvailable,
                modifier = Modifier.weight(1f)
            ) { vm.hit() }
            CasinoButton(
                "Stát",
                colors = listOf(Color(0xFFF28514), Color(0xFFBF5C0A)),
                disabled = !vm.isPlaying || insuranceAvailable,
                modifier = Modifier.weight(1f)
            ) { vm.stand() }
        }
        if (vm.canDoubleDown) {
            CasinoButton(
                "Double Down",
                colors = listOf(Color(0xFF941FC7), Color(0xFF660F94)),
                disabled = insuranceAvailable,
                modifier = Modifier.fillMaxWidth()
            ) { vm.doubleDown() }
        }
        if (vm.canSplit) {
            CasinoButton(
                "Split",
                colors = listOf(Color(0xFFD9AD2E), Color(0xFFA6801A)),
                textColor = Color.Black,
                modifier = Modifier.fillMaxWidth()
            ) { vm.split() }
        }
    }
}

@Composable
private fun InsurancePanel(vm: GameViewModel, currentBet: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Dealer má eso. Pojistka?", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f), textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CasinoButton(
                "Pojistka (${currentBet / 2} Kč)",
                colors = listOf(Color(0xFF1AA64D), Color(0xFF0F7333)),
                modifier = Modifier.weight(1f)
            ) { vm.takeInsurance() }
            CasinoButton(
                "Ne",
                colors = listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.06f)),
                modifier = Modifier.weight(1f)
            ) { vm.declineInsurance() }
        }
    }
}

@Composable
private fun ResultPanel(vm: GameViewModel, lastWin: Int) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (lastWin > 0) {
            Text(
                "+$lastWin Kč",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )
        }
        CasinoButton(
            "Nové kolo",
            colors = listOf(Color(0xFFE6C833), Color(0xFFB38F1A)),
            textColor = Color.Black,
            modifier = Modifier.fillMaxWidth()
        ) { vm.newRound() }
    }
}

@Composable
private fun CasinoButton(
    label: String,
    colors: List<Color>,
    textColor: Color = Color.White,
    disabled: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (disabled) Brush.linearGradient(listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.07f)))
    else Brush.linearGradient(colors)
    val tc = if (disabled) Color.White.copy(alpha = 0.25f) else textColor

    Button(
        onClick = onClick,
        enabled = !disabled,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
    ) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = tc)
    }
}

@Composable
private fun DailyBonusBanner(onClaim: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🎁", fontSize = 32.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Denní odměna", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Přijďte si zahrát každý den!", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
        }
        Button(
            onClick = onClaim,
            colors = ButtonDefaults.buttonColors(containerColor = Gold)
        ) {
            Text("+100 Kč", fontWeight = FontWeight.ExtraBold, color = Color.Black, fontSize = 14.sp)
        }
    }
}

@Composable
private fun AchievementBanner(title: String, description: String) {
    Row(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⭐", fontSize = 26.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Nový odznak!", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Gold.copy(alpha = 0.8f), letterSpacing = 1.sp)
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(description, fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f))
        }
    }
}
