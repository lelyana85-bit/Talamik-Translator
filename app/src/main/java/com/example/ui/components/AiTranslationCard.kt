package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiTranslationState
import com.example.data.TranslationMode
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.IpaHeroTextStyle
import com.example.ui.theme.IpaTextStyle
import com.example.ui.theme.NotoIpa

@Composable
fun AiTranslationSection(
  mode: TranslationMode,
  aiState: AiTranslationState,
  onRequestAi: () -> Unit,
  onDismiss: () -> Unit,
  onCopyText: (String, String) -> Unit,
  onShareText: (String) -> Unit,
  modifier: Modifier = Modifier,
  isPrimaryWindow: Boolean = false,
  showLokuTameMarks: Boolean = true,
  useLegacyLongY: Boolean = false,
  onToggleLokuMarks: (() -> Unit)? = null,
  onToggleLegacyY: (() -> Unit)? = null,
  onSaveHistory: (() -> Unit)? = null,
) {
  when (aiState) {
    AiTranslationState.Idle -> {
      if (isPrimaryWindow) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          modifier = modifier.fillMaxWidth().testTag("ai_idle_window"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = mode.targetLabel.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text =
                when (mode) {
                  TranslationMode.EN_TO_TL -> "Translates English into natural Talamik using the full grammar guide and 500-entry lexicon."
                  TranslationMode.TL_TO_EN -> "Translates Talamik into natural English with contextual homograph and heteronym disambiguation."
                  TranslationMode.TL_TO_IPA -> "Verifies contextual IPA and stress shifts."
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = onRequestAi,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("translate_with_ai_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Translate",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      } else {
        Button(
          onClick = onRequestAi,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.tertiary,
              contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
          shape = RoundedCornerShape(16.dp),
          modifier = modifier.fillMaxWidth().height(52.dp).testTag("translate_with_ai_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Spellcheck,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Verify Stress & Context",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    AiTranslationState.Loading -> {
      Card(
        colors =
          CardDefaults.cardColors(
            containerColor =
              if (isPrimaryWindow) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
              else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
          ),
        shape = RoundedCornerShape(24.dp),
        border =
          BorderStroke(
            1.dp,
            if (isPrimaryWindow) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
          ),
        modifier = modifier.fillMaxWidth().testTag("ai_loading_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          CircularProgressIndicator(
            color = if (isPrimaryWindow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(24.dp),
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Translating…",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Applying Talamik grammar, heteronym stress, and the full 500-entry lexicon.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Cancel translation",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }
    }

    is AiTranslationState.Error -> {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth().testTag("ai_error_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Translation unavailable",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.error,
              )
              Text(
                text = aiState.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (!isPrimaryWindow) {
              OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).height(48.dp),
              ) {
                Text("Dismiss")
              }
            }
            Button(
              onClick = onRequestAi,
              modifier = Modifier.weight(1f).height(48.dp).testTag("ai_retry_button"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Try Again")
            }
          }
        }
      }
    }

    is AiTranslationState.Success -> {
      val res = aiState.result
      val containerColor =
        if (isPrimaryWindow) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
        else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)
      val accentColor =
        if (isPrimaryWindow) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.tertiary

      Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth().testTag("ai_result_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 10.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = if (isPrimaryWindow) Icons.Filled.Translate else Icons.Filled.Spellcheck,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = if (isPrimaryWindow) mode.targetLabel.uppercase() else "CONTEXT CHECK",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.1.sp),
                color = accentColor,
                fontWeight = FontWeight.Bold,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isPrimaryWindow && onSaveHistory != null) {
                IconButton(onClick = onSaveHistory) {
                  Icon(
                    imageVector = Icons.Filled.BookmarkAdd,
                    contentDescription = "Save to history",
                    tint = accentColor,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
              IconButton(
                onClick = onRequestAi,
                modifier = Modifier.testTag("ai_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = "Retranslate",
                  tint = accentColor,
                  modifier = Modifier.size(19.dp),
                )
              }
              IconButton(
                onClick = { onCopyText(res.translation, "Translation copied") },
                modifier = Modifier.testTag("ai_copy_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "Copy translation",
                  tint = accentColor,
                  modifier = Modifier.size(19.dp),
                )
              }
              IconButton(
                onClick = {
                  val payload =
                    buildString {
                      append(res.translation)
                      if (res.ipa.isNotBlank()) append("\nIPA: ${res.ipa}")
                      if (res.lokuTameStress.isNotBlank()) append("\nStress: ${res.lokuTameStress}")
                      if (res.literalGloss.isNotBlank()) append("\nGloss: ${res.literalGloss}")
                    }
                  onShareText(payload)
                },
              ) {
                Icon(
                  imageVector = Icons.Filled.Share,
                  contentDescription = "Share translation",
                  tint = accentColor,
                  modifier = Modifier.size(19.dp),
                )
              }
              if (!isPrimaryWindow) {
                IconButton(onClick = onDismiss) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close result",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }
          }

          Text(
            text = res.translation,
            style =
              if (mode == TranslationMode.TL_TO_IPA) IpaHeroTextStyle
              else MaterialTheme.typography.headlineSmall.copy(fontFamily = FrauncesDisplay, fontSize = 26.sp, lineHeight = 33.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(end = 10.dp).testTag("ai_output_text"),
          )

          if (res.ipa.isNotBlank() && mode != TranslationMode.TL_TO_IPA) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {
                  Text(
                    text = "IPA PRONUNCIATION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = res.ipa,
                    style = IpaTextStyle,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                IconButton(onClick = { onCopyText(res.ipa, "IPA copied") }) {
                  Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy IPA",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          AnimatedVisibility(
            visible = (!isPrimaryWindow || showLokuTameMarks) && res.lokuTameStress.isNotBlank(),
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
            exit = fadeOut(),
          ) {
            Row(
              modifier = Modifier.padding(end = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SmallBadge(text = "▽", isAccent = true)
              Text(
                text = res.lokuTameStress,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoIpa),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
              )
            }
          }

          if (res.literalGloss.isNotBlank()) {
            Text(
              text = "Gloss: ${res.literalGloss}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(end = 10.dp),
            )
          }

          if (res.notes.isNotEmpty()) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                res.notes.forEach { note ->
                  Text(
                    text = "• $note",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
            }
          }

          if (isPrimaryWindow && onToggleLokuMarks != null && onToggleLegacyY != null) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = showLokuTameMarks,
                onClick = onToggleLokuMarks,
                label = { Text("▽ Stress", style = MaterialTheme.typography.labelMedium) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                  ),
              )
              FilterChip(
                selected = !useLegacyLongY,
                onClick = onToggleLegacyY,
                label = {
                  Text(
                    if (useLegacyLongY) "y → [ɪː] (legacy)" else "y → [ʏ] (Dec 2026)",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = NotoIpa,
                  )
                },
              )
            }
          }
        }
      }
    }
  }
}
