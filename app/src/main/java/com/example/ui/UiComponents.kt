package com.example.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.game.GotiColor

@Composable
fun GotiGemDot(
  color: GotiColor,
  size: Dp = 20.dp,
  selected: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            listOf(color.highlight, color.main, color.shade),
          )
        )
        .border(
          width = if (selected) 2.5.dp else 1.2.dp,
          color = if (selected) Color(0xFFB58E2E) else Color.Black.copy(alpha = 0.25f),
          shape = CircleShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (selected) {
      Icon(
        imageVector = Icons.Filled.Check,
        contentDescription = "Selected",
        tint = if (color.isLight) Color(0xFF1F1209) else Color.White,
        modifier = Modifier.size(size * 0.55f),
      )
    }
  }
}

@Composable
fun GotiGemPickerRow(
  label: String,
  selected: GotiColor,
  blocked: GotiColor,
  onSelect: (GotiColor) -> Unit,
  testTagPrefix: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GotiGemDot(color = selected, size = 14.dp)
        Text(
          text = selected.label,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      GotiColor.entries.forEach { gem ->
        val isSelected = gem == selected
        val isBlocked = gem == blocked
        Box(
          modifier =
            Modifier
              .size(32.dp)
              .clip(CircleShape)
              .clickable(enabled = !isBlocked) { onSelect(gem) }
              .padding(2.dp)
              .testTag("${testTagPrefix}_${gem.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          GotiGemDot(
            color = gem,
            size = if (isSelected) 28.dp else 24.dp,
            selected = isSelected,
          )
          if (isBlocked) {
            Box(
              modifier =
                Modifier
                  .size(24.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.45f)),
            )
          }
        }
      }
    }
  }
}

@Composable
fun BoardThemeCard(
  theme: BoardTheme,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
      label = "themeBorder",
    )
  Surface(
    modifier =
      Modifier
        .width(96.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("theme_card_${theme.id}"),
    shape = RoundedCornerShape(16.dp),
    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
    border = BorderStroke(if (selected) 2.5.dp else 1.dp, borderColor),
    tonalElevation = if (selected) 4.dp else 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(theme.frameTop, theme.frameBottom)))
            .padding(5.dp),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(36.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Brush.radialGradient(listOf(theme.boardCenter, theme.boardEdge)))
              .border(1.5.dp, theme.line, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(theme.point)
                .border(1.dp, theme.line, CircleShape),
          )
        }
      }
      Text(
        text = theme.label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ChoiceCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val containerColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      label = "choiceContainer",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
      label = "choiceBorder",
    )

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun SegmentedChipButton(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val bg by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      label = "chipBg",
    )
  val fg by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
      label = "chipFg",
    )

  Surface(
    modifier =
      modifier
        .heightIn(min = 44.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(12.dp),
    color = bg,
    border =
      if (selected) null
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun PreferenceToggleTile(
  label: String,
  icon: ImageVector,
  checked: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  val bg by
    animateColorAsState(
      targetValue =
        if (checked) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
      label = "prefBg",
    )
  val border by
    animateColorAsState(
      targetValue =
        if (checked) MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
      label = "prefBorder",
    )

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onToggle)
        .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.2.dp, border),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Box(
        modifier =
          Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(
              if (checked) Color(0xFF16A34A)
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            ),
      )
    }
  }
}

@Composable
fun GradientPlayButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Button(
    onClick = onClick,
    shape = CircleShape,
    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
    contentPadding = PaddingValues(0.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 54.dp)
        .shadow(6.dp, CircleShape, ambientColor = Color(0xFF5A1B15), spotColor = Color(0xFF5A1B15))
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF8E3127),
              Color(0xFF6A2018),
            )
          )
        )
        .border(1.dp, Color(0xFFC8A96A).copy(alpha = 0.45f), CircleShape)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = null, tint = Color.White)
      Spacer(modifier = Modifier.width(8.dp))
      Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
    }
  }
}
