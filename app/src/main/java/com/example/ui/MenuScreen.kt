package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameSettings
import com.example.game.GameStats
import com.example.game.SelfTestResult
import com.example.ui.theme.DeepSkyNavy
import com.example.ui.theme.RoseOutline
import com.example.ui.theme.SilkBackdropBrush
import com.example.ui.theme.SilkPinkContainer
import com.example.ui.theme.SilkSurfaceVariant
import com.example.ui.theme.SkyOutline

@Composable
fun MenuScreen(
  settings: GameSettings,
  stats: GameStats,
  testResults: List<SelfTestResult>?,
  isRunningTests: Boolean,
  onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
  onStartGame: () -> Unit,
  onOpenHowToPlay: () -> Unit,
  onOpenStats: () -> Unit,
  onRunSelfTests: () -> Unit,
  onBack: () -> Unit,
) {
  val scrollState = rememberScrollState()
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(SilkBackdropBrush),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp)
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home", tint = DeepSkyNavy)
        }
        Text("Choose Your Challenge", style = MaterialTheme.typography.titleLarge, color = DeepSkyNavy, fontWeight = FontWeight.ExtraBold)
      }

      // Match setup is a dedicated screen; all existing match options and rules remain unchanged.
      Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, SkyOutline),
        shadowElevation = 2.dp,
      ) {
        Text(
          text = "ADVENTURE · TACTICS · STRATEGY",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF54705A),
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Soldiers Duel",
        style = MaterialTheme.typography.displaySmall,
        color = DeepSkyNavy,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Explore the board · Plan your move · Capture to win",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Section 1: New Match Setup Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SkyOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Choose Your Challenge",
              style = MaterialTheme.typography.headlineSmall,
              color = DeepSkyNavy,
            )
            Text(
              text = "Pick your side, set the board and jump into the duel.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Mode Segmented Pill Track
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(SilkSurfaceVariant)
                .border(1.dp, SkyOutline, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SegmentedChipButton(
              text = "2 Players",
              selected = settings.mode == GameMode.PVP,
              onClick = { onUpdateSettings { it.copy(mode = GameMode.PVP) } },
              modifier = Modifier.weight(1f),
              testTag = "mode_pvp_card",
            )
            SegmentedChipButton(
              text = "Play vs AI",
              selected = settings.mode == GameMode.AI,
              onClick = { onUpdateSettings { it.copy(mode = GameMode.AI) } },
              modifier = Modifier.weight(1f),
              testTag = "mode_ai_card",
            )
          }

          // AI Level & Side + Quick Sound Toggle
          AnimatedVisibility(visible = settings.mode == GameMode.AI) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Level:",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(CircleShape)
                      .background(SilkSurfaceVariant)
                      .border(1.dp, SkyOutline, CircleShape)
                      .padding(4.dp),
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  SegmentedChipButton(
                    text = "Easy",
                    selected = settings.difficulty == Difficulty.EASY,
                    onClick = { onUpdateSettings { it.copy(difficulty = Difficulty.EASY) } },
                    modifier = Modifier.weight(1f),
                    testTag = "diff_easy_chip",
                  )
                  SegmentedChipButton(
                    text = "Medium",
                    selected = settings.difficulty == Difficulty.MEDIUM,
                    onClick = { onUpdateSettings { it.copy(difficulty = Difficulty.MEDIUM) } },
                    modifier = Modifier.weight(1f),
                    testTag = "diff_medium_chip",
                  )
                  SegmentedChipButton(
                    text = "High",
                    selected = settings.difficulty == Difficulty.HIGH,
                    onClick = { onUpdateSettings { it.copy(difficulty = Difficulty.HIGH) } },
                    modifier = Modifier.weight(1f),
                    testTag = "diff_high_chip",
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Side:",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(CircleShape)
                      .background(SilkSurfaceVariant)
                      .border(1.dp, SkyOutline, CircleShape)
                      .padding(4.dp),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  SegmentedChipButton(
                    text = "Player 1 (1st)",
                    selected = settings.humanSide == 0,
                    onClick = { onUpdateSettings { it.copy(humanSide = 0) } },
                    modifier = Modifier.weight(1f),
                    testTag = "side_0_chip",
                  )
                  SegmentedChipButton(
                    text = "Player 2 (2nd)",
                    selected = settings.humanSide == 1,
                    onClick = { onUpdateSettings { it.copy(humanSide = 1) } },
                    modifier = Modifier.weight(1f),
                    testTag = "side_1_chip",
                  )
                }
                Surface(
                  modifier =
                    Modifier
                      .heightIn(min = 44.dp)
                      .clip(CircleShape)
                      .clickable { onUpdateSettings { it.copy(soundEnabled = !it.soundEnabled) } },
                  shape = CircleShape,
                  color = if (settings.soundEnabled) SilkPinkContainer else SilkSurfaceVariant,
                  border = BorderStroke(1.dp, if (settings.soundEnabled) RoseOutline else SkyOutline),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Icon(
                      imageVector =
                        if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                        else Icons.AutoMirrored.Filled.VolumeOff,
                      contentDescription = "Toggle sound",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = if (settings.soundEnabled) "ON" else "OFF",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }

          // Board Variant Cards
          Text(
            text = "Board Variant",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ChoiceCard(
              title = "5 × 5 Classic",
              subtitle = "12 goti · 180 max",
              icon = Icons.Filled.GridOn,
              selected = settings.size == 5,
              onClick = { onUpdateSettings { it.copy(size = 5) } },
              modifier = Modifier.weight(1f),
              testTag = "size_5_card",
            )
            ChoiceCard(
              title = "9 × 9 Grand",
              subtitle = "36 goti · 400 max",
              icon = Icons.Filled.GridOn,
              selected = settings.size == 9,
              onClick = { onUpdateSettings { it.copy(size = 9) } },
              modifier = Modifier.weight(1f),
              testTag = "size_9_card",
            )
          }

          // Player Name Pills with Colored Goti Dots
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = settings.player0Name,
              onValueChange = { value ->
                onUpdateSettings { it.copy(player0Name = value.take(14)) }
              },
              label = { Text("Player 1 Name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
              leadingIcon = { GotiGemDot(color = settings.color0, size = 14.dp) },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = Color(0xFFEF762E),
                  unfocusedBorderColor = SkyOutline,
                  focusedContainerColor = Color.White,
                  unfocusedContainerColor = Color.White,
                ),
              modifier = Modifier.weight(1f).testTag("player0_name_input"),
            )
            if (settings.mode == GameMode.PVP) {
              OutlinedTextField(
                value = settings.player1Name,
                onValueChange = { value ->
                  onUpdateSettings { it.copy(player1Name = value.take(14)) }
                },
                label = { Text("Player 2 Name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { GotiGemDot(color = settings.color1, size = 14.dp) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFEF762E),
                    unfocusedBorderColor = SkyOutline,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                  ),
                modifier = Modifier.weight(1f).testTag("player1_name_input"),
              )
            }
          }

          // Primary CTA + View Stats Button
          GradientPlayButton(
            text = "Start Game",
            icon = Icons.Filled.PlayArrow,
            onClick = onStartGame,
            testTag = "play_button",
          )

          val matchWord = if (stats.totalGames == 1) "Match" else "Matches"
          PastelActionButton(
            text = "View Stats",
            icon = Icons.Filled.BarChart,
            onClick = onOpenStats,
            trailingBadge = "${stats.totalGames} $matchWord · ${stats.currentStreak} Streak",
            testTag = "stats_button",
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Spacer(modifier = Modifier.height(12.dp))

      PastelActionButton(
        text = "How to Play",
        icon = Icons.AutoMirrored.Filled.HelpOutline,
        onClick = onOpenHowToPlay,
        testTag = "how_to_play_button",
      )

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
