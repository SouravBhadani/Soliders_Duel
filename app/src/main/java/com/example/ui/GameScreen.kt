package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.GameMode
import com.example.game.GameSettings
import com.example.game.GotiColor
import com.example.game.MatchState

@Composable
fun GameScreen(
  settings: GameSettings,
  match: MatchState,
  onPointTap: (Int) -> Unit,
  onNewGame: () -> Unit,
  onRestart: () -> Unit,
  onTogglePause: () -> Unit,
  onUndo: () -> Unit,
  onToggleHints: () -> Unit,
  onExit: () -> Unit,
) {
  val scrollState = rememberScrollState()
  val isHumanTurn = settings.mode == GameMode.PVP || match.game.turn == settings.humanSide
  val hintText =
    when {
      match.isOver || match.paused -> ""
      !isHumanTurn || match.isAiThinking -> "Computer is thinking…"
      match.game.cont >= 0 -> "Chain jump! Keep jumping with the same goti"
      match.selected != null ->
        if (settings.hintsEnabled) "Tap a glowing green dot to move or capture"
        else "Tap a connected point to move or jump"
      else -> "Tap one of your goti to begin your move"
    }

  val count0 = match.game.board.count { it == 0 }
  val count1 = match.game.board.count { it == 1 }
  val mm = (match.elapsedSeconds / 60).toString().padStart(2, '0')
  val ss = (match.elapsedSeconds % 60).toString().padStart(2, '0')
  val selectedCoord =
    match.selected?.let { idx -> "${idx / match.game.size + 1},${idx % match.game.size + 1}" }
      ?: "—"

  val activeColor =
    when {
      match.result?.winner == 0 -> settings.color0
      match.result?.winner == 1 -> settings.color1
      match.game.turn == 0 -> settings.color0
      else -> settings.color1
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFFF2EBE0),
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
          .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top HUD Bar: Exit, Glowing Turn Banner, Pause
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onExit,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("exit_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to menu",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.8.dp, activeColor.main.copy(alpha = 0.85f)),
          shadowElevation = 4.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (match.result?.winner != -1) {
              GotiGemDot(color = activeColor, size = 18.dp)
            }
            val bannerText =
              when (val res = match.result) {
                null -> "${settings.displayName(match.game.turn)}'s Turn"
                else ->
                  if (res.winner < 0) "Draw"
                  else "${settings.displayName(res.winner)} Wins!"
              }
            Text(
              text = bannerText,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        IconButton(
          onClick = onTogglePause,
          enabled = !match.isOver,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("pause_button"),
        ) {
          Icon(
            imageVector = if (match.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescription = if (match.paused) "Resume" else "Pause",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Side-by-side Player Duel Score Cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PlayerDuelCard(
          name = settings.displayName(0),
          count = count0,
          color = settings.color0,
          isActive = !match.isOver && match.game.turn == 0,
          modifier = Modifier.weight(1f),
        )
        PlayerDuelCard(
          name = settings.displayName(1),
          count = count1,
          color = settings.color1,
          isActive = !match.isOver && match.game.turn == 1,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Contextual Move Hint Pill
      Surface(
        shape = CircleShape,
        color =
          if (match.game.cont >= 0) MaterialTheme.colorScheme.secondaryContainer
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
        border =
          if (match.game.cont >= 0) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
          else null,
      ) {
        Text(
          text = hintText.ifEmpty { if (match.paused) "Game paused" else "Match finished" },
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = if (match.game.cont >= 0) FontWeight.Bold else FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Interactive Board + Overlays
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = Color(0xFF4B2D14).copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center,
      ) {
        GameBoardCanvas(
          match = match,
          theme = settings.theme,
          color0 = settings.color0,
          color1 = settings.color1,
          animationsEnabled = settings.animationsEnabled,
          hintsEnabled = settings.hintsEnabled,
          onPointTap = onPointTap,
        )

        if (match.paused && !match.isOver) {
          Surface(
            modifier = Modifier.matchParentSize(),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xE8FAF7F0),
          ) {
            Column(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "Game Paused",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(16.dp))
              GradientPlayButton(
                text = "Resume Match",
                icon = Icons.Filled.PlayArrow,
                onClick = onTogglePause,
                modifier = Modifier.widthIn(max = 220.dp),
                testTag = "resume_overlay_button",
              )
            }
          }
        }

        val res = match.result
        if (res != null) {
          val reason =
            when {
              res.winner < 0 -> "Draw: move limit reached"
              match.game.board.any { it == 1 - res.winner } -> "Opponent has no legal move"
              else -> "All opponent goti captured"
            }
          val headline =
            if (res.winner < 0) "Match Draw" else "${settings.displayName(res.winner)} Wins!"
          Surface(
            modifier = Modifier.matchParentSize(),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xEEFAF7F0),
          ) {
            Column(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.verticalGradient(listOf(Color(0xFFB58E2E), Color(0xFF8C691B)))
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(30.dp),
                )
              }
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = headline,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = reason,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(18.dp))
              GradientPlayButton(
                text = "Play Again",
                icon = Icons.Filled.Refresh,
                onClick = onRestart,
                modifier = Modifier.widthIn(max = 220.dp),
                testTag = "play_again_button",
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Live Match Stats Strip
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatPill(label = "Moves", value = match.game.moves.toString())
          StatPill(label = "Captured", value = match.game.captures.toString())
          StatPill(label = "Time", value = "$mm:$ss")
          StatPill(label = "Point", value = selectedCoord)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Sleek Bottom Action Dock
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (settings.undoEnabled) {
          DockActionButton(
            label = "Undo",
            icon = Icons.AutoMirrored.Filled.Undo,
            enabled = match.canUndo,
            highlighted = false,
            onClick = onUndo,
            modifier = Modifier.weight(1f),
            testTag = "undo_button",
          )
        }
        DockActionButton(
          label = if (settings.hintsEnabled) "Hints On" else "Hints Off",
          icon = Icons.Filled.Lightbulb,
          enabled = true,
          highlighted = settings.hintsEnabled,
          onClick = onToggleHints,
          modifier = Modifier.weight(1f),
          testTag = "hints_button",
        )
        DockActionButton(
          label = "Restart",
          icon = Icons.Filled.Refresh,
          enabled = true,
          highlighted = false,
          onClick = onRestart,
          modifier = Modifier.weight(1f),
          testTag = "restart_button",
        )
        DockActionButton(
          label = "Menu",
          icon = Icons.Filled.Home,
          enabled = true,
          highlighted = false,
          onClick = onNewGame,
          modifier = Modifier.weight(1f),
          testTag = "new_game_button",
        )
      }

      Spacer(modifier = Modifier.height(22.dp))
    }
  }
}

@Composable
private fun PlayerDuelCard(
  name: String,
  count: Int,
  color: GotiColor,
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val borderColor by
    animateColorAsState(
      targetValue = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
      label = "duelBorder",
    )
  val bg by
    animateColorAsState(
      targetValue =
        if (isActive) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surface,
      label = "duelBg",
    )

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
    shadowElevation = if (isActive) 4.dp else 1.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      GotiGemDot(color = color, size = 24.dp, selected = isActive)
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isActive) "Active turn" else "Waiting",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun StatPill(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DockActionButton(
  label: String,
  icon: ImageVector,
  enabled: Boolean,
  highlighted: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val bg =
    when {
      !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
      highlighted -> MaterialTheme.colorScheme.secondaryContainer
      else -> MaterialTheme.colorScheme.surface
    }
  val contentColor =
    when {
      !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
      highlighted -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.onSurface
    }

  Surface(
    modifier =
      modifier
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border =
      BorderStroke(
        1.2.dp,
        if (highlighted) MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
      ),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
