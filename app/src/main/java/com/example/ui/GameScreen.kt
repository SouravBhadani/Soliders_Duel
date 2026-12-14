package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.DeepSkyNavy
import com.example.ui.theme.RoseOutline
import com.example.ui.theme.SilkBackdropBrush
import com.example.ui.theme.SilkPastelWashBrush
import com.example.ui.theme.SilkSkyAccentBrush
import com.example.ui.theme.SkyOutline
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

@Composable
fun GameScreen(
  settings: GameSettings,
  match: MatchState,
  onPointTap: (Int) -> Unit,
  onNewGame: () -> Unit,
  onRestart: () -> Unit,
  onTogglePause: () -> Unit,
  onToggleSound: () -> Unit,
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
        .background(SilkBackdropBrush),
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
      // Top HUD Bar: Exit, Glowing Turn Banner, Sound Toggle + Pause
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.92f),
          border = BorderStroke(1.dp, SkyOutline),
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
        }

        Box(
          modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.8.dp, activeColor.main.copy(alpha = 0.9f)),
            shadowElevation = 3.dp,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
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
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = CircleShape,
            color =
              if (settings.soundEnabled) Color.White.copy(alpha = 0.92f)
              else Color(0xFFFDF2F7),
            border =
              BorderStroke(
                1.dp,
                if (settings.soundEnabled) SkyOutline else RoseOutline,
              ),
          ) {
            IconButton(
              onClick = onToggleSound,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("game_sound_button"),
            ) {
              Icon(
                imageVector =
                  if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                  else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription =
                  if (settings.soundEnabled) "Mute sound effects" else "Unmute sound effects",
                tint =
                  if (settings.soundEnabled) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SkyOutline),
          ) {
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
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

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

      Spacer(modifier = Modifier.height(10.dp))

      // White Silk & Sky Board Card (matches Game_View reference)
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SkyOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Left-accented Status Bar
          val accentBarColor =
            if (match.game.cont >= 0) Color(0xFFD9468F) else Color(0xFF3B82F6)
          val statusBgBrush =
            if (match.game.cont >= 0) {
              Brush.horizontalGradient(listOf(Color(0xFFEEF2FF), Color(0xFFFCE7F3)))
            } else {
              Brush.horizontalGradient(listOf(Color(0xFFF1F6FE), Color(0xFFFDF2F7)))
            }
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(14.dp))
                .background(statusBgBrush)
                .border(1.dp, SkyOutline, RoundedCornerShape(14.dp)),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier
                  .width(4.5.dp)
                  .fillMaxHeight()
                  .background(accentBarColor),
            )
            Text(
              text = hintText.ifEmpty { if (match.paused) "Game paused" else "Match finished" },
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = if (match.game.cont >= 0) FontWeight.Bold else FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }

          // Icy-Blue Inner Board Frame + Overlays
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                  Brush.verticalGradient(listOf(Color(0xFFF6FAFF), Color(0xFFECF4FD)))
                )
                .border(1.dp, Color(0xFFDCE7F5), RoundedCornerShape(22.dp))
                .padding(6.dp),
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
                shape = RoundedCornerShape(20.dp),
                color = Color(0xEEF8FAFF),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(24.dp),
                  verticalArrangement = Arrangement.Center,
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Game Paused",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepSkyNavy,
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
              MatchResultOverlay(
                winner = res.winner,
                headline = headline,
                reason = reason,
                animationsEnabled = settings.animationsEnabled,
                onRestart = onRestart,
                modifier = Modifier.matchParentSize(),
              )
            }
          }

          // Pill Action Dock (matches Game_View reference two-row pill buttons)
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (settings.undoEnabled) {
                DockPillButton(
                  label = "Undo",
                  icon = Icons.AutoMirrored.Filled.Undo,
                  enabled = match.canUndo,
                  highlighted = false,
                  primaryGradient = false,
                  onClick = onUndo,
                  modifier = Modifier.weight(1f),
                  testTag = "undo_button",
                )
              }
              DockPillButton(
                label = "Restart",
                icon = Icons.Filled.Refresh,
                enabled = true,
                highlighted = false,
                primaryGradient = false,
                onClick = onRestart,
                modifier = Modifier.weight(1f),
                testTag = "restart_button",
              )
              DockPillButton(
                label = "Menu",
                icon = Icons.Filled.Home,
                enabled = true,
                highlighted = false,
                primaryGradient = true,
                onClick = onNewGame,
                modifier = Modifier.weight(1f),
                testTag = "new_game_button",
              )
            }
            DockPillButton(
              label = if (settings.hintsEnabled) "Hints On" else "Hints Off",
              icon = Icons.Filled.Lightbulb,
              enabled = true,
              highlighted = settings.hintsEnabled,
              primaryGradient = false,
              onClick = onToggleHints,
              modifier = Modifier.fillMaxWidth(),
              testTag = "hints_button",
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Live Match Stats Strip
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SkyOutline),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatPill(label = "Moves", value = match.game.moves.toString(), valueColor = Color(0xFF3B78D8))
          StatPill(label = "Captured", value = match.game.captures.toString(), valueColor = Color(0xFFCF407C))
          StatPill(label = "Time", value = "$mm:$ss", valueColor = Color(0xFF3B78D8))
          StatPill(label = "Point", value = selectedCoord, valueColor = Color(0xFFCF407C))
        }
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
      targetValue = if (isActive) Color(0xFF3B82F6) else SkyOutline,
      label = "duelBorder",
    )

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color.Transparent,
    border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
    shadowElevation = if (isActive) 3.dp else 1.dp,
  ) {
    Row(
      modifier =
        Modifier
          .background(
            if (isActive) Brush.linearGradient(listOf(Color(0xFFEFF6FF), Color(0xFFFDF2F8)))
            else Brush.linearGradient(listOf(Color.White, Color.White))
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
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
private fun StatPill(label: String, value: String, valueColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = valueColor,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DockPillButton(
  label: String,
  icon: ImageVector,
  enabled: Boolean,
  highlighted: Boolean,
  primaryGradient: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val contentColor =
    when {
      !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
      primaryGradient -> Color.White
      else -> Color(0xFF1E293B)
    }
  val border =
    when {
      primaryGradient -> null
      highlighted -> BorderStroke(1.2.dp, RoseOutline)
      else -> BorderStroke(1.2.dp, SkyOutline)
    }

  Surface(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(CircleShape)
        .clickable(enabled = enabled, onClick = onClick)
        .testTag(testTag),
    shape = CircleShape,
    color = Color.Transparent,
    border = border,
    shadowElevation = if (primaryGradient && enabled) 3.dp else 0.dp,
  ) {
    Row(
      modifier =
        Modifier
          .then(
            when {
              !enabled -> Modifier.background(Color(0xFFF8FAFC))
              primaryGradient -> Modifier.background(SilkSkyAccentBrush)
              highlighted -> Modifier.background(SilkPastelWashBrush)
              else -> Modifier.background(Color.White)
            }
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private data class ConfettiParticle(
  val angleRad: Float,
  val speedFactor: Float,
  val sizeDp: Float,
  val spinDegrees: Float,
  val shapeType: Int,
  val color: Color,
)

private val ConfettiPalette =
  listOf(
    Color(0xFFEC4899),
    Color(0xFF3B82F6),
    Color(0xFFF59E0B),
    Color(0xFF10B981),
    Color(0xFF8B5CF6),
    Color(0xFFF472B6),
    Color(0xFF60A5FA),
  )

@Composable
private fun MatchResultOverlay(
  winner: Int,
  headline: String,
  reason: String,
  animationsEnabled: Boolean,
  onRestart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isWin = winner >= 0
  val revealScale = remember(winner, headline) { Animatable(if (animationsEnabled) 0.85f else 1f) }
  val revealAlpha = remember(winner, headline) { Animatable(if (animationsEnabled) 0f else 1f) }
  val confettiProgress = remember(winner, headline) { Animatable(0f) }

  val particles =
    remember(winner) {
      val rng = Random(1207 + winner)
      List(38) { idx ->
        val angle = (idx / 38f) * (2f * Math.PI.toFloat()) + (rng.nextFloat() - 0.5f) * 0.25f
        ConfettiParticle(
          angleRad = angle,
          speedFactor = 0.26f + rng.nextFloat() * 0.34f,
          sizeDp = 5f + rng.nextFloat() * 5f,
          spinDegrees = (rng.nextFloat() - 0.5f) * 540f,
          shapeType = idx % 3,
          color = ConfettiPalette[idx % ConfettiPalette.size],
        )
      }
    }

  LaunchedEffect(winner, headline, animationsEnabled) {
    if (!animationsEnabled) {
      revealScale.snapTo(1f)
      revealAlpha.snapTo(1f)
      confettiProgress.snapTo(0f)
      return@LaunchedEffect
    }
    launch { revealAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220)) }
    launch {
      revealScale.animateTo(
        targetValue = 1f,
        animationSpec =
          spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
      )
    }
    if (isWin) {
      confettiProgress.snapTo(0f)
      confettiProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
      )
    }
  }

  Surface(
    modifier = modifier.graphicsLayer { alpha = revealAlpha.value },
    shape = RoundedCornerShape(20.dp),
    color = Color(0xF0F8FAFF),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (isWin && animationsEnabled && confettiProgress.value > 0f && confettiProgress.value < 1f) {
        val t = confettiProgress.value
        val easeOut = 1f - (1f - t) * (1f - t) * (1f - t)
        val fade = if (t < 0.7f) 1f else ((1f - t) / 0.3f).coerceIn(0f, 1f)
        Canvas(modifier = Modifier.matchParentSize()) {
          val originX = size.width * 0.5f
          val originY = size.height * 0.34f
          val minDim = size.minDimension
          particles.forEach { p ->
            val travel = minDim * p.speedFactor * easeOut
            val px = originX + cos(p.angleRad) * travel
            val py = originY + sin(p.angleRad) * travel + (size.height * 0.36f * t * t)
            val s = p.sizeDp.dp.toPx()
            val c = p.color.copy(alpha = fade * 0.92f)
            rotate(degrees = p.spinDegrees * t, pivot = Offset(px, py)) {
              when (p.shapeType) {
                0 -> drawCircle(color = c, radius = s * 0.45f, center = Offset(px, py))
                1 ->
                  drawRoundRect(
                    color = c,
                    topLeft = Offset(px - s * 0.65f, py - s * 0.3f),
                    size = Size(s * 1.3f, s * 0.6f),
                    cornerRadius = CornerRadius(2f, 2f),
                  )
                else ->
                  drawRect(
                    color = c,
                    topLeft = Offset(px - s * 0.42f, py - s * 0.42f),
                    size = Size(s * 0.84f, s * 0.84f),
                  )
              }
            }
          }
        }
      }

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer {
              scaleX = revealScale.value
              scaleY = revealScale.value
            },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier
              .size(58.dp)
              .clip(CircleShape)
              .background(SilkSkyAccentBrush),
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
          color = DeepSkyNavy,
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
