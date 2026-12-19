package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClusterExample
import com.example.data.IpaCategory
import com.example.data.IpaSymbolInfo
import com.example.data.TalamikIpaGuideData
import com.example.data.TranslationMode
import com.example.ui.components.LokuTameScriptCard
import com.example.ui.components.SmallBadge
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.IpaHeroTextStyle
import com.example.ui.theme.IpaTextStyle
import com.example.ui.theme.NotoIpa
import kotlin.math.roundToInt

@Composable
fun PronunciationScreen(
  useLegacyLongY: Boolean,
  onTryInTranslator: (String, TranslationMode) -> Unit,
  onCopyText: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf(IpaCategory.ALL) }
  var selectedSymbol by remember { mutableStateOf<IpaSymbolInfo?>(null) }

  val filteredSymbols =
    remember(selectedCategory) {
      if (selectedCategory == IpaCategory.ALL) TalamikIpaGuideData.SYMBOLS
      else TalamikIpaGuideData.SYMBOLS.filter { it.category == selectedCategory }
    }

  val vowels =
    remember { TalamikIpaGuideData.SYMBOLS.filter { it.category == IpaCategory.VOWEL } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Intro Card
      item(key = "header") {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "IPA Reference & Articulation",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Tap any symbol to inspect tongue and lip placement, voicing, Loku-Tame script notes, and example transcriptions.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // 2. Category Filter Chips
      item(key = "category_chips") {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IpaCategory.entries.forEach { cat ->
            val count =
              if (cat == IpaCategory.ALL) TalamikIpaGuideData.SYMBOLS.size
              else TalamikIpaGuideData.SYMBOLS.count { it.category == cat }
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text("${cat.label} ($count)") },
              modifier = Modifier.testTag("ipa_filter_${cat.name.lowercase()}"),
            )
          }
        }
      }

      // 3. Interactive Vowel Trapezoid (shown in All & Vowels)
      if (selectedCategory == IpaCategory.ALL || selectedCategory == IpaCategory.VOWEL) {
        item(key = "vowel_chart") {
          VowelChartCard(
            vowels = vowels,
            useLegacyLongY = useLegacyLongY,
            onVowelTap = { sym -> selectedSymbol = sym },
          )
        }
      }

      // 3b. Loku-Tame Script Reference Card (shown in All)
      if (selectedCategory == IpaCategory.ALL) {
        item(key = "loku_tame_ref") {
          LokuTameScriptCard(compact = true)
        }
      }

      // 4. IPA Symbol Cards
      items(filteredSymbols, key = { it.id }) { info ->
        val displayIpa =
          if (info.id == "v_y" && useLegacyLongY) "[ɪː]" else info.ipa
        IpaSymbolCard(
          info = info,
          displayIpa = displayIpa,
          onCardClick = { selectedSymbol = info },
        )
      }

      // 5. Permitted Consonant Clusters Explorer
      if (selectedCategory == IpaCategory.ALL || selectedCategory == IpaCategory.FRICATIVE || selectedCategory == IpaCategory.APPROXIMANT) {
        item(key = "cluster_explorer") {
          ClusterExplorerCard(
            clusters = TalamikIpaGuideData.CLUSTERS,
            onTryWord = { word ->
              onTryInTranslator(word, TranslationMode.TL_TO_IPA)
            },
          )
        }
      }
    }
  }

  // Detail Articulation Bottom Sheet
  val detail = selectedSymbol
  if (detail != null) {
    val displayIpa = if (detail.id == "v_y" && useLegacyLongY) "[ɪː]" else detail.ipa
    IpaDetailSheet(
      info = detail,
      displayIpa = displayIpa,
      onDismiss = { selectedSymbol = null },
      onCopyText = onCopyText,
      onTryInTranslator = { word ->
        selectedSymbol = null
        onTryInTranslator(word, TranslationMode.TL_TO_IPA)
      },
    )
  }
}

