package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.GameStats
import com.example.ui.theme.DeepSkyNavy

private val Forest = Color(0xFF174C35)
private val Leaf = Color(0xFF2F8A55)
private val Orange = Color(0xFFFF7A24)
private val Cream = Color(0xFFFFF7E9)
private val Teal = Color(0xFF168F88)

@Composable
fun HomeHubScreen(
  stats: GameStats,
  onPlay: () -> Unit,
  onChallenges: () -> Unit,
  onRewards: () -> Unit,
  onFriends: () -> Unit,
  onProfile: () -> Unit,
) {
  val scroll = rememberScrollState()
  Box(
    modifier = Modifier.fillMaxSize().background(
      Brush.verticalGradient(listOf(Color(0xFFE9F6E5), Color(0xFFF7F5E9), Color(0xFFFFF1DE)))
    ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).verticalScroll(scroll)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
          Text("ADVENTURE · TACTICS · STRATEGY", color = Forest, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
          Text("Soldiers Duel", color = DeepSkyNavy, style = MaterialTheme.typography.displaySmall)
        }
        Surface(
          modifier = Modifier.size(48.dp).clickable(onClick = onProfile),
          shape = CircleShape, color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD6E5CF)),
          shadowElevation = 2.dp,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Person, contentDescription = "Profile", tint = Forest)
          }
        }
      }

      // Illustrated adventure hub hero — decorative only; no gameplay state.
      Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF9ED8EA), Color(0xFFD8EFC2), Color(0xFF477F4A))))
          .border(1.dp, Color.White.copy(alpha = .8f), RoundedCornerShape(28.dp)),
      ) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.38f)) { drawAdventureLandscape() }
        Column(
          modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("⚔", style = MaterialTheme.typography.headlineLarge, color = Color(0xFFFFD36A))
          Text("Soldiers Duel", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
          Text("A strategic board adventure", style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
      }

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
      ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Ready for your next duel?", style = MaterialTheme.typography.titleLarge, color = Forest, fontWeight = FontWeight.ExtraBold)
          Text("Choose your challenge and outmanoeuvre your opponent.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF687B6B))
          Surface(
            modifier = Modifier.fillMaxWidth().height(58.dp).clickable(onClick = onPlay),
            shape = CircleShape, color = Orange, shadowElevation = 4.dp,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
              Spacer(Modifier.width(8.dp))
              Text("PLAY", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            HubActionTile("Challenges", "Learn the tactics", "♟", Color(0xFF7354C8), onChallenges, Modifier.weight(1f))
            HubActionTile("Rewards", "${stats.totalGames} matches", "🏆", Teal, onRewards, Modifier.weight(1f))
          }
          HubActionTile("Friends", "Play locally with a friend", "👥", Leaf, onFriends, Modifier.fillMaxWidth())
        }
      }

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Cream),
        elevation = CardDefaults.cardElevation(1.dp),
      ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f)) {
            Text("Your adventure so far", color = Forest, fontWeight = FontWeight.Bold)
            Text("${stats.totalGames} games played · ${stats.currentStreak} current streak", color = Color(0xFF687B6B), style = MaterialTheme.typography.bodySmall)
          }
          Icon(Icons.Filled.BarChart, contentDescription = "Statistics", tint = Orange, modifier = Modifier.size(30.dp))
        }
      }
      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun HubActionTile(
  title: String,
  subtitle: String,
  symbol: String,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.height(86.dp).clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = tint,
    shadowElevation = 2.dp,
  ) {
    Row(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(symbol, style = MaterialTheme.typography.headlineSmall)
      Spacer(Modifier.width(9.dp))
      Column {
        Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, color = Color.White.copy(alpha = .88f), style = MaterialTheme.typography.bodySmall)
      }
    }
  }
}

private fun DrawScope.drawAdventureLandscape() {
  val w = size.width
  val h = size.height
  // Distant mountains and layered rolling forest hills.
  val mountain = Path().apply {
    moveTo(0f, h * .55f); lineTo(w * .18f, h * .22f); lineTo(w * .34f, h * .52f)
    lineTo(w * .55f, h * .18f); lineTo(w * .78f, h * .54f); lineTo(w, h * .28f)
    lineTo(w, h); lineTo(0f, h); close()
  }
  drawPath(mountain, Color(0xFF8EBE86))
  val hill = Path().apply {
    moveTo(0f, h * .68f); cubicTo(w * .22f, h * .42f, w * .38f, h * .75f, w * .58f, h * .58f)
    cubicTo(w * .78f, h * .42f, w * .88f, h * .58f, w, h * .48f); lineTo(w, h); lineTo(0f, h); close()
  }
  drawPath(hill, Color(0xFF4F9657))
  // Castle keep and crenellated towers.
  val castle = Color(0xFFE9D6A9)
  drawRect(castle, Offset(w * .38f, h * .29f), Size(w * .24f, h * .35f))
  drawRect(castle, Offset(w * .33f, h * .35f), Size(w * .09f, h * .29f))
  drawRect(castle, Offset(w * .58f, h * .35f), Size(w * .09f, h * .29f))
  drawRect(Color(0xFFB77B45), Offset(w * .46f, h * .48f), Size(w * .08f, h * .16f))
  for (x in listOf(.34f, .40f, .59f, .65f)) drawRect(castle, Offset(w * x, h * .27f), Size(w * .035f, h * .09f))
  // Sun and stylized trees.
  drawCircle(Color(0xFFFFE49A), radius = w * .07f, center = Offset(w * .83f, h * .18f))
  for (x in listOf(.08f, .17f, .75f, .91f)) {
    drawRect(Color(0xFF755337), Offset(w * x, h * .55f), Size(w * .025f, h * .18f))
    drawCircle(Color(0xFF246B43), w * .065f, Offset(w * x + w * .012f, h * .54f))
    drawCircle(Color(0xFF398653), w * .05f, Offset(w * x - w * .02f, h * .49f))
  }
}
