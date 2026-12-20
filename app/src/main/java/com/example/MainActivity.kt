package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppDestination
import com.example.game.GameMode
import com.example.game.GameViewModel
import com.example.ui.AdMobBanner
import com.example.ui.GameScreen
import com.example.ui.HomeHubScreen
import com.example.ui.HowToPlayScreen
import com.example.ui.MenuScreen
import com.example.ui.ProfileScreen
import com.example.ui.StatsScreen
import com.example.ui.theme.SoldiersDuelTheme

class MainActivity : ComponentActivity() {
  private val viewModel: GameViewModel by viewModels()
  private lateinit var consentInformation: ConsentInformation
  private var adsInitialized = false
  private var canRequestAds by mutableStateOf(false)
  private var privacyOptionsRequired by mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    consentInformation = UserMessagingPlatform.getConsentInformation(this)
    requestAdConsent()
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    setContent {
      SoldiersDuelTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        var showMatchSetup by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(Unit) {
          viewModel.toast.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
          }
        }

        BackHandler(enabled = uiState.destination != AppDestination.MENU || showMatchSetup) {
          when {
            uiState.destination == AppDestination.MENU && showMatchSetup -> showMatchSetup = false
            uiState.destination == AppDestination.GAME -> viewModel.leaveGame()
            uiState.destination == AppDestination.PROFILE -> viewModel.closeProfile()
            uiState.destination == AppDestination.HOW_TO_PLAY -> viewModel.closeHowToPlay()
            uiState.destination == AppDestination.STATS -> viewModel.closeStats()
          }
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding()) {
              if ((uiState.destination == AppDestination.MENU && !showMatchSetup) ||
                uiState.destination == AppDestination.PROFILE
              ) {
                NavigationBar(containerColor = Color(0xFFFFFDF5)) {
                  NavigationBarItem(
                    selected = uiState.destination == AppDestination.MENU,
                    onClick = {
                      if (uiState.destination == AppDestination.PROFILE) viewModel.closeProfile()
                      showMatchSetup = false
                    },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = Color(0xFFEF762E),
                      selectedTextColor = Color(0xFF174C35),
                      indicatorColor = Color(0xFFFFE7D1),
                    ),
                  )
                  NavigationBarItem(
                    selected = uiState.destination == AppDestination.PROFILE,
                    onClick = viewModel::openProfile,
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = Color(0xFFEF762E),
                      selectedTextColor = Color(0xFF174C35),
                      indicatorColor = Color(0xFFFFE7D1),
                    ),
                  )
                }
              }
              AdMobBanner(canRequestAds = canRequestAds)
            }
          },
        ) { innerPadding ->
          Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
              verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
              androidx.compose.foundation.Image(
                painter = painterResource(id = com.example.R.drawable.soldiers_duel_brand),
                contentDescription = "Soldiers Duel",
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
              )
              Text(
                text = "SOLDIERS DUEL",
                modifier = Modifier.padding(start = 10.dp),
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF17213B),
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
              )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              Crossfade(targetState = uiState.destination to showMatchSetup, label = "screenNav") { (dest, setupOpen) ->
                when (dest) {
                  AppDestination.MENU -> {
                    if (setupOpen) {
                      MenuScreen(
                        settings = uiState.settings,
                        stats = uiState.stats,
                        testResults = uiState.testResults,
                        isRunningTests = uiState.isRunningTests,
                        onUpdateSettings = viewModel::updateSettings,
                        onStartGame = {
                          showMatchSetup = false
                          viewModel.startGame()
                        },
                        onOpenHowToPlay = viewModel::openHowToPlay,
                        onOpenStats = viewModel::openStats,
                        onRunSelfTests = viewModel::runSelfTests,
                        onBack = { showMatchSetup = false },
                      )
                    } else {
                      HomeHubScreen(
                        stats = uiState.stats,
                        onPlay = { showMatchSetup = true },
                        onChallenges = viewModel::openHowToPlay,
                        onRewards = viewModel::openStats,
                        onFriends = {
                          viewModel.updateSettings { it.copy(mode = GameMode.PVP) }
                          showMatchSetup = true
                        },
                        onProfile = viewModel::openProfile,
                      )
                    }
                  }
                  AppDestination.PROFILE ->
                    ProfileScreen(
                      settings = uiState.settings,
                      stats = uiState.stats,
                      onUpdateSettings = viewModel::updateSettings,
                      onOpenStats = viewModel::openStats,
                      onPrivacyChoices = ::showPrivacyChoices,
                      onOpenPrivacyPolicy = { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://soldiers-duel.games.skyr.space/privacy-policy.html"))) },
                      onOpenTerms = { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://soldiers-duel.games.skyr.space/terms.html"))) },
                      showPrivacyChoices = privacyOptionsRequired,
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
          }
        }
      }
    }
  }

  private fun requestAdConsent() {
    val parameters = ConsentRequestParameters.Builder().build()
    consentInformation.requestConsentInfoUpdate(
      this,
      parameters,
      {
        UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) {
          updateAdRequestPermission()
        }
      },
      {
        updateAdRequestPermission()
      },
    )
    updateAdRequestPermission()
  }

  private fun updateAdRequestPermission() {
    privacyOptionsRequired = consentInformation.privacyOptionsRequirementStatus ==
      ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    if (consentInformation.canRequestAds()) {
      canRequestAds = true
      if (!adsInitialized) {
        adsInitialized = true
        MobileAds.initialize(this)
      }
    } else {
      canRequestAds = false
    }
  }

  private fun showPrivacyChoices() {
    UserMessagingPlatform.showPrivacyOptionsForm(this) {
      updateAdRequestPermission()
    }
  }
}
