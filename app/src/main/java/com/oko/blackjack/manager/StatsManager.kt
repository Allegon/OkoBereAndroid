package com.oko.blackjack.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.oko.blackjack.model.GameState
import com.oko.blackjack.model.RoundRecord
import com.oko.blackjack.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class StatsManager private constructor(private val prefs: SharedPreferences) {

    companion object {
        @Volatile private var instance: StatsManager? = null
        fun getInstance(context: Context): StatsManager {
            return instance ?: synchronized(this) {
                instance ?: StatsManager(
                    context.applicationContext.getSharedPreferences("stats", Context.MODE_PRIVATE)
                ).also { instance = it }
            }
        }
    }

    private val gson = Gson()

    private val _gamesPlayed = MutableStateFlow(0)
    val gamesPlayed = _gamesPlayed.asStateFlow()

    private val _gamesWon = MutableStateFlow(0)
    val gamesWon = _gamesWon.asStateFlow()

    private val _blackjacks = MutableStateFlow(0)
    val blackjacks = _blackjacks.asStateFlow()

    private val _biggestWin = MutableStateFlow(0)
    val biggestWin = _biggestWin.asStateFlow()

    private val _currentStreak = MutableStateFlow(0)
    val currentStreak = _currentStreak.asStateFlow()

    private val _bestStreak = MutableStateFlow(0)
    val bestStreak = _bestStreak.asStateFlow()

    private val _history = MutableStateFlow<List<RoundRecord>>(emptyList())
    val history = _history.asStateFlow()

    private val _dailyBonusAvailable = MutableStateFlow(false)
    val dailyBonusAvailable = _dailyBonusAvailable.asStateFlow()

    val gamesLost: Int get() = _history.value.count { it.result.isNegative }
    val ties: Int get() = _history.value.count { it.result == RoundResult.TIE }
    val winRate: Double
        get() = if (_gamesPlayed.value > 0)
            _gamesWon.value.toDouble() / _gamesPlayed.value * 100 else 0.0

    init { load(); checkDailyBonus() }

    fun record(state: GameState, bet: Int, net: Int) {
        val r = when (state) {
            GameState.PLAYER_WINS -> RoundResult.WIN
            GameState.BLACKJACK -> RoundResult.BLACKJACK
            GameState.TIE -> RoundResult.TIE
            GameState.PLAYER_BUST -> RoundResult.BUST
            else -> RoundResult.LOSS
        }

        _gamesPlayed.value++
        if (r.isPositive) {
            _gamesWon.value++
            _currentStreak.value = (if (_currentStreak.value < 0) 0 else _currentStreak.value) + 1
        } else if (r.isNegative) {
            _currentStreak.value = (if (_currentStreak.value > 0) 0 else _currentStreak.value) - 1
        }
        if (r == RoundResult.BLACKJACK) _blackjacks.value++
        if (net > _biggestWin.value) _biggestWin.value = net
        if (_currentStreak.value > _bestStreak.value) _bestStreak.value = _currentStreak.value

        val newHistory = _history.value.toMutableList()
        newHistory.add(0, RoundRecord(result = r, bet = bet, net = net))
        if (newHistory.size > 50) _history.value = newHistory.take(50)
        else _history.value = newHistory

        save()
    }

    fun claimDailyBonus() {
        prefs.edit().putLong("lastDailyBonus", System.currentTimeMillis()).apply()
        _dailyBonusAvailable.value = false
    }

    fun checkDailyBonus() {
        val last = prefs.getLong("lastDailyBonus", 0L)
        if (last == 0L) {
            _dailyBonusAvailable.value = true
        } else {
            val cal = java.util.Calendar.getInstance()
            val today = cal.get(java.util.Calendar.DAY_OF_YEAR)
            cal.timeInMillis = last
            val lastDay = cal.get(java.util.Calendar.DAY_OF_YEAR)
            _dailyBonusAvailable.value = today != lastDay
        }
    }

    private fun save() {
        prefs.edit()
            .putInt("s_played", _gamesPlayed.value)
            .putInt("s_won", _gamesWon.value)
            .putInt("s_blackjacks", _blackjacks.value)
            .putInt("s_biggestWin", _biggestWin.value)
            .putInt("s_streak", _currentStreak.value)
            .putInt("s_bestStreak", _bestStreak.value)
            .putString("s_history", gson.toJson(_history.value))
            .apply()
    }

    private fun load() {
        _gamesPlayed.value = prefs.getInt("s_played", 0)
        _gamesWon.value = prefs.getInt("s_won", 0)
        _blackjacks.value = prefs.getInt("s_blackjacks", 0)
        _biggestWin.value = prefs.getInt("s_biggestWin", 0)
        _currentStreak.value = prefs.getInt("s_streak", 0)
        _bestStreak.value = prefs.getInt("s_bestStreak", 0)
        val json = prefs.getString("s_history", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<RoundRecord>>() {}.type
                _history.value = gson.fromJson(json, type)
            } catch (_: Exception) {}
        }
    }
}
