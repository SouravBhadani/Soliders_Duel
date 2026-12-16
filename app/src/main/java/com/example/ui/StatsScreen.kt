package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.game.GameMode
import com.example.game.GameSettings
import com.example.game.GameStats
import com.example.game.StatsTracker
import com.example.ui.theme.SilkBackdropBrush
import com.example.ui.theme.SilkSkyAccentBrush

private val SkyBlueAccent = Color(0xFF3B78D8)
private val RosePinkAccent = Color(0xFFCF407C)

@Composable
fun StatsScreen(
  stats: GameStats,
  settings: GameSettings,
  onResetStats: () -> Unit,
  onBack: () -> Unit,
) {
  val scrollState = rememberScrollState()
  val p1Label = settings.player0Name.ifBlank { "Player 1" }.uppercase()
  val oppLabel =
    if (settings.mode == GameMode.AI) "COMPUTER WINS"
    else "${settings.player1Name.ifBlank { "Player 2" }.uppercase()} WINS"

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDCE5F2)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Statistics dashboard",
              style = MaterialTheme.typography.headlineSmall,
              color = Color(0xFF183D32),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = onResetStats,
              shape = CircleShape,
              border = BorderStroke(1.dp, Color(0xFFECD7E5)),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_stats_button"),
            ) {
              Text(
                text = "Reset stats",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF20372F),
              )
            }
          }

          // 2 x 3 Metric Grid
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              StatDashboardTile(
                label = "TOTAL GAMES PLAYED",
                value = stats.totalGames.toString(),
                valueColor = SkyBlueAccent,
                modifier = Modifier.weight(1f),
              )
              StatDashboardTile(
                label = "AVG MATCH DURATION",
                value = StatsTracker.formatDurationMmSs(stats.avgDurationSeconds),
                valueColor = RosePinkAccent,
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              StatDashboardTile(
                label = "$p1Label WINS",
                value = stats.p1Wins.toString(),
                valueColor = SkyBlueAccent,
                modifier = Modifier.weight(1f),
              )
              StatDashboardTile(
                label = oppLabel,
                value = stats.p2Wins.toString(),
                valueColor = RosePinkAccent,
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              StatDashboardTile(
                label = "BEST WIN (MOVES)",
                value = stats.bestWinMoves?.toString() ?: "—",
                valueColor = SkyBlueAccent,
                modifier = Modifier.weight(1f),
              )
              StatDashboardTile(
                label = "WIN STREAK",
                value = stats.currentStreak.toString(),
                valueColor = RosePinkAccent,
                modifier = Modifier.weight(1f),
              )
            }
          }

          Text(
            text = "vs Computer Win / Loss Ratio",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF183D32),
          )

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DifficultyRatioCard(
              title = "Easy Level",
              wins = stats.easyStats.wins,
              losses = stats.easyStats.losses,
              winRatePercent = stats.easyStats.winRatePercent,
            )
            DifficultyRatioCard(
              title = "Medium Level",
              wins = stats.mediumStats.wins,
              losses = stats.mediumStats.losses,
              winRatePercent = stats.mediumStats.winRatePercent,
            )
            DifficultyRatioCard(
              title = "High Level",
              wins = stats.highStats.wins,
              losses = stats.highStats.losses,
              winRatePercent = stats.highStats.winRatePercent,
            )
          }

          val overallRatio =
            if (stats.overallDecided > 0) "${stats.p1Wins}:${stats.p2Wins} (${stats.overallWinRatePercent}%)"
            else "—"
          Text(
            text =
              "Best streak: ${stats.bestStreak} · W/L: $overallRatio · Draws: ${stats.draws} · Total: ${StatsTracker.formatDurationMmSs(stats.totalDurationSeconds)}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF475569),
          )

          Button(
            onClick = onBack,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
            contentPadding = PaddingValues(0.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(CircleShape)
                .background(SilkSkyAccentBrush)
                .testTag("stats_back_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
              Text(
                text = "Back to Menu",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun StatDashboardTile(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFFFFFDF7),
    border = BorderStroke(1.dp, Color(0xFFD7E3D1)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF687B6B),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = valueColor,
      )
    }
  }
}

@Composable
private fun DifficultyRatioCard(
  title: String,
  wins: Int,
  losses: Int,
  winRatePercent: Int,
) {
  val decided = wins + losses
  val scoreText =
    if (decided > 0) "${wins}W · ${losses}L · $wins:$losses ($winRatePercent%)"
    else "${wins}W · ${losses}L (—)"
  val fraction = (winRatePercent / 100f).coerceIn(0f, 1f)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFFFFDF7),
    border = BorderStroke(1.dp, Color(0xFFD7E3D1)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF20372F),
        )
        Text(
          text = scoreText,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569),
        )
      }
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(CircleShape)
            .background(Color(0xFFFFE8D2)),
      ) {
        if (fraction > 0f) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(fraction)
                  .fillMaxHeight()
                  .clip(CircleShape)
                  .background(SilkSkyAccentBrush),
            )
        }
      }
    }
  }
}
