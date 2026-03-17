package com.oko.blackjack.model

data class DailyChallenge(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    var progress: Int = 0,
    var rewardClaimed: Boolean = false
) {
    val isComplete: Boolean get() = progress >= target
    val progressRatio: Float get() = (progress.toFloat() / target).coerceIn(0f, 1f)
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    var unlockedAt: Long? = null
) {
    val isUnlocked: Boolean get() = unlockedAt != null
}