@Composable
private fun VowelChartCard(
  vowels: List<IpaSymbolInfo>,
  useLegacyLongY: Boolean,
  onVowelTap: (IpaSymbolInfo) -> Unit,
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Interactive Vowel Space",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "All 6 vowels stay full & crisp — tap any point to inspect",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        SmallBadge(text = if (useLegacyLongY) "y = [ɪː]" else "y = [ʏ]", isAccent = true)
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Front", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Central", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Back", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      val lineColor = MaterialTheme.colorScheme.outline
      val fillColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
      val dotRadiusPx = with(LocalDensity.current) { 24.dp.toPx() }

      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(180.dp),
      ) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
          val trap =
            Path().apply {
              moveTo(size.width * 0.08f, size.height * 0.10f)
              lineTo(size.width * 0.92f, size.height * 0.10f)
              lineTo(size.width * 0.86f, size.height * 0.90f)
              lineTo(size.width * 0.32f, size.height * 0.90f)
              close()
            }
          drawPath(trap, color = fillColor)
          drawPath(trap, color = lineColor, style = Stroke(width = 2.5f))

          drawLine(
            color = lineColor.copy(alpha = 0.6f),
            start = Offset(size.width * 0.19f, size.height * 0.44f),
            end = Offset(size.width * 0.89f, size.height * 0.44f),
            strokeWidth = 2f,
          )
        }

        vowels.forEach { v ->
          val fx = v.vowelFrontness ?: 0.5f
          val fy = v.vowelHeight ?: 0.5f
          val xPx = (fx * wPx) - dotRadiusPx
          val yPx = (fy * hPx) - dotRadiusPx
          val isY = v.id == "v_y"

          Surface(
            onClick = { onVowelTap(v) },
            shape = CircleShape,
            color =
              if (isY) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.primary,
            shadowElevation = 2.dp,
            modifier =
              Modifier
                .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                .size(48.dp)
                .testTag("vowel_chart_${v.letter}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text =
                  if (isY && useLegacyLongY) "ɪː"
                  else v.ipa.removePrefix("[").removeSuffix("]"),
                fontFamily = NotoIpa,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color =
                  if (isY) MaterialTheme.colorScheme.onTertiary
                  else MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IpaSymbolCard(
  info: IpaSymbolInfo,
  displayIpa: String,
  onCardClick: () -> Unit,
) {
  Surface(
    onClick = onCardClick,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(16.dp),
    border =
      BorderStroke(
        1.dp,
        if (info.id == "v_y" || info.id == "s_tri") MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth().testTag("ipa_card_${info.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color =
          when (info.category) {
            IpaCategory.VOWEL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            IpaCategory.STRESS -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
            else -> MaterialTheme.colorScheme.surfaceContainer
          },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(56.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = displayIpa,
            fontFamily = NotoIpa,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color =
              if (info.category == IpaCategory.STRESS) MaterialTheme.colorScheme.onTertiaryContainer
              else MaterialTheme.colorScheme.primary,
          )
          Text(
            text = info.letter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = info.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = info.englishApprox,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SmallBadge(text = info.voicing.split("·").first().trim(), isSecondary = true)
          if (info.clusterBadge != null) {
            SmallBadge(text = info.clusterBadge, isAccent = info.clusterBadge != "No clusters")
          }
          val firstEx = info.examples.firstOrNull()
          if (firstEx != null && info.examples.size > 1) {
            Text(
              text = "${firstEx.word} ${firstEx.ipa}",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoIpa),
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = "View articulation details",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun ClusterExplorerCard(
  clusters: List<ClusterExample>,
  onTryWord: (String) -> Unit,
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.RecordVoiceOver,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = "Permitted Consonant Clusters",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Fricative (f, v, s, z — no h) + Approximant (l, r, w, j)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      clusters.forEach { ex ->
        Surface(
          onClick = { onTryWord(ex.word) },
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SmallBadge(text = ex.ipa, isAccent = true)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${ex.word}  —  ${ex.gloss}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = ex.note,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.Filled.ChevronRight,
              contentDescription = "Try ${ex.word} in IPA mode",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun IpaDetailSheet(
  info: IpaSymbolInfo,
  displayIpa: String,
  onDismiss: () -> Unit,
  onCopyText: (String, String) -> Unit,
  onTryInTranslator: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = displayIpa,
                style = IpaHeroTextStyle.copy(fontSize = 26.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          Column {
            Text(
              text = info.name,
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Spelling: '${info.letter}'  ·  ${info.placeManner}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = { onCopyText(displayIpa, "Copied $displayIpa") }) {
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = "Copy IPA symbol",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SmallBadge(text = info.voicing, isSecondary = true)
        SmallBadge(text = info.category.label)
        if (info.clusterBadge != null) {
          SmallBadge(text = info.clusterBadge, isAccent = info.clusterBadge != "No clusters")
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("How to Pronounce", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Text(info.articulationNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          Text(
            text = "Closest English sound: ${info.englishApprox}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Loku-Tame Script Note", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
          Text(info.scriptNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f))
          if (info.talamikRuleNote != null) {
            Spacer(Modifier.height(4.dp))
            Text(
              text = info.talamikRuleNote,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Text(
        text = "Example Transcriptions",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      info.examples.forEach { ex ->
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(ex.word, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(ex.ipa, style = IpaTextStyle.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.primary)
              }
              Text(
                text = "${ex.gloss}  ·  approx. \"${ex.spokenHint}\"",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(onClick = { onCopyText("${ex.word} ${ex.ipa}", "Copied ${ex.word} ${ex.ipa}") }) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy ${ex.word} IPA",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { onCopyText(displayIpa, "Copied $displayIpa") },
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Copy Symbol")
        }
        val firstWord = info.examples.firstOrNull()?.word
        if (firstWord != null && firstWord.length > 1 && !firstWord.startsWith("▽")) {
          Button(
            onClick = { onTryInTranslator(firstWord) },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Try in IPA")
          }
        }
      }
    }
  }
}
