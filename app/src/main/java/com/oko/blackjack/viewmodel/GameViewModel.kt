package com.oko.blackjack.viewmodel

import android.app.Application
import android.content.SharedPreferences
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.oko.blackjack.manager.AchievementManager
import com.oko.blackjack.manager.ChallengeManager
import com.oko.blackjack.manager.StatsManager
import com.oko.blackjack.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences("game", android.content.Context.MODE_PRIVATE)
    private val vibrator: Vibrator? =
        application.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator

    val statsManager = StatsManager.getInstance(application)
    val challengeManager = ChallengeManager.getInstance(application)
    val achievementManager = AchievementManager.getInstance(application)

    // Stav hry
    private val _playerCards = MutableStateFlow<List<Card>>(emptyList())
    val playerCards = _playerCards.asStateFlow()

    private val _dealerCards = MutableStateFlow<List<Card>>(emptyList())
    val dealerCards = _dealerCards.asStateFlow()

    private val _gameState = MutableStateFlow(GameState.BETTING)
    val gameState = _gameState.asStateFlow()

    private val _message = MutableStateFlow("Vsaďte žetony")
    val message = _message.asStateFlow()

    private val _isDealerDrawing = MutableStateFlow(false)
    val isDealerDrawing = _isDealerDrawing.asStateFlow()

    // Finance
    private val _balance = MutableStateFlow(prefs.getInt("balance", 500))
    val balance = _balance.asStateFlow()

    private val _currentBet = MutableStateFlow(0)
    val currentBet = _currentBet.asStateFlow()

    private val _lastWin = MutableStateFlow(0)
    val lastWin = _lastWin.asStateFlow()

    private val _roundsPlayed = MutableStateFlow(0)
    val roundsPlayed = _roundsPlayed.asStateFlow()

    // Double Down
    private val _doubledDown = MutableStateFlow(false)

    // All-in tracking
    private var hadZeroBalance = false

    // Split
    private val _splitHand = MutableStateFlow<List<Card>>(emptyList())
    val splitHand = _splitHand.asStateFlow()

    private val _activeHand = MutableStateFlow(0)
    val activeHand = _activeHand.asStateFlow()

    private var splitBet = 0

    private val _splitState = MutableStateFlow<GameState?>(null)
    val splitState = _splitState.asStateFlow()

    // Insurance
    private var insuranceBet = 0

    private val _insuranceAvailable = MutableStateFlow(false)
    val insuranceAvailable = _insuranceAvailable.asStateFlow()

    // Deck
    private var deck = mutableListOf<Card>()

    // Computed
    val playerScore: Int get() = _playerCards.value.totalValue()
    val dealerScore: Int get() = _dealerCards.value.totalValue()
    val splitScore: Int get() = _splitHand.value.totalValue()

    val isBetting: Boolean get() = _gameState.value == GameState.BETTING
    val isPlaying: Boolean get() = _gameState.value == GameState.PLAYING && !_isDealerDrawing.value
    val isDealerTurn: Boolean get() = _gameState.value == GameState.PLAYING && _isDealerDrawing.value
    val isFinished: Boolean get() = !isBetting && !isPlaying && !isDealerTurn
    val canDeal: Boolean get() = _currentBet.value > 0 && isBetting
    val isBroke: Boolean get() = _balance.value == 0 && _currentBet.value == 0
    val isSplit: Boolean get() = _splitHand.value.isNotEmpty()

    val canDoubleDown: Boolean
        get() = isPlaying && !_doubledDown.value && _playerCards.value.size == 2
                && !isSplit && _balance.value >= _currentBet.value

    val canSplit: Boolean
        get() = isPlaying && _playerCards.value.size == 2 && !isSplit
                && _playerCards.value[0].rank == _playerCards.value[1].rank
                && _balance.value >= _currentBet.value

    val chipValues = listOf(10, 25, 50, 100)

    val dealerEmoji: String
        get() = when (_gameState.value) {
            GameState.BETTING -> "🎩"
            GameState.PLAYING -> when {
                _isDealerDrawing.value -> "🤨"
                _insuranceAvailable.value -> "👀"
                else -> "🙂"
            }
            GameState.PLAYER_BUST -> "😏"
            GameState.DEALER_WINS -> "😎"
            GameState.PLAYER_WINS -> "😅"
            GameState.TIE -> "🤝"
            GameState.BLACKJACK -> "🥲"
        }

    init {
        challengeManager.onReward = { amount -> addReward(amount) }
    }

    // MARK: – Sázení

    fun addChip(value: Int) {
        if (!isBetting || _balance.value < value) return
        _balance.value -= value
        _currentBet.value += value
        if (_balance.value == 0) hadZeroBalance = true
        saveBalance()
        haptic(VibrationEffect.EFFECT_TICK)
    }

    fun clearBet() {
        if (!isBetting || _currentBet.value == 0) return
        _balance.value += _currentBet.value
        _currentBet.value = 0
        saveBalance()
    }

    // MARK: – Průběh kola

    fun deal() {
        if (!canDeal) return
        haptic(VibrationEffect.EFFECT_CLICK)
        deck = createShuffledDeck()
        _playerCards.value = emptyList()
        _dealerCards.value = emptyList()
        _splitHand.value = emptyList()
        splitBet = 0
        _splitState.value = null
        _lastWin.value = 0
        _doubledDown.value = false
        _activeHand.value = 0
        insuranceBet = 0
        _insuranceAvailable.value = false
        _gameState.value = GameState.PLAYING
        _message.value = "Líznout nebo Stát?"

        _playerCards.value = _playerCards.value + draw()
        _dealerCards.value = _dealerCards.value + draw()
        _playerCards.value = _playerCards.value + draw()
        _dealerCards.value = _dealerCards.value + draw()

        if (_dealerCards.value.first().rank == Rank.ACE) {
            _insuranceAvailable.value = true
            _message.value = "Pojistka? (${_currentBet.value / 2} Kč)"
        } else if (playerScore == 21) {
            viewModelScope.launch { runDealerTurn() }
        }
    }

    fun hit() {
        if (!isPlaying) return

        if (isSplit && _activeHand.value == 1) {
            _splitHand.value = _splitHand.value + draw()
            if (splitScore > 21) {
                endSplitRound()
            } else if (splitScore == 21) {
                viewModelScope.launch { runDealerTurn() }
            }
        } else {
            _playerCards.value = _playerCards.value + draw()
            if (playerScore > 21) {
                if (isSplit) {
                    _activeHand.value = 1
                    _message.value = "Líznout nebo Stát?"
                } else {
                    _gameState.value = GameState.PLAYER_BUST
                    _message.value = "Přehoz! ($playerScore)"
                    finishRound()
                }
            } else if (playerScore == 21) {
                viewModelScope.launch { runDealerTurn() }
            }
        }
    }

    fun stand() {
        if (!isPlaying) return
        haptic(VibrationEffect.EFFECT_CLICK)
        viewModelScope.launch { runDealerTurn() }
    }

    fun doubleDown() {
        if (!canDoubleDown) return
        haptic(VibrationEffect.EFFECT_HEAVY_CLICK)
        _balance.value -= _currentBet.value
        _currentBet.value *= 2
        _doubledDown.value = true
        saveBalance()
        _playerCards.value = _playerCards.value + draw()

        if (playerScore > 21) {
            _gameState.value = GameState.PLAYER_BUST
            _message.value = "Přehoz! ($playerScore)"
            finishRound()
        } else {
            viewModelScope.launch { runDealerTurn() }
        }
    }

    fun split() {
        if (!canSplit) return
        _balance.value -= _currentBet.value
        splitBet = _currentBet.value
        _insuranceAvailable.value = false
        saveBalance()

        val cards = _playerCards.value.toMutableList()
        val secondCard = cards.removeAt(1)
        _splitHand.value = listOf(secondCard)

        cards.add(draw())
        _playerCards.value = cards
        _splitHand.value = _splitHand.value + draw()
        _activeHand.value = 0
        _message.value = "Líznout nebo Stát?"
    }

    fun takeInsurance() {
        if (!_insuranceAvailable.value || _balance.value < _currentBet.value / 2) return
        insuranceBet = _currentBet.value / 2
        _balance.value -= insuranceBet
        _insuranceAvailable.value = false
        saveBalance()

        val dealerNatural = dealerScore == 21 && _dealerCards.value.size == 2
        if (dealerNatural) {
            _balance.value += insuranceBet * 3
            val playerNatural = playerScore == 21 && _playerCards.value.size == 2
            if (playerNatural) {
                _balance.value += _currentBet.value
                _gameState.value = GameState.TIE
                _message.value = "Remíza! ($dealerScore)"
            } else {
                _gameState.value = GameState.DEALER_WINS
                _message.value = "Dealer vyhrál ($dealerScore vs $playerScore). -${_currentBet.value} Kč"
            }
            saveBalance()
            finishRound()
        } else {
            _message.value = "Pojistka propadla"
            if (playerScore == 21) viewModelScope.launch { runDealerTurn() }
        }
    }

    fun declineInsurance() {
        _insuranceAvailable.value = false
        if (playerScore == 21) {
            viewModelScope.launch { runDealerTurn() }
        } else {
            _message.value = "Líznout nebo Stát?"
        }
    }

    fun newRound() {
        _currentBet.value = 0
        _playerCards.value = emptyList()
        _dealerCards.value = emptyList()
        _splitHand.value = emptyList()
        splitBet = 0
        _splitState.value = null
        _lastWin.value = 0
        _doubledDown.value = false
        _activeHand.value = 0
        insuranceBet = 0
        _insuranceAvailable.value = false
        _isDealerDrawing.value = false
        hadZeroBalance = false
        _gameState.value = GameState.BETTING
        _message.value = if (isBroke) "Nemáte žetony! Sledujte reklamu." else "Vsaďte žetony"
    }

    fun addReward(amount: Int) {
        _balance.value += amount
        _message.value = "+$amount Kč přidáno!"
        saveBalance()
    }

    fun applyDailyBonus() {
        _balance.value += 100
        statsManager.claimDailyBonus()
        saveBalance()
    }

    // MARK: – Dealer turn

    private suspend fun runDealerTurn() {
        if (_gameState.value != GameState.PLAYING) return

        if (isSplit && _activeHand.value == 0) {
            _activeHand.value = 1
            _message.value = "Líznout nebo Stát?"
            return
        }

        _isDealerDrawing.value = true
        _message.value = "Dealer dobírá…"

        while (dealerScore < 17) {
            delay(680)
            _dealerCards.value = _dealerCards.value + draw()
        }

        _isDealerDrawing.value = false

        if (isSplit) {
            resolveSplitGame()
        } else {
            resolveGame()
        }
        finishRound()
    }

    // MARK: – Vyhodnocení

    private fun resolveGame() {
        val naturalBlackjack = playerScore == 21 && _playerCards.value.size == 2
        val dealerNatural = dealerScore == 21 && _dealerCards.value.size == 2

        when {
            naturalBlackjack && !dealerNatural -> {
                val bonus = (_currentBet.value * 1.5).toInt()
                _lastWin.value = _currentBet.value + bonus
                _balance.value += _currentBet.value + _lastWin.value
                _gameState.value = GameState.BLACKJACK
                _message.value = "BLACKJACK! +${_lastWin.value} Kč"
            }
            dealerScore > 21 -> {
                _lastWin.value = _currentBet.value
                _balance.value += _currentBet.value * 2
                _gameState.value = GameState.PLAYER_WINS
                _message.value = "Dealer přehodil! +${_lastWin.value} Kč"
            }
            playerScore > dealerScore -> {
                _lastWin.value = _currentBet.value
                _balance.value += _currentBet.value * 2
                _gameState.value = GameState.PLAYER_WINS
                _message.value = "Vyhráváte! ($playerScore vs $dealerScore) +${_lastWin.value} Kč"
            }
            dealerScore > playerScore -> {
                _gameState.value = GameState.DEALER_WINS
                _message.value = "Dealer vyhrál ($dealerScore vs $playerScore). -${_currentBet.value} Kč"
            }
            else -> {
                _balance.value += _currentBet.value
                _gameState.value = GameState.TIE
                _message.value = "Remíza! ($playerScore)"
            }
        }
        saveBalance()
    }

    private fun resolveSplitGame() {
        val (mainSt, mainWin) = resolveHand(_playerCards.value, _currentBet.value)
        val (splitSt, splitWin) = resolveHand(_splitHand.value, splitBet)

        val totalReturn = mainWin + splitWin
        val totalBet = _currentBet.value + splitBet
        _balance.value += totalReturn
        _lastWin.value = maxOf(0, totalReturn - totalBet)

        _splitState.value = splitSt
        _gameState.value = mainSt

        val sym = { s: GameState ->
            when (s) {
                GameState.PLAYER_WINS, GameState.BLACKJACK -> "✓"
                GameState.TIE -> "="
                else -> "✗"
            }
        }
        val net = totalReturn - totalBet
        val netStr = when {
            net > 0 -> " · +$net Kč 🎉"
            net == 0 -> " · Remíza"
            else -> " · $net Kč"
        }
        _message.value = "Ruka 1: ${sym(mainSt)}  Ruka 2: ${sym(splitSt)}$netStr"
        saveBalance()
    }

    private fun endSplitRound() {
        if (playerScore <= 21) {
            viewModelScope.launch {
                _isDealerDrawing.value = true
                _message.value = "Dealer dobírá…"
                while (dealerScore < 17) {
                    delay(680)
                    _dealerCards.value = _dealerCards.value + draw()
                }
                _isDealerDrawing.value = false
                resolveSplitGame()
                finishRound()
            }
        } else {
            resolveSplitGame()
            finishRound()
        }
    }

    private fun resolveHand(cards: List<Card>, bet: Int): Pair<GameState, Int> {
        val score = cards.totalValue()
        val natural = score == 21 && cards.size == 2
        val dealerNatural = dealerScore == 21 && _dealerCards.value.size == 2

        return when {
            score > 21 -> GameState.PLAYER_BUST to 0
            natural && !dealerNatural -> {
                val b = (bet * 1.5).toInt()
                GameState.BLACKJACK to (bet + (bet + b))
            }
            dealerScore > 21 -> GameState.PLAYER_WINS to (bet * 2)
            score > dealerScore -> GameState.PLAYER_WINS to (bet * 2)
            dealerScore > score -> GameState.DEALER_WINS to 0
            else -> GameState.TIE to bet
        }
    }

    private fun finishRound() {
        _roundsPlayed.value++

        val net = when (_gameState.value) {
            GameState.PLAYER_WINS, GameState.BLACKJACK -> _lastWin.value
            GameState.TIE -> 0
            else -> -_currentBet.value
        }
        statsManager.record(_gameState.value, _currentBet.value, net)

        val insuranceWon = insuranceBet > 0 && dealerScore == 21 && _dealerCards.value.size == 2
        achievementManager.evaluate(
            state = _gameState.value, net = net, currentBet = _currentBet.value,
            playerCards = _playerCards.value, splitHand = _splitHand.value,
            insuranceWon = insuranceWon, balance = _balance.value,
            gamesPlayed = statsManager.gamesPlayed.value,
            currentStreak = statsManager.currentStreak.value,
            hadZeroBalance = hadZeroBalance
        )
        challengeManager.record(
            state = _gameState.value, bet = _currentBet.value,
            playerScore = playerScore, doubledDown = _doubledDown.value,
            currentStreak = statsManager.currentStreak.value
        )

        // Haptic
        when (_gameState.value) {
            GameState.BLACKJACK -> haptic(VibrationEffect.EFFECT_DOUBLE_CLICK)
            GameState.PLAYER_WINS -> haptic(VibrationEffect.EFFECT_CLICK)
            GameState.DEALER_WINS, GameState.PLAYER_BUST -> haptic(VibrationEffect.EFFECT_TICK)
            else -> {}
        }
    }

    private fun draw(): Card {
        if (deck.isEmpty()) deck = createShuffledDeck()
        return deck.removeAt(deck.lastIndex)
    }

    private fun saveBalance() {
        prefs.edit().putInt("balance", _balance.value).apply()
    }

    private fun haptic(effectId: Int) {
        vibrator?.vibrate(VibrationEffect.createPredefined(effectId))
    }
}
