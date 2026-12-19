package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NotoIpa

@Composable
fun SmallBadge(
  text: String,
  modifier: Modifier = Modifier,
  isAccent: Boolean = false,
  isSecondary: Boolean = false,
) {
  val bg =
    when {
      isAccent -> MaterialTheme.colorScheme.tertiaryContainer
      isSecondary -> MaterialTheme.colorScheme.secondaryContainer
      else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
    }
  val fg =
    when {
      isAccent -> MaterialTheme.colorScheme.onTertiaryContainer
      isSecondary -> MaterialTheme.colorScheme.onSecondaryContainer
      else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
  Surface(
    color = bg,
    shape = RoundedCornerShape(6.dp),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
    )
  }
}

/**
 * Displays syllables of a Talamik word as clean segmented tiles, highlighting the stressed
 * syllable with the Loku-Tame downward triangle (▽) and terracotta tint.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyllableBreakdownRow(
  syllables: List<String>,
  stressIndex: Int,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  if (syllables.isEmpty()) return
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    syllables.forEachIndexed { idx, syl ->
      val stressed = idx == stressIndex && syllables.size > 1
      val bg =
        if (stressed) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.surfaceContainer
      val border =
        if (stressed) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.outlineVariant
      val fg =
        if (stressed) MaterialTheme.colorScheme.onTertiaryContainer
        else MaterialTheme.colorScheme.onSurface
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(
              horizontal = if (compact) 7.dp else 10.dp,
              vertical = if (compact) 3.dp else 6.dp,
            ),
        contentAlignment = Alignment.Center,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (stressed) {
            Text(
              text = "▽",
              fontFamily = NotoIpa,
              fontSize = if (compact) 10.sp else 12.sp,
              color = MaterialTheme.colorScheme.tertiary,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(2.dp))
          }
          Text(
            text = if (stressed) syl.uppercase() else syl,
            style =
              if (compact) MaterialTheme.typography.labelMedium
              else MaterialTheme.typography.titleSmall,
            fontWeight = if (stressed) FontWeight.Bold else FontWeight.Medium,
            color = fg,
          )
        }
      }
    }
  }
}
