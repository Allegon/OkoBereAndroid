package com.oko.blackjack.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.oko.blackjack.model.DailyChallenge
import com.oko.blackjack.model.GameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

data class ChallengeState(
    val date: String,
    val challenges: List<DailyChallenge>,
    val allRewardClaimed: Boolean
)

class ChallengeManager private constructor(private val prefs: SharedPreferences) {

    companion object {
        @Volatile private var instance: ChallengeManager? = null
        fun getInstance(context: Context): ChallengeManager {
            return instance ?: synchronized(this) {
                instance ?: ChallengeManager(
                    context.applicationContext.getSharedPreferences("challenges", Context.MODE_PRIVATE)
                ).also { instance = it }
            }
        }
    }

    private val gson = Gson()
    private val df = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val _challenges = MutableStateFlow<List<DailyChallenge>>(emptyList())
    val challenges = _challenges.asStateFlow()

    private val _allRewardClaimed = MutableStateFlow(false)
    val allRewardClaimed = _allRewardClaimed.asStateFlow()

    // Reward callback – set by ViewModel
    var onReward: ((Int) -> Unit)? = null

    init { load() }

    fun record(state: GameState, bet: Int, playerScore: Int, doubledDown: Boolean, currentStreak: Int) {
        var changed = false
        val list = _challenges.value.toMutableList()

        for (i in list.indices) {
            if (list[i].isComplete) continue
            val ch = list[i]
            when (ch.id) {
                "winRounds" -> if (state == GameState.PLAYER_WINS || state == GameState.BLACKJACK) {
                    list[i] = ch.copy(progress = ch.progress + 1); changed = true
                }
                "hitBlackjack" -> if (state == GameState.BLACKJACK) {
                    list[i] = ch.copy(progress = ch.progress + 1); changed = true
                }
                "betTotal500" -> {
                    list[i] = ch.copy(progress = minOf(ch.target, ch.progress + bet)); changed = true
                }
                "winStreak2" -> if (currentStreak >= 2) {
                    list[i] = ch.copy(progress = minOf(ch.target, currentStreak)); changed = true
                }
                "playRounds5" -> {
                    list[i] = ch.copy(progress = ch.progress + 1); changed = true
                }
                "winWith21" -> if ((state == GameState.PLAYER_WINS || state == GameState.BLACKJACK) && playerScore == 21) {
                    list[i] = ch.copy(progress = ch.progress + 1); changed = true
                }
                "winDoubleDown" -> if (doubledDown && (state == GameState.PLAYER_WINS || state == GameState.BLACKJACK)) {
                    list[i] = ch.copy(progress = ch.progress + 1); changed = true
                }
            }
        }

        if (changed) {
            _challenges.value = list
            checkRewards()
            save()
        }
    }

    private fun checkRewards() {
        val list = _challenges.value.toMutableList()
        for (i in list.indices) {
            if (list[i].isComplete && !list[i].rewardClaimed) {
                list[i] = list[i].copy(rewardClaimed = true)
                onReward?.invoke(100)
            }
        }
        if (!_allRewardClaimed.value && list.all { it.isComplete }) {
            _allRewardClaimed.value = true
            onReward?.invoke(300)
        }
        _challenges.value = list
    }

    private fun generateNewChallenges() {
        val pool = listOf(
            DailyChallenge("winRounds", "Výherní série", "Vyhrajte 3 kola", 3),
            DailyChallenge("hitBlackjack", "Blackjack!", "Získejte 1 blackjack", 1),
            DailyChallenge("betTotal500", "Velký sázkař", "Vsaďte celkem 500 Kč", 500),
            DailyChallenge("winStreak2", "Dvojitá výhra", "Dvě výhry v řadě", 2),
            DailyChallenge("playRounds5", "Hráč", "Odehrajte 5 kol", 5),
            DailyChallenge("winWith21", "Plná čára", "Vyhrajte s 21 body", 1),
            DailyChallenge("winDoubleDown", "Double Down výhra", "Vyhrajte po zdvojení sázky", 1),
        )
        _challenges.value = pool.shuffled().take(3)
        _allRewardClaimed.value = false
        save()
    }

    private fun load() {
        val json = prefs.getString("dailyChallenges", null)
        if (json != null) {
            try {
                val state = gson.fromJson(json, ChallengeState::class.java)
                if (state.date == df.format(Date())) {
                    _challenges.value = state.challenges
                    _allRewardClaimed.value = state.allRewardClaimed
                    return
                }
            } catch (_: Exception) {}
        }
        generateNewChallenges()
    }

    private fun save() {
        val state = ChallengeState(df.format(Date()), _challenges.value, _allRewardClaimed.value)
        prefs.edit().putString("dailyChallenges", gson.toJson(state)).apply()
    }
}
