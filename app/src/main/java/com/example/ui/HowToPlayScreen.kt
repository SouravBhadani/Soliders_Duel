package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
  val scrollState = rememberScrollState()
  val rules =
    remember {
      listOf(
        Triple("1", "Goal", "Capture all 12 of your opponent’s goti, or block them so they have no legal move."),
        Triple(
          "2",
          "Setup",
          "Each player has 12 goti on the 5×5 board, or 36 on the 9×9 board, each in their own colour. Player 1 starts at the top and moves first. Player 2 starts at the bottom. The centre point is empty.",
        ),
        Triple(
          "3",
          "Move",
          "Tap one of your goti. Green dots show where it can go: one step along a line to an empty neighbouring point. Tap a green dot to move.",
        ),
        Triple(
          "4",
          "Capture",
          "If an opponent’s goti is next to yours and the point directly behind it, on the same line, is empty, you can jump over it. Tap the green dot beyond it. The jumped goti is removed.",
        ),
        Triple(
          "5",
          "Chain Jumps",
          "If the same goti can jump again, it must. One turn can capture several goti, but you can’t switch to another goti mid-chain.",
        ),
        Triple("6", "Lines & Draw", "Move and jump only along the drawn lines (diagonals exist only where drawn). After 180 moves (400 on 9×9) with no winner, the game is a draw."),
        Triple(
          "★",
          "Pro Tips",
          "Keep your goti together so none can be jumped. Avoid leaving an empty point behind a goti that has an enemy next to it. Look for chain jumps!",
        ),
      )
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "How to Play",
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "Master 12 Soldiers Duel in under a minute",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      rules.forEach { (badge, title, body) ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Box(
              modifier =
                Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.verticalGradient(
                      listOf(Color(0xFF8E3127), Color(0xFF6A2018))
                    )
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = badge,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      GradientPlayButton(
        text = "Back to Menu",
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        onClick = onBack,
        testTag = "how_back_button",
      )

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
