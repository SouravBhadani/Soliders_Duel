package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.game.AppDestination
import com.example.game.GameViewModel
import com.example.ui.AdaptiveAdBanner
import com.example.ui.GameScreen
import com.example.ui.HowToPlayScreen
import com.example.ui.MenuScreen
import com.example.ui.StatsScreen
import com.example.ui.theme.SoldiersDuelTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val mobileAdsInitialized = mutableStateOf(false)
  private val viewModel: GameViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    lifecycleScope.launch(Dispatchers.IO) {
      MobileAds.initialize(this@MainActivity) {
        runOnUiThread { mobileAdsInitialized.value = true }
      }
    }
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    setContent {
      SoldiersDuelTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val adsReady = mobileAdsInitialized.value
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
          viewModel.toast.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
          }
        }

        BackHandler(enabled = uiState.destination != AppDestination.MENU) {
          when (uiState.destination) {
            AppDestination.GAME -> viewModel.leaveGame()
            AppDestination.HOW_TO_PLAY -> viewModel.closeHowToPlay()
            AppDestination.STATS -> viewModel.closeStats()
            AppDestination.MENU -> Unit
          }
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
          Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              Crossfade(targetState = uiState.destination, label = "screenNav") { dest ->
                when (dest) {
                  AppDestination.MENU ->
                    MenuScreen(
                      settings = uiState.settings,
                      stats = uiState.stats,
                      testResults = uiState.testResults,
                      isRunningTests = uiState.isRunningTests,
                      onUpdateSettings = viewModel::updateSettings,
                      onStartGame = viewModel::startGame,
                      onOpenHowToPlay = viewModel::openHowToPlay,
                      onOpenStats = viewModel::openStats,
                      onRunSelfTests = viewModel::runSelfTests,
                    )
                  AppDestination.GAME -> {
                    val match = uiState.match
                    if (match != null) {
                      GameScreen(
                        settings = uiState.settings,
                        match = match,
                        onPointTap = viewModel::onPointTapped,
                        onNewGame = viewModel::leaveGame,
                        onRestart = viewModel::restartGame,
                        onTogglePause = viewModel::togglePause,
                        onToggleSound = viewModel::toggleSound,
                        onUndo = viewModel::undo,
                        onToggleHints = viewModel::toggleHints,
                        onExit = viewModel::leaveGame,
                      )
                    }
                  }
                  AppDestination.HOW_TO_PLAY ->
                    HowToPlayScreen(onBack = viewModel::closeHowToPlay)
                  AppDestination.STATS ->
                    StatsScreen(
                      stats = uiState.stats,
                      settings = uiState.settings,
                      onResetStats = viewModel::resetStats,
                      onBack = viewModel::closeStats,
                    )
                }
              }
            }

            if (uiState.destination == AppDestination.GAME && adsReady) {
              AdaptiveAdBanner(adUnitId = BuildConfig.ADMOB_BANNER_AD_UNIT_ID)
            }
          }
        }
      }
    }
  }
}
