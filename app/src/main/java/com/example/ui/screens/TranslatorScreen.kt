package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HistoryItem
import com.example.data.TalamikGuideRepository
import com.example.data.TranslatedToken
import com.example.data.TranslationMode
import com.example.data.TranslationResult
import com.example.ui.TranslatorUiState
import com.example.ui.components.AiTranslationSection
import com.example.ui.components.SmallBadge
import com.example.ui.components.SyllableBreakdownRow
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.IpaHeroTextStyle
import com.example.ui.theme.IpaTextStyle
import com.example.ui.theme.NotoIpa

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TranslatorScreen(
  state: TranslatorUiState,
  onSelectMode: (TranslationMode) -> Unit,
  onSwapDirection: () -> Unit,
  onInputChange: (String) -> Unit,
  onClearInput: () -> Unit,
  onApplyExample: (String, TranslationMode) -> Unit,
  onSelectAlternative: (Int, String, Boolean?) -> Unit,
  onToggleStress: (Int, Boolean) -> Unit,
  onToggleLegacyY: () -> Unit,
  onToggleLokuMarks: () -> Unit,
  onSaveHistory: () -> Unit,
  onRestoreHistory: (HistoryItem) -> Unit,
  onClearHistory: () -> Unit,
  onCopyText: (String, String) -> Unit,
  onShareText: (String) -> Unit,
  onJumpToGuide: () -> Unit,
  onTranslateWithAi: () -> Unit,
  onDismissAi: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current
  var activeTokenForSheet by remember { mutableStateOf<TranslatedToken?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Mode Switcher Bar
      item(key = "mode_selector") {
        ModeSwitcherBar(
          selectedMode = state.mode,
          onSelectMode = onSelectMode,
          onSwapDirection = onSwapDirection,
        )
      }

      // 2. Source Input Card
      item(key = "input_card") {
        SourceInputCard(
          mode = state.mode,
          inputText = state.inputText,
          onInputChange = onInputChange,
          onClear = onClearInput,
          onPaste = {
            val pasted = clipboardManager.getText()?.text.orEmpty()
            if (pasted.isNotBlank()) onInputChange(pasted)
          },
        )
      }

      // 3. Quick Phrase Examples Strip
      item(key = "examples") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Try an example from the guide",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TalamikGuideRepository.EXAMPLE_PHRASES.forEachIndexed { idx, ex ->
              Surface(
                onClick = { onApplyExample(ex.text, ex.mode) },
                color =
                  if (ex.mode == state.mode) MaterialTheme.colorScheme.surfaceContainerLowest
                  else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                border =
                  BorderStroke(
                    1.dp,
                    if (ex.mode == state.mode) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier = Modifier.testTag("example_chip_$idx"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = ex.mode.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = ex.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // 4. Translation Window: 100% AI for EN<->TL, exact phonetic engine + AI verify for TL->IPA
      val isAiPrimaryMode = state.mode != TranslationMode.TL_TO_IPA
      val result = state.result
      if (state.inputText.isNotBlank()) {
        if (isAiPrimaryMode) {
          item(key = "ai_primary_window") {
            AiTranslationSection(
              mode = state.mode,
              aiState = state.aiState,
              onRequestAi = onTranslateWithAi,
              onDismiss = onDismissAi,
              onCopyText = onCopyText,
              onShareText = onShareText,
              isPrimaryWindow = true,
              showLokuTameMarks = state.showLokuTameMarks,
              useLegacyLongY = state.useLegacyLongY,
              onToggleLokuMarks = onToggleLokuMarks,
              onToggleLegacyY = onToggleLegacyY,
              onSaveHistory = onSaveHistory,
            )
          }
        } else if (result != null) {
          item(key = "result_card") {
            ResultCard(
              result = result,
              showLokuTameMarks = state.showLokuTameMarks,
              useLegacyLongY = state.useLegacyLongY,
              onToggleLokuMarks = onToggleLokuMarks,
              onToggleLegacyY = onToggleLegacyY,
              onCopyOutput = { onCopyText(result.output, "Translation copied") },
              onCopyIpa = { onCopyText(result.ipaOutput, "IPA transcription copied") },
              onShare = {
                val payload =
                  buildString {
                    append(result.output)
                    if (state.showLokuTameMarks && result.lokuTameOutput.isNotBlank()) {
                      append("\nStress: ")
                      append(result.lokuTameOutput)
                    }
                  }
                onShareText(payload)
              },
              onSaveHistory = onSaveHistory,
            )
          }

          item(key = "ai_translation_section") {
            AiTranslationSection(
              mode = state.mode,
              aiState = state.aiState,
              onRequestAi = onTranslateWithAi,
              onDismiss = onDismissAi,
              onCopyText = onCopyText,
              onShareText = onShareText,
              isPrimaryWindow = false,
            )
          }

          if (result.warnings.isNotEmpty()) {
            item(key = "warnings") {
              PhonotacticWarningsCard(result = result)
            }
          }

          val wordTokens = result.tokens.filter { !it.isPunctuation }
          if (wordTokens.isNotEmpty()) {
            item(key = "gloss_strip") {
              InterlinearGlossCard(
                mode = result.mode,
                tokens = wordTokens,
                onTokenClick = { token -> activeTokenForSheet = token },
              )
            }
          }

          if (result.grammarNotes.isNotEmpty()) {
            item(key = "grammar_notes") {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Info,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = "Phonetic & Stress Notes",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                  }
                  result.grammarNotes.forEach { note ->
                    Text(
                      text = "• $note",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        item(key = "empty_prompt") {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
              )
              Text(
                text = "Type a phrase above to translate",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Supports all 500 lexicon entries, SVO & passive clauses, yes/no questions (li), IPA stress, and the 12 heteronym pairs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(4.dp))
              TextButton(onClick = onJumpToGuide) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Open Grammar Guide")
              }
            }
          }
        }
      }

      // 8. Recent History
      if (state.history.isNotEmpty()) {
        item(key = "history_header") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Recent Translations",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            TextButton(
              onClick = onClearHistory,
              modifier = Modifier.testTag("clear_history_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text("Clear")
            }
          }
        }
        items(state.history, key = { it.id }) { item ->
          Surface(
            onClick = { onRestoreHistory(item) },
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                SmallBadge(text = item.mode.shortLabel, isSecondary = true)
                Text(
                  text = "Tap to load",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = item.input,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = item.output,
                style =
                  if (item.mode == TranslationMode.TL_TO_IPA) IpaTextStyle
                  else MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }

  // Token Disambiguation / Stress-Shift Bottom Sheet
  val sheetToken = activeTokenForSheet
  if (sheetToken != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { activeTokenForSheet = null },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = sheetToken.sourceText,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (sheetToken.ipa.isNotBlank()) {
              Text(
                text = sheetToken.ipa,
                style = IpaTextStyle,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          if (sheetToken.isHeteronym) {
            SmallBadge(text = "▽ Heteronym", isAccent = true)
          }
        }

        if (sheetToken.syllableBreakdown.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Syllables & Stress (▽)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SyllableBreakdownRow(
              syllables = sheetToken.syllableBreakdown,
              stressIndex = sheetToken.stressIndex,
            )
          }
        }

        if (sheetToken.isHeteronym) {
          OutlinedButton(
            onClick = {
              onToggleStress(sheetToken.index, sheetToken.isVerbStress)
              activeTokenForSheet = null
            },
            modifier = Modifier.fillMaxWidth().testTag("toggle_stress_button"),
          ) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              if (sheetToken.isVerbStress) "Switch to Penultimate Stress (Noun/Adj)"
              else "Switch to Final Stress (Verb)"
            )
          }
        }

        if (sheetToken.alternatives.isNotEmpty()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            text = "Choose meaning or sense",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          sheetToken.alternatives.take(10).forEach { alt ->
            val isSelected =
              if (state.mode == TranslationMode.TL_TO_IPA && sheetToken.isHeteronym) {
                alt.isVerbStress == sheetToken.isVerbStress
              } else {
                alt.word.equals(sheetToken.outputText, ignoreCase = true)
              }
            Surface(
              onClick = {
                onSelectAlternative(
                  sheetToken.index,
                  alt.word,
                  if (sheetToken.isHeteronym) alt.isVerbStress else null,
                )
                activeTokenForSheet = null
              },
              color =
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(12.dp),
              border =
                BorderStroke(
                  1.dp,
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = alt.label,
                    style =
                      if (state.mode == TranslationMode.TL_TO_IPA) IpaTextStyle
                      else MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = alt.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ModeSwitcherBar(
  selectedMode: TranslationMode,
  onSelectMode: (TranslationMode) -> Unit,
  onSwapDirection: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainer,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.weight(1f),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        TranslationMode.entries.forEach { mode ->
          val active = mode == selectedMode
          Surface(
            onClick = { onSelectMode(mode) },
            color =
              if (active) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("mode_${mode.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = mode.shortLabel,
                style = MaterialTheme.typography.labelLarge,
                color =
                  if (active) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
    Surface(
      onClick = onSwapDirection,
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.size(56.dp).testTag("swap_direction_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.SwapHoriz,
          contentDescription = "Swap translation direction",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun SourceInputCard(
  mode: TranslationMode,
  inputText: String,
  onInputChange: (String) -> Unit,
  onClear: () -> Unit,
  onPaste: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = mode.sourceLabel.uppercase(),
          style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onPaste,
            modifier = Modifier.testTag("paste_input_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ContentPaste,
              contentDescription = "Paste text",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          if (inputText.isNotEmpty()) {
            IconButton(
              onClick = onClear,
              modifier = Modifier.testTag("clear_input_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear input",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      val hint =
        when (mode) {
          TranslationMode.EN_TO_TL -> "Enter English words or a sentence…"
          TranslationMode.TL_TO_EN -> "Enter Talamik (e.g., Talu mika loke li?)…"
          TranslationMode.TL_TO_IPA -> "Enter Talamik (use TAme / taME for stress)…"
        }

      Box(
        modifier = Modifier.fillMaxWidth().padding(end = 10.dp).height(88.dp),
      ) {
        if (inputText.isEmpty()) {
          Text(
            text = hint,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
          )
        }
        BasicTextField(
          value = inputText,
          onValueChange = onInputChange,
          textStyle =
            MaterialTheme.typography.bodyLarge.copy(
              color = MaterialTheme.colorScheme.onSurface,
              fontSize = 19.sp,
              lineHeight = 27.sp,
            ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxSize().testTag("translator_input"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            when (mode) {
              TranslationMode.TL_TO_IPA -> "Tip: Capitalize a syllable (taME) to force stress."
              TranslationMode.EN_TO_TL -> "Tap Translate below."
              TranslationMode.TL_TO_EN -> "Resolves homographs & heteronyms from context."
            },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "${inputText.length}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
      }
    }
  }
}

@Composable
private fun ResultCard(
  result: TranslationResult,
  showLokuTameMarks: Boolean,
  useLegacyLongY: Boolean,
  onToggleLokuMarks: () -> Unit,
  onToggleLegacyY: () -> Unit,
  onCopyOutput: () -> Unit,
  onCopyIpa: () -> Unit,
  onShare: () -> Unit,
  onSaveHistory: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)),
    shape = RoundedCornerShape(24.dp),
    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
    modifier = Modifier.fillMaxWidth().testTag("result_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = result.mode.targetLabel.uppercase(),
          style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onSaveHistory,
            modifier = Modifier.testTag("save_history_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.BookmarkAdd,
              contentDescription = "Save to history",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onCopyOutput,
            modifier = Modifier.testTag("copy_output_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = "Copy result",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onShare,
            modifier = Modifier.testTag("share_output_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = "Share translation",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Main translated output
      Text(
        text = result.output.ifBlank { "—" },
        style =
          if (result.mode == TranslationMode.TL_TO_IPA) IpaHeroTextStyle
          else
            MaterialTheme.typography.headlineSmall.copy(
              fontFamily = FrauncesDisplay,
              fontSize = 26.sp,
              lineHeight = 33.sp,
            ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(end = 8.dp).testTag("translated_output_text"),
      )

      // Inline IPA bar (for EN->TL and TL->EN modes)
      if (result.mode != TranslationMode.TL_TO_IPA && result.ipaOutput.isNotBlank() && result.ipaOutput != "[]") {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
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
                text = result.ipaOutput,
                style = IpaTextStyle,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            IconButton(
              onClick = onCopyIpa,
              modifier = Modifier.testTag("copy_ipa_button"),
            ) {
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

      // Loku-Tame superscript ▽ stress mark line
      AnimatedVisibility(
        visible = showLokuTameMarks && result.lokuTameOutput.isNotBlank(),
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
        exit = fadeOut(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SmallBadge(text = "▽", isAccent = true)
          Text(
            text = result.lokuTameOutput,
            fontFamily = NotoIpa,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
          )
        }
      }

      // Quick phonetic toggles
      Row(
        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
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

@Composable
private fun PhonotacticWarningsCard(result: TranslationResult) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.WarningAmber,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Phonotactic Check (${result.warnings.size})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      result.warnings.take(5).forEach { w ->
        Text(
          text = "• ${w.word}: ${w.message}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterlinearGlossCard(
  mode: TranslationMode,
  tokens: List<TranslatedToken>,
  onTokenClick: (TranslatedToken) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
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
            imageVector = Icons.Outlined.Spellcheck,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = if (mode == TranslationMode.TL_TO_IPA) "Syllable & Stress Inspector" else "Word-by-Word Gloss",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Text(
          text = "Tap to adjust",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        tokens.forEach { tok ->
          val highlight = tok.isHeteronym
          val bg =
            when {
              tok.isUnknown -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
              highlight -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
              else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
          val border =
            when {
              tok.isUnknown -> MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
              highlight -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
              else -> MaterialTheme.colorScheme.outlineVariant
            }
          Surface(
            onClick = { onTokenClick(tok) },
            color = bg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, border),
            modifier = Modifier.testTag("gloss_chip_${tok.index}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (highlight) {
                  Text(
                    text = "▽",
                    fontFamily = NotoIpa,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Text(
                  text = tok.sourceText,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              if (mode == TranslationMode.TL_TO_IPA) {
                Text(
                  text = tok.ipa,
                  style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa),
                  color = MaterialTheme.colorScheme.primary,
                )
              } else {
                Text(
                  text = tok.outputText.ifBlank { "(Q)" },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              if (tok.roleTag.isNotBlank()) {
                Text(
                  text = tok.roleTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 10.sp,
                )
              }
            }
          }
        }
      }
    }
  }
}
