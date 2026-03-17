package com.oko.blackjack.model

import java.util.UUID

enum class Suit(val symbol: String, val isRed: Boolean) {
    HEARTS("♥", true),
    DIAMONDS("♦", true),
    CLUBS("♣", false),
    SPADES("♠", false)
}

enum class Rank(val display: String, val baseValue: Int) {
    TWO("2", 2), THREE("3", 3), FOUR("4", 4), FIVE("5", 5),
    SIX("6", 6), SEVEN("7", 7), EIGHT("8", 8), NINE("9", 9),
    TEN("10", 10), JACK("J", 10), QUEEN("Q", 10), KING("K", 10),
    ACE("A", 11)
}

data class Card(
    val rank: Rank,
    val suit: Suit,
    val id: String = UUID.randomUUID().toString()
) {
    val displayName: String get() = rank.display
    val suitSymbol: String get() = suit.symbol
    val isRed: Boolean get() = suit.isRed
}

fun List<Card>.totalValue(): Int {
    var total = 0
    var aces = 0
    for (card in this) {
        if (card.rank == Rank.ACE) {
            aces++
            total += 11
        } else {
            total += card.rank.baseValue
        }
    }
    while (total > 21 && aces > 0) {
        total -= 10
        aces--
    }
    return total
}

fun List<Card>.isSoft(): Boolean {
    var total = 0
    var aces = 0
    for (card in this) {
        if (card.rank == Rank.ACE) { aces++; total += 11 }
        else { total += card.rank.baseValue }
    }
    var remaining = aces
    while (total > 21 && remaining > 0) { total -= 10; remaining-- }
    return remaining > 0
}

fun createShuffledDeck(): MutableList<Card> {
    val deck = mutableListOf<Card>()
    for (suit in Suit.entries) {
        for (rank in Rank.entries) {
            deck.add(Card(rank, suit))
        }
    }
    deck.shuffle()
    return deck
}
