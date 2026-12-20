package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.game.GameSettings
import com.example.game.GameStats
import com.example.ui.theme.DeepSkyNavy
import com.example.ui.theme.SilkBackdropBrush
import com.example.ui.theme.SkyOutline

@Composable
fun ProfileScreen(
  settings: GameSettings,
  stats: GameStats,
  onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
  onOpenStats: () -> Unit,
  onPrivacyChoices: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit,
  onOpenTerms: () -> Unit,
  showPrivacyChoices: Boolean,
) {
  val scrollState = rememberScrollState()
  Box(
    modifier = Modifier.fillMaxSize().background(SilkBackdropBrush),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("Your Profile", style = MaterialTheme.typography.displaySmall, color = DeepSkyNavy)
      Text(
        "Make Soldiers Duel feel like your own.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF173F32)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        androidx.compose.foundation.layout.Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(modifier = Modifier.size(58.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFFFFD18A)), contentAlignment = Alignment.Center) {
            Text(settings.player0Name.trim().firstOrNull()?.uppercase() ?: "S", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF173F32))
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(settings.player0Name.ifBlank { "Player 1" }, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
            Text("Strategy Explorer", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD7E9D8))
            Text("${stats.totalGames} matches · ${stats.currentStreak} current streak", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFD18A))
          }
          androidx.compose.material3.TextButton(onClick = onOpenStats) {
            Text("Stats", color = Color.White)
          }
        }
      }
      Card(
        modifier = Modifier.fillMaxWidth().testTag("personalize_section"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SkyOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text("Personalization", style = MaterialTheme.typography.headlineSmall, color = DeepSkyNavy)
          Text(
            "Board appearance, soldier colours and gameplay preferences.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
              .background(Color(0xFFF0F6E9)).border(1.dp, SkyOutline, RoundedCornerShape(20.dp))
              .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            PreviewBoardCanvas(
              theme = settings.theme,
              color0 = settings.color0,
              color1 = settings.color1,
              modifier = Modifier.fillMaxWidth(0.54f).widthIn(max = 192.dp),
            )
          }
          Text("Board Style", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 2.dp)) {
            items(BoardTheme.entries) { theme ->
              BoardThemeCard(theme = theme, selected = settings.theme == theme,
                onClick = { onUpdateSettings { it.copy(theme = theme) } })
            }
          }
          GotiGemPickerRow(
            label = "Player 1 Goti Colour", selected = settings.color0, blocked = settings.color1,
            onSelect = { c -> onUpdateSettings { it.copy(color0Index = c.ordinal) } }, testTagPrefix = "p1_color",
          )
          GotiGemPickerRow(
            label = "Player 2 Goti Colour", selected = settings.color1, blocked = settings.color0,
            onSelect = { c -> onUpdateSettings { it.copy(color1Index = c.ordinal) } }, testTagPrefix = "p2_color",
          )
          Text("Gameplay Preferences", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.foundation.layout.Row(
              modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PreferenceToggleTile("Sound", Icons.AutoMirrored.Filled.VolumeUp, settings.soundEnabled,
                { onUpdateSettings { it.copy(soundEnabled = !it.soundEnabled) } }, Modifier.weight(1f), "sound_switch")
              PreferenceToggleTile("Animations", Icons.Filled.AutoAwesome, settings.animationsEnabled,
                { onUpdateSettings { it.copy(animationsEnabled = !it.animationsEnabled) } }, Modifier.weight(1f), "animations_switch")
            }
            androidx.compose.foundation.layout.Row(
              modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PreferenceToggleTile("Allow Undo", Icons.AutoMirrored.Filled.Undo, settings.undoEnabled,
                { onUpdateSettings { it.copy(undoEnabled = !it.undoEnabled) } }, Modifier.weight(1f), "undo_switch")
              PreferenceToggleTile("Move Hints", Icons.Filled.Lightbulb, settings.hintsEnabled,
                { onUpdateSettings { it.copy(hintsEnabled = !it.hintsEnabled) } }, Modifier.weight(1f), "hints_switch")
            }
          }
        }
      }
      TextButton(onClick = onOpenPrivacyPolicy, modifier = Modifier.fillMaxWidth()) {
        Text("Privacy policy")
      }
      TextButton(onClick = onOpenTerms, modifier = Modifier.fillMaxWidth()) {
        Text("Terms of Service")
      }
      if (showPrivacyChoices) {
        TextButton(onClick = onPrivacyChoices, modifier = Modifier.fillMaxWidth()) {
          Text("Privacy choices")
        }
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}
