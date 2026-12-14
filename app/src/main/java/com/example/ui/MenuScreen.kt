package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.game.SelfTestResult

@Composable
fun MenuScreen(
  settings: GameSettings,
  testResults: List<SelfTestResult>?,
  isRunningTests: Boolean,
  onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
  onStartGame: () -> Unit,
  onOpenHowToPlay: () -> Unit,
  onRunSelfTests: () -> Unit,
) {
  val scrollState = rememberScrollState()
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFFF3ECE0),
              MaterialTheme.colorScheme.background,
              MaterialTheme.colorScheme.background,
            )
          )
        ),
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
      // Light Luxury Hero Showcase Card
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
              Brush.verticalGradient(
                listOf(
                  Color(0xFFFFFFFF),
                  Color(0xFFF7F1E5),
                )
              )
            )
            .border(1.2.dp, Color(0xFFDFD3BE), RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 20.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
          ) {
            Text(
              text = "HERITAGE STRATEGY",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "12 Soldiers Duel",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Capture by jumping · Outsmart your rival",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(16.dp))

          PreviewBoardCanvas(
            theme = settings.theme,
            color0 = settings.color0,
            color1 = settings.color1,
            modifier = Modifier.fillMaxWidth(0.56f).widthIn(max = 206.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      GradientPlayButton(
        text = "Play Game",
        icon = Icons.Filled.PlayArrow,
        onClick = onStartGame,
        testTag = "play_button",
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Match Setup Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Board Size Choice Cards
          Text(
            text = "Board Size",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ChoiceCard(
              title = "5 × 5 Classic",
              subtitle = "12 goti each",
              icon = Icons.Filled.GridOn,
              selected = settings.size == 5,
              onClick = { onUpdateSettings { it.copy(size = 5) } },
              modifier = Modifier.weight(1f),
              testTag = "size_5_card",
            )
            ChoiceCard(
              title = "9 × 9 Grand",
              subtitle = "36 goti each",
              icon = Icons.Filled.GridOn,
              selected = settings.size == 9,
              onClick = { onUpdateSettings { it.copy(size = 9) } },
              modifier = Modifier.weight(1f),
              testTag = "size_9_card",
            )
          }

          // Game Mode Choice Cards
          Text(
            text = "Game Mode",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ChoiceCard(
              title = "Vs Computer",
              subtitle = "Smart AI",
              icon = Icons.Filled.SmartToy,
              selected = settings.mode == GameMode.AI,
              onClick = { onUpdateSettings { it.copy(mode = GameMode.AI) } },
              modifier = Modifier.weight(1f),
              testTag = "mode_ai_card",
            )
            ChoiceCard(
              title = "Pass & Play",
              subtitle = "2 Players",
              icon = Icons.Filled.Group,
              selected = settings.mode == GameMode.PVP,
              onClick = { onUpdateSettings { it.copy(mode = GameMode.PVP) } },
              modifier = Modifier.weight(1f),
              testTag = "mode_pvp_card",
            )
          }

          // AI Options
          AnimatedVisibility(visible = settings.mode == GameMode.AI) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Your Side",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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

              Text(
                text = "Computer Level",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                  text = "High AI",
                  selected = settings.difficulty == Difficulty.HIGH,
                  onClick = { onUpdateSettings { it.copy(difficulty = Difficulty.HIGH) } },
                  modifier = Modifier.weight(1f),
                  testTag = "diff_high_chip",
                )
              }
            }
          }

          // Player Names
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
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).testTag("player0_name_input"),
            )
            if (settings.mode == GameMode.PVP) {
              OutlinedTextField(
                value = settings.player1Name,
                onValueChange = { value ->
                  onUpdateSettings { it.copy(player1Name = value.take(14)) }
                },
                label = { Text("Player 2 Name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("player1_name_input"),
              )
            }
          }

          // Visual Gem Color Pickers
          GotiGemPickerRow(
            label = "Player 1 Goti Colour",
            selected = settings.color0,
            blocked = settings.color1,
            onSelect = { c -> onUpdateSettings { it.copy(color0Index = c.ordinal) } },
            testTagPrefix = "p1_color",
          )
          GotiGemPickerRow(
            label = "Player 2 Goti Colour",
            selected = settings.color1,
            blocked = settings.color0,
            onSelect = { c -> onUpdateSettings { it.copy(color1Index = c.ordinal) } },
            testTagPrefix = "p2_color",
          )

          // Visual Board Theme Carousel
          Text(
            text = "Board Style",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
          ) {
            items(BoardTheme.entries) { theme ->
              BoardThemeCard(
                theme = theme,
                selected = settings.theme == theme,
                onClick = { onUpdateSettings { it.copy(theme = theme) } },
              )
            }
          }

          // 2x2 Preference Toggles
          Text(
            text = "Preferences",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PreferenceToggleTile(
                label = "Sound",
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                checked = settings.soundEnabled,
                onToggle = { onUpdateSettings { it.copy(soundEnabled = !it.soundEnabled) } },
                modifier = Modifier.weight(1f),
                testTag = "sound_switch",
              )
              PreferenceToggleTile(
                label = "Animations",
                icon = Icons.Filled.AutoAwesome,
                checked = settings.animationsEnabled,
                onToggle = { onUpdateSettings { it.copy(animationsEnabled = !it.animationsEnabled) } },
                modifier = Modifier.weight(1f),
                testTag = "animations_switch",
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PreferenceToggleTile(
                label = "Allow Undo",
                icon = Icons.AutoMirrored.Filled.Undo,
                checked = settings.undoEnabled,
                onToggle = { onUpdateSettings { it.copy(undoEnabled = !it.undoEnabled) } },
                modifier = Modifier.weight(1f),
                testTag = "undo_switch",
              )
              PreferenceToggleTile(
                label = "Move Hints",
                icon = Icons.Filled.Lightbulb,
                checked = settings.hintsEnabled,
                onToggle = { onUpdateSettings { it.copy(hintsEnabled = !it.hintsEnabled) } },
                modifier = Modifier.weight(1f),
                testTag = "hints_switch",
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Secondary Actions
      OutlinedButton(
        onClick = onOpenHowToPlay,
        shape = CircleShape,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("how_to_play_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("How to Play", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
