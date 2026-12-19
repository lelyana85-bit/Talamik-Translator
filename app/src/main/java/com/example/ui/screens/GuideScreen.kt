package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrammarSection
import com.example.data.HeteronymPair
import com.example.data.TalamikGuideRepository
import com.example.data.TalamikPhonology
import com.example.data.TranslationMode
import com.example.ui.TranslatorUiState
import com.example.ui.components.InDevelopmentBanner
import com.example.ui.components.LokuTameScriptCard
import com.example.ui.components.SmallBadge
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.IpaTextStyle
import com.example.ui.theme.NotoIpa

@Composable
fun GuideScreen(
  state: TranslatorUiState,
  onSaveToDownloads: () -> Unit,
  onSaveAs: () -> Unit,
  onShareFile: () -> Unit,
  onToggleLegacyY: () -> Unit,
  onTryExample: (String, TranslationMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expandedIds by remember { mutableStateOf(setOf("phonology", "script")) }
  val sizeKb = if (state.rawGuideSizeBytes > 0) "${(state.rawGuideSizeBytes / 1024.0).let { "%.1f".format(it) }} KB" else "31 KB"

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 0. App In Development Notice
      item(key = "in_dev_banner") {
        InDevelopmentBanner()
      }

      // 1. Hero Download Guide (.txt) Card
      item(key = "download_hero") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier.fillMaxWidth().testTag("guide_download_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp),
                  )
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "Complete Talamik Guide",
                  style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FrauncesDisplay),
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                  text = "Grammar, Loku-Tame script, 12 heteronym pairs & full 500-entry lexicon · $sizeKb (.txt)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
              }
            }

            Button(
              onClick = onSaveToDownloads,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.onPrimary,
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("download_guide_button"),
            ) {
              Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text("Download Guide (.txt)")
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onSaveAs,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("save_as_button"),
              ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save As…")
              }
              OutlinedButton(
                onClick = onShareFile,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("share_guide_button"),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share .txt")
              }
            }
          }
        }
      }

      // 1b. Loku-Tame Script Chart (zoomable)
      item(key = "loku_tame_chart") {
        LokuTameScriptCard()
      }

      // 2. Phonetic Preference Card (Dec 2026 [ʏ] vs Legacy [ɪː])
      item(key = "y_toggle_card") {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Use Legacy Long Y [ɪː]",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                SmallBadge(text = if (state.useLegacyLongY) "Legacy" else "Dec 2026", isAccent = !state.useLegacyLongY)
              }
              Text(
                text =
                  if (state.useLegacyLongY) "Earlier description: y → [ɪː] (tyma [ˈtɪː.ma])"
                  else "Updated Dec 2026: y → [ʏ] (tyma [ˈtʏ.ma])",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
              checked = state.useLegacyLongY,
              onCheckedChange = { onToggleLegacyY() },
              modifier = Modifier.testTag("legacy_y_switch"),
            )
          }
        }
      }

      // 3. Expandable Grammar Sections
      items(TalamikGuideRepository.GRAMMAR_SECTIONS, key = { it.id }) { section ->
        GrammarSectionCard(
          section = section,
          expanded = section.id in expandedIds,
          onToggle = {
            expandedIds =
              if (section.id in expandedIds) expandedIds - section.id
              else expandedIds + section.id
          },
        )
      }

      // 4. Stress-Shifted Heteronyms Table (12 Confirmed Pairs)
      item(key = "heteronyms_header") {
        Column(
          modifier = Modifier.padding(top = 6.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SmallBadge(text = "▽", isAccent = true)
            Text(
              text = "Confirmed Stress-Shifted Heteronyms (12)",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Text(
            text = "Same spelling, different stress: penultimate for noun/adj, final stress for verb. Tap any card to test in IPA mode.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      items(TalamikPhonology.HETERONYMS, key = { it.word }) { pair ->
        HeteronymPairCard(
          pair = pair,
          onTryClick = { onTryExample(pair.exampleTalamik, TranslationMode.TL_TO_IPA) },
        )
      }
    }
  }
}

@Composable
private fun GrammarSectionCard(
  section: GrammarSection,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  Surface(
    onClick = onToggle,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = section.number,
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = FrauncesDisplay, fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = section.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = section.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Collapse section" else "Expand section",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          section.points.forEach { pt ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = pt.heading,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                if (pt.badge != null) {
                  SmallBadge(text = pt.badge, isAccent = true)
                }
              }
              Text(
                text = pt.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
              )
              if (pt.example != null) {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = pt.example,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
private fun HeteronymPairCard(
  pair: HeteronymPair,
  onTryClick: () -> Unit,
) {
  Surface(
    onClick = onTryClick,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = pair.word,
          style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay, fontSize = 22.sp),
          color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onClick = onTryClick) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Test IPA")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = pair.baseIpa, style = IpaTextStyle.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.primary)
            Text(text = pair.basePos.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = pair.baseGloss, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = pair.shiftedIpa, style = IpaTextStyle.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.tertiary)
            Text(text = pair.shiftedPos.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(text = pair.shiftedGloss, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          }
        }
      }

      Text(
        text = "${pair.exampleTalamik}  —  ${pair.exampleEnglish}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
