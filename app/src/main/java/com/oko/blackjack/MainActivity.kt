package com.oko.blackjack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.oko.blackjack.manager.AudioManager
import com.oko.blackjack.ui.screen.*
import com.oko.blackjack.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private lateinit var audioManager: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        audioManager = AudioManager.getInstance(this)

        setContent {
            OkoBereApp(audioManager)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::audioManager.isInitialized) audioManager.handleForeground()
    }

    override fun onPause() {
        super.onPause()
        if (::audioManager.isInitialized) audioManager.handleBackground()
    }
}

@Composable
fun OkoBereApp(audioManager: AudioManager) {
    val navController = rememberNavController()
    val isMusicEnabled by audioManager.isMusicEnabled.collectAsState()

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MenuScreen(
                onPlay = { navController.navigate("game") },
                onToggleMusic = { audioManager.toggleMusic() },
                isMusicEnabled = isMusicEnabled
            )
        }
        composable("game") {
            val vm: GameViewModel = viewModel()
            GameScreen(
                vm = vm,
                onNavigateStats = { navController.navigate("stats") },
                onNavigateChallenges = { navController.navigate("challenges") },
                onNavigateSpin = { navController.navigate("spin") },
                onToggleMusic = { audioManager.toggleMusic() },
                isMusicEnabled = isMusicEnabled
            )
        }
        composable("stats") {
            val vm: GameViewModel = viewModel()
            StatsScreen(
                statsManager = vm.statsManager,
                achievementManager = vm.achievementManager,
                onBack = { navController.popBackStack() }
            )
        }
        composable("challenges") {
            val vm: GameViewModel = viewModel()
            ChallengeScreen(
                challengeManager = vm.challengeManager,
                onBack = { navController.popBackStack() }
            )
        }
        composable("spin") {
            val vm: GameViewModel = viewModel()
            SpinWheelScreen(
                onBack = { navController.popBackStack() },
                onReward = { amount -> vm.addReward(amount) }
            )
        }
    }
}
