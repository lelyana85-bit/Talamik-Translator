package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HeteronymPair
import com.example.data.LexiconEntry
import com.example.data.LexiconFilterState
import com.example.data.LexiconSortOrder
import com.example.data.SearchScope
import com.example.data.TalamikPhonology
import com.example.data.TranslationMode
import com.example.ui.TranslatorUiState
import com.example.ui.components.SmallBadge
import com.example.ui.components.SyllableBreakdownRow
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.IpaTextStyle
import com.example.ui.theme.NotoIpa

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LexiconScreen(
  state: TranslatorUiState,
  entries: List<LexiconEntry>,
  homographWords: Set<String>,
  onQueryChange: (String) -> Unit,
  onScopeChange: (SearchScope) -> Unit,
  onToggleGroup: (String?) -> Unit,
  onToggleCategory: (String?) -> Unit,
  onToggleHeteronyms: () -> Unit,
  onToggleClusters: () -> Unit,
  onToggleHomographs: () -> Unit,
  onToggleContainsY: () -> Unit,
  onToggleContainsJ: () -> Unit,
  onSortOrderChange: (LexiconSortOrder) -> Unit,
  onResetFilters: () -> Unit,
  onSelectEntry: (LexiconEntry?) -> Unit,
  relatedEntriesFor: (String) -> List<LexiconEntry>,
  onSendToTranslator: (String, TranslationMode) -> Unit,
  onCopyText: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filter = state.filterState
  var showAdvancedSheet by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
      // Sticky Search & Filter Header
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Search Bar + Advanced Filter Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = filter.query,
            onValueChange = onQueryChange,
            placeholder = {
              Text(
                text =
                  when (filter.searchScope) {
                    SearchScope.ALL -> "Search word, English, IPA, or #…"
                    SearchScope.TALAMIK -> "Search Talamik word…"
                    SearchScope.ENGLISH -> "Search English meaning or phrase…"
                    SearchScope.IPA -> "Search IPA (e.g. ʏ, sjw, ˈta)…"
                  },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search dictionary",
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (filter.query.isNotEmpty()) {
                IconButton(
                  onClick = { onQueryChange("") },
                  modifier = Modifier.testTag("lexicon_clear_search"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search",
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.weight(1f).testTag("lexicon_search_input"),
          )

          Surface(
            onClick = { showAdvancedSheet = true },
            color =
              if (filter.activeFilterCount > 0) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(16.dp),
            border =
              BorderStroke(
                1.dp,
                if (filter.activeFilterCount > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.size(56.dp).testTag("lexicon_filter_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              BadgedBox(
                badge = {
                  if (filter.activeFilterCount > 0) {
                    Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                      Text("${filter.activeFilterCount}")
                    }
                  }
                }
              ) {
                Icon(
                  imageVector = Icons.Filled.FilterList,
                  contentDescription = "More filters and sort",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }

        // Primary Quick Filter Row
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = !filter.hasAnyFilter,
            onClick = onResetFilters,
            label = { Text("All (${state.totalEntries})") },
            modifier = Modifier.testTag("filter_chip_all"),
          )
          FilterChip(
            selected = filter.selectedGroup == "Grammar",
            onClick = { onToggleGroup("Grammar") },
            label = { Text("Grammar") },
            modifier = Modifier.testTag("filter_chip_grammar"),
          )
          FilterChip(
            selected = filter.selectedGroup == "Vocabulary",
            onClick = { onToggleGroup("Vocabulary") },
            label = { Text("Vocabulary") },
            modifier = Modifier.testTag("filter_chip_vocabulary"),
          )
          FilterChip(
            selected = filter.onlyHeteronyms,
            onClick = onToggleHeteronyms,
            label = { Text("▽ Heteronyms (12)") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
              ),
            modifier = Modifier.testTag("filter_chip_heteronyms"),
          )
          FilterChip(
            selected = filter.onlyClusters,
            onClick = onToggleClusters,
            label = { Text("Clusters") },
            modifier = Modifier.testTag("filter_chip_clusters"),
          )
          FilterChip(
            selected = filter.onlyHomographs,
            onClick = onToggleHomographs,
            label = { Text("Homographs (${state.homographCount})") },
            modifier = Modifier.testTag("filter_chip_homographs"),
          )
        }

        // Category Filter Row
        val visibleCategories =
          if (filter.selectedGroup == null) state.categories
          else
            state.categories.filter { cat ->
              val isGrammarCat =
                cat.contains("Pronoun") || cat.contains("Tense") || cat.contains("Preposition") ||
                  cat.contains("Conjunction") || cat.contains("Questions") || cat.contains("Numbers")
              if (filter.selectedGroup == "Grammar") isGrammarCat else !isGrammarCat
            }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          visibleCategories.forEach { cat ->
            val selected = filter.selectedCategory == cat
            val count = state.categoryCounts[cat] ?: 0
            FilterChip(
              selected = selected,
              onClick = { onToggleCategory(cat) },
              label = { Text("${shortenCategoryLabel(cat)} ($count)") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            )
          }
        }

        // Live Results Summary & Reset
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text =
              buildString {
                append("Showing ${entries.size} of ${state.totalEntries}")
                if (filter.searchScope != SearchScope.ALL) append(" · ${filter.searchScope.label}")
                if (filter.sortOrder != LexiconSortOrder.INDEX) append(" · ${filter.sortOrder.label}")
              },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (filter.hasAnyFilter) {
            TextButton(
              onClick = onResetFilters,
              modifier = Modifier.testTag("lexicon_reset_filters"),
            ) {
              Icon(
                imageVector = Icons.Filled.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text("Reset")
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Results List or Empty State
      if (entries.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.SearchOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "No matching entries",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Try a different spelling, switch search scope to All, or reset your active filters.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (filter.hasAnyFilter) {
              Spacer(Modifier.height(4.dp))
              OutlinedButton(onClick = onResetFilters) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset all filters")
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().testTag("lexicon_list"),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(entries, key = { it.id }) { entry ->
            val cleanLower = entry.talamik.lowercase().removePrefix("-")
            val isHetero = cleanLower in TalamikPhonology.HETERONYM_MAP
            val isHomograph = entry.talamik.lowercase() in homographWords
            val analysis =
              remember(entry.talamik, state.useLegacyLongY) {
                TalamikPhonology.analyzeWord(entry.talamik, useLegacyLongY = state.useLegacyLongY)
              }
            LexiconEntryCard(
              entry = entry,
              ipa = analysis.ipa,
              hasCluster = analysis.hasCluster,
              isHeteronym = isHetero,
              isHomograph = isHomograph,
              onClick = { onSelectEntry(entry) },
            )
          }
        }
      }
    }
  }

  // Advanced Filters & Sort Bottom Sheet
  if (showAdvancedSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showAdvancedSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Search Filters & Sort",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          TextButton(onClick = onResetFilters) {
            Text("Clear all")
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Search In", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SearchScope.entries.forEach { scope ->
              FilterChip(
                selected = filter.searchScope == scope,
                onClick = { onScopeChange(scope) },
                label = { Text(scope.label) },
                modifier = Modifier.testTag("scope_${scope.name.lowercase()}"),
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Sort Order", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LexiconSortOrder.entries.forEach { order ->
              FilterChip(
                selected = filter.sortOrder == order,
                onClick = { onSortOrderChange(order) },
                label = { Text(order.label) },
                modifier = Modifier.testTag("sort_${order.name.lowercase()}"),
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Phonological Traits", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(
              selected = filter.onlyHeteronyms,
              onClick = onToggleHeteronyms,
              label = { Text("▽ Heteronyms (12)") },
            )
            FilterChip(
              selected = filter.onlyClusters,
              onClick = onToggleClusters,
              label = { Text("Has Cluster (CCV)") },
            )
            FilterChip(
              selected = filter.onlyHomographs,
              onClick = onToggleHomographs,
              label = { Text("Homographs") },
            )
            FilterChip(
              selected = filter.onlyContainsY,
              onClick = onToggleContainsY,
              label = { Text("Contains 'y' [ʏ]") },
            )
            FilterChip(
              selected = filter.onlyContainsJ,
              onClick = onToggleContainsJ,
              label = { Text("Contains 'j' [j]") },
            )
          }
        }

        Spacer(Modifier.height(4.dp))
        Button(
          onClick = { showAdvancedSheet = false },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_filters_button"),
        ) {
          Text("Show ${entries.size} entries")
        }
      }
    }
  }

  // Entry Detail Bottom Sheet
  val entry = state.selectedEntry
  if (entry != null) {
    EntryDetailSheet(
      entry = entry,
      heteronym = state.selectedHeteronym,
      relatedEntries = relatedEntriesFor(entry.talamik),
      useLegacyLongY = state.useLegacyLongY,
      onDismiss = { onSelectEntry(null) },
      onCopy = onCopyText,
      onTranslate = { word, mode ->
        onSelectEntry(null)
        onSendToTranslator(word, mode)
      },
    )
  }
}

@Composable
private fun LexiconEntryCard(
  entry: LexiconEntry,
  ipa: String,
  hasCluster: Boolean,
  isHeteronym: Boolean,
  isHomograph: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(16.dp),
    border =
      BorderStroke(
        1.dp,
        if (isHeteronym) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth().testTag("lexicon_entry_${entry.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = entry.talamik,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay, fontSize = 21.sp),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = ipa,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa, fontSize = 13.sp),
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Text(
          text = "#${entry.formattedId}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
      }

      Text(
        text = entry.rawMeanings,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SmallBadge(text = shortenCategoryLabel(entry.category), isSecondary = true)
        if (isHeteronym) SmallBadge(text = "▽ Stress shift", isAccent = true)
        if (hasCluster) SmallBadge(text = "CCV")
        if (isHomograph && !isHeteronym) SmallBadge(text = "Multiple senses")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryDetailSheet(
  entry: LexiconEntry,
  heteronym: HeteronymPair?,
  relatedEntries: List<LexiconEntry>,
  useLegacyLongY: Boolean,
  onDismiss: () -> Unit,
  onCopy: (String, String) -> Unit,
  onTranslate: (String, TranslationMode) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val analysis = TalamikPhonology.analyzeWord(entry.talamik, useLegacyLongY = useLegacyLongY)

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
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = entry.talamik,
              style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp),
              color = MaterialTheme.colorScheme.onSurface,
            )
            SmallBadge(text = "#${entry.formattedId}", isSecondary = true)
          }
          Text(
            text = "${analysis.ipa}   ·   ${analysis.lokuTameMarked}",
            style = IpaTextStyle,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(onClick = { onCopy("${entry.talamik} ${analysis.ipa} — ${entry.rawMeanings}", "Entry copied") }) {
          Icon(Icons.Filled.ContentCopy, contentDescription = "Copy entry")
        }
      }

      Text(
        text = "${entry.group}  /  ${entry.category}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = entry.rawMeanings,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Syllable Structure (${analysis.syllables.size})",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SyllableBreakdownRow(syllables = analysis.syllables, stressIndex = analysis.stressIndex)
      }

      if (heteronym != null) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "▽ Confirmed Stress-Shifted Heteronym",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              text = "${heteronym.baseIpa}  (${heteronym.basePos}) — ${heteronym.baseGloss}",
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${heteronym.shiftedIpa}  (${heteronym.shiftedPos}) — ${heteronym.shiftedGloss}",
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoIpa),
              color = MaterialTheme.colorScheme.onSurface,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
            Text(
              text = "${heteronym.exampleTalamik}  —  ${heteronym.exampleEnglish}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      if (relatedEntries.size > 1) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
          text = "All ${relatedEntries.size} lexicon entries spelled '${entry.talamik}'",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        relatedEntries.forEach { rel ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "#${rel.formattedId} · ${rel.rawMeanings}",
              style = MaterialTheme.typography.bodySmall,
              color =
                if (rel.id == entry.id) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
              fontWeight = if (rel.id == entry.id) FontWeight.SemiBold else FontWeight.Normal,
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = shortenCategoryLabel(rel.category),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { onTranslate(heteronym?.exampleTalamik ?: entry.talamik, TranslationMode.TL_TO_IPA) },
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("IPA Mode")
        }
        Button(
          onClick = { onTranslate(heteronym?.exampleTalamik ?: entry.talamik, TranslationMode.TL_TO_EN) },
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Translate")
        }
      }
    }
  }
}

private fun shortenCategoryLabel(category: String): String =
  when {
    category.contains("Pronouns") -> "Pronouns"
    category.contains("Tense") -> "TAM & Voice"
    category.contains("Prepositions") -> "Prepositions"
    category.contains("Conjunctions") -> "Conjunctions"
    category.contains("Questions") -> "Q & Quantifiers"
    category.contains("Numbers") -> "Numbers"
    category.contains("Nature") -> "Nature & Weather"
    category.contains("Animals") -> "Animals & Plants"
    category.contains("People") -> "People & Body"
    category.contains("Food") -> "Food & Home"
    category.contains("Core Verbs") -> "Core Verbs"
    category.contains("Cognition") -> "Emotion & Mind"
    category.contains("Adjectives") -> "Adj & Adv"
    else -> category
  }
