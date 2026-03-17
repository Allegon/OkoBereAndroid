package com.oko.blackjack.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.oko.blackjack.model.Achievement
import com.oko.blackjack.model.Card
import com.oko.blackjack.model.GameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AchievementManager private constructor(private val prefs: SharedPreferences) {

    companion object {
        @Volatile private var instance: AchievementManager? = null
        fun getInstance(context: Context): AchievementManager {
            return instance ?: synchronized(this) {
                instance ?: AchievementManager(
                    context.applicationContext.getSharedPreferences("achievements", Context.MODE_PRIVATE)
                ).also { instance = it }
            }
        }
    }

    private val gson = Gson()

    private val defaults = listOf(
        Achievement("firstBlackjack", "Blackjack!", "Získejte první blackjack", "star"),
        Achievement("streak5", "Série 5", "5 výher v řadě", "flame"),
        Achievement("streak7", "Série 7", "7 výher v řadě", "flame"),
        Achievement("streak10", "Série 10", "10 výher v řadě", "bolt"),
        Achievement("rounds100", "Zkušený hráč", "Odehrajte 100 kol", "hundred"),
        Achievement("bigWin500", "Velká výhra", "Vyhrajte 500 Kč v jednom kole", "trophy"),
        Achievement("bigWin1000", "Jackpot", "Vyhrajte 1 000 Kč v jednom kole", "crown"),
        Achievement("comeback", "Návrat", "Vraťte se z nuly", "heart"),
        Achievement("allIn", "Vše nebo nic", "Vsaďte vše, co máte", "dollar"),
        Achievement("splitWin", "Mistr splitu", "Vyhrajte ruku při splitu", "split"),
        Achievement("insuranceWin", "Pojistka funguje", "Pojistka se vyplatila", "shield"),
    )

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements = _achievements.asStateFlow()

    private val _pendingBanner = MutableStateFlow<Achievement?>(null)
    val pendingBanner = _pendingBanner.asStateFlow()

    init { load() }

    fun evaluate(
        state: GameState,
        net: Int,
        currentBet: Int,
        playerCards: List<Card>,
        splitHand: List<Card>,
        insuranceWon: Boolean,
        balance: Int,
        gamesPlayed: Int,
        currentStreak: Int,
        hadZeroBalance: Boolean
    ) {
        if (state == GameState.BLACKJACK) unlock("firstBlackjack")
        if (currentStreak >= 5) unlock("streak5")
        if (currentStreak >= 7) unlock("streak7")
        if (currentStreak >= 10) unlock("streak10")
        if (gamesPlayed >= 100) unlock("rounds100")
        if (net >= 500) unlock("bigWin500")
        if (net >= 1000) unlock("bigWin1000")
        if (hadZeroBalance && balance > 0) unlock("comeback")
        if (hadZeroBalance && currentBet > 0) unlock("allIn")
        if (splitHand.isNotEmpty() && (state == GameState.PLAYER_WINS || state == GameState.BLACKJACK)) unlock("splitWin")
        if (insuranceWon) unlock("insuranceWin")
    }

    fun dismissBanner() {
        _pendingBanner.value = null
    }

    private fun unlock(id: String) {
        val list = _achievements.value.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0 || list[idx].isUnlocked) return
        list[idx] = list[idx].copy(unlockedAt = System.currentTimeMillis())
        _achievements.value = list
        _pendingBanner.value = list[idx]
        save()
    }

    private fun load() {
        val json = prefs.getString("achievements_v1", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<Achievement>>() {}.type
                val saved: List<Achievement> = gson.fromJson(json, type)
                _achievements.value = defaults.map { def ->
                    val s = saved.find { it.id == def.id }
                    if (s != null) def.copy(unlockedAt = s.unlockedAt) else def
                }
                return
            } catch (_: Exception) {}
        }
        _achievements.value = defaults
    }

    private fun save() {
        prefs.edit().putString("achievements_v1", gson.toJson(_achievements.value)).apply()
    }
}
