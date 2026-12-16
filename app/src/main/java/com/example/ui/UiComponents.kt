package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.example.ui.theme.RoseOutline
import com.example.ui.theme.SilkPastelWashBrush
import com.example.ui.theme.SilkSkyAccentBrush
import com.example.ui.theme.SkyOutline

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
          color = if (selected) Color(0xFFEF762E) else Color.Black.copy(alpha = 0.22f),
          shape = CircleShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (selected) {
      Icon(
        imageVector = Icons.Filled.Check,
        contentDescription = "Selected",
        tint = if (color.isLight) Color(0xFF20372F) else Color.White,
        modifier = Modifier.size(size * 0.55f),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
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

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      GotiColor.entries.forEach { gem ->
        val isSelected = gem == selected
        val isBlocked = gem == blocked
        Box(
          modifier =
            Modifier
              .size(34.dp)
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
                  .background(Color.Black.copy(alpha = 0.42f)),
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
      targetValue = if (selected) Color(0xFFEF762E) else SkyOutline,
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
    color = if (selected) Color(0xFFFFF0DF) else Color.White,
    border = BorderStroke(if (selected) 2.2.dp else 1.2.dp, borderColor),
    tonalElevation = if (selected) 2.dp else 0.dp,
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
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) Color(0xFFEF762E) else SkyOutline,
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
    color = Color.Transparent,
    border = BorderStroke(if (selected) 2.dp else 1.2.dp, borderColor),
  ) {
    Row(
      modifier =
        Modifier
          .background(
            if (selected) Brush.linearGradient(listOf(Color(0xFFFFF0DF), Color(0xFFE7F3E9)))
            else Brush.linearGradient(listOf(Color.White, Color.White))
          )
          .padding(horizontal = 12.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, if (selected) Color(0xFFF5B36E) else SkyOutline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) Color(0xFFEF762E) else Color(0xFF168C83),
          modifier = Modifier.size(19.dp),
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
  Surface(
    modifier =
      modifier
        .heightIn(min = 42.dp)
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = CircleShape,
    color = Color.Transparent,
    shadowElevation = if (selected) 2.dp else 0.dp,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier
          .then(
            if (selected) Modifier.background(SilkSkyAccentBrush)
            else Modifier.background(Color.Transparent)
          )
          .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = if (selected) Color.White else Color(0xFF475569),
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
  val border by
    animateColorAsState(
      targetValue = if (checked) Color(0xFFC7D9F3) else SkyOutline,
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
    color = Color.Transparent,
    border = BorderStroke(1.2.dp, border),
  ) {
    Row(
      modifier =
        Modifier
          .background(
            if (checked) SilkPastelWashBrush
            else Brush.horizontalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFF8FAFC)))
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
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
        .shadow(8.dp, CircleShape, ambientColor = Color(0xFF5B9DF9), spotColor = Color(0xFFEB6B9D))
        .clip(CircleShape)
        .background(SilkSkyAccentBrush)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = null, tint = Color.White)
      Spacer(modifier = Modifier.width(8.dp))
      Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
fun PastelActionButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
  trailingBadge: String? = null,
) {
  Button(
    onClick = onClick,
    shape = CircleShape,
    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFF20372F)),
    border = BorderStroke(1.2.dp, RoseOutline),
    contentPadding = PaddingValues(0.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(CircleShape)
        .background(SilkPastelWashBrush)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF20372F),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!trailingBadge.isNullOrBlank()) {
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = CircleShape,
          color = Color.White,
          border = BorderStroke(1.dp, SkyOutline),
        ) {
          Text(
            text = trailingBadge,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
            maxLines = 1,
          )
        }
      }
    }
  }
}
