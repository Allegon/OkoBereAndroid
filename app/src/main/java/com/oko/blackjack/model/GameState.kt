package com.oko.blackjack.model

enum class GameState {
    BETTING,
    PLAYING,
    PLAYER_BUST,
    DEALER_WINS,
    PLAYER_WINS,
    TIE,
    BLACKJACK
}

enum class RoundResult(val label: String, val emoji: String) {
    WIN("Výhra", "✓"),
    LOSS("Prohra", "✗"),
    TIE("Remíza", "="),
    BLACKJACK("Blackjack!", "★"),
    BUST("Přehoz", "✗");

    val isPositive: Boolean get() = this == WIN || this == BLACKJACK
    val isNegative: Boolean get() = this == LOSS || this == BUST
}

data class RoundRecord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: Long = System.currentTimeMillis(),
    val result: RoundResult,
    val bet: Int,
    val net: Int
)
