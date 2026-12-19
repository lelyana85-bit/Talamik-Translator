package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.TalamikViewModel
import com.example.ui.components.SmallBadge
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LexiconScreen
import com.example.ui.screens.PronunciationScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.theme.FrauncesDisplay
import com.example.ui.theme.TalamikTheme
import com.example.util.GuideFileExporter
import com.example.util.configureAppCheck
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      TalamikTheme {
        TalamikApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TalamikApp(viewModel: TalamikViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val filteredEntries by viewModel.filteredEntries.collectAsStateWithLifecycle()
  val homographWords by viewModel.homographWords.collectAsStateWithLifecycle()

  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun showMessage(message: String) {
    scope.launch {
      snackbarHostState.showSnackbar(message)
    }
  }

  val saveDocumentLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument(GuideFileExporter.MIME_TYPE)
    ) { uri ->
      if (uri != null) {
        GuideFileExporter.writeToUri(context, uri)
          .onSuccess { showMessage(it) }
          .onFailure { showMessage(it.localizedMessage ?: "Could not save file.") }
      }
    }

  val onSaveToDownloads: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      GuideFileExporter.saveToDownloads(context)
        .onSuccess { showMessage(it) }
        .onFailure {
          // Graceful fallback to SAF picker if MediaStore fails
          saveDocumentLauncher.launch(GuideFileExporter.DISPLAY_FILENAME)
        }
    } else {
      saveDocumentLauncher.launch(GuideFileExporter.DISPLAY_FILENAME)
    }
  }

  val onSaveAs: () -> Unit = {
    saveDocumentLauncher.launch(GuideFileExporter.DISPLAY_FILENAME)
  }

  val onShareGuide: () -> Unit = {
    GuideFileExporter.shareGuideFile(context)
      .onFailure { showMessage(it.localizedMessage ?: "Could not share guide file.") }
  }

  val onCopyText: (String, String) -> Unit = { text, msg ->
    clipboardManager.setText(AnnotatedString(text))
    showMessage(msg)
  }

  val onShareText: (String) -> Unit = { payload ->
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, payload)
      }
    context.startActivity(Intent.createChooser(intent, "Share Talamik translation"))
  }

  // Handle back press on secondary tabs to return to Translate
  BackHandler(enabled = state.activeTab != AppTab.TRANSLATE) {
    viewModel.selectTab(AppTab.TRANSLATE)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.titleLarge.copy(fontFamily = FrauncesDisplay),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                SmallBadge(
                  text = stringResource(R.string.in_development_badge),
                  isAccent = true,
                  modifier = Modifier.testTag("in_dev_header_badge"),
                )
              }
              Text(
                text =
                  when (state.activeTab) {
                    AppTab.TRANSLATE -> state.mode.fullLabel
                    AppTab.LEXICON -> "${state.totalEntries}-entry dictionary"
                    AppTab.SOUNDS -> "IPA reference & script"
                    AppTab.GUIDE -> "Grammar & Loku-Tame guide"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          actions = {
            IconButton(
              onClick = onSaveToDownloads,
              modifier = Modifier.testTag("topbar_download_guide_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = stringResource(R.string.download_guide),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp,
          ) {
            AppTab.entries.forEach { tab ->
              val selected = state.activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector =
                      when (tab) {
                        AppTab.TRANSLATE -> if (selected) Icons.Filled.Translate else Icons.Outlined.Translate
                        AppTab.LEXICON -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                        AppTab.SOUNDS -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
                        AppTab.GUIDE -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
                      },
                    contentDescription = tabLabel(tab),
                  )
                },
                label = { Text(tabLabel(tab)) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          ) {
            Spacer(Modifier.size(12.dp))
            AppTab.entries.forEach { tab ->
              val selected = state.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector =
                      when (tab) {
                        AppTab.TRANSLATE -> if (selected) Icons.Filled.Translate else Icons.Outlined.Translate
                        AppTab.LEXICON -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                        AppTab.SOUNDS -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
                        AppTab.GUIDE -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
                      },
                    contentDescription = tabLabel(tab),
                  )
                },
                label = { Text(tabLabel(tab)) },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when {
            state.isLoading -> {
              Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(12.dp))
                Text(
                  text = "Loading Talamik lexicon…",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            state.loadError != null -> {
              Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = state.loadError ?: "Unable to load guide",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.error,
                )
              }
            }
            state.activeTab == AppTab.TRANSLATE -> {
              TranslatorScreen(
                state = state,
                onSelectMode = viewModel::selectMode,
                onSwapDirection = viewModel::swapDirection,
                onInputChange = viewModel::updateInput,
                onClearInput = viewModel::clearInput,
                onApplyExample = viewModel::applyExample,
                onSelectAlternative = viewModel::selectTokenAlternative,
                onToggleStress = viewModel::toggleTokenStress,
                onToggleLegacyY = viewModel::toggleLegacyLongY,
                onToggleLokuMarks = viewModel::toggleLokuTameMarks,
                onSaveHistory = {
                  viewModel.recordHistory()
                  showMessage("Saved to recent translations")
                },
                onRestoreHistory = viewModel::restoreHistory,
                onClearHistory = viewModel::clearHistory,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onJumpToGuide = { viewModel.selectTab(AppTab.GUIDE) },
                onTranslateWithAi = viewModel::translateWithAi,
                onDismissAi = viewModel::clearAiResult,
              )
            }
            state.activeTab == AppTab.LEXICON -> {
              LexiconScreen(
                state = state,
                entries = filteredEntries,
                homographWords = homographWords,
                onQueryChange = viewModel::updateLexiconQuery,
                onScopeChange = viewModel::updateSearchScope,
                onToggleGroup = viewModel::toggleGroupFilter,
                onToggleCategory = viewModel::toggleCategoryFilter,
                onToggleHeteronyms = viewModel::toggleOnlyHeteronyms,
                onToggleClusters = viewModel::toggleOnlyClusters,
                onToggleHomographs = viewModel::toggleOnlyHomographs,
                onToggleContainsY = viewModel::toggleOnlyContainsY,
                onToggleContainsJ = viewModel::toggleOnlyContainsJ,
                onSortOrderChange = viewModel::updateSortOrder,
                onResetFilters = viewModel::resetLexiconFilters,
                onSelectEntry = viewModel::selectEntry,
                relatedEntriesFor = viewModel::relatedEntriesFor,
                onSendToTranslator = viewModel::applyExample,
                onCopyText = onCopyText,
              )
            }
            state.activeTab == AppTab.SOUNDS -> {
              PronunciationScreen(
                useLegacyLongY = state.useLegacyLongY,
                onTryInTranslator = viewModel::applyExample,
                onCopyText = onCopyText,
              )
            }
            state.activeTab == AppTab.GUIDE -> {
              GuideScreen(
                state = state,
                onSaveToDownloads = onSaveToDownloads,
                onSaveAs = onSaveAs,
                onShareFile = onShareGuide,
                onToggleLegacyY = viewModel::toggleLegacyLongY,
                onTryExample = viewModel::applyExample,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun tabLabel(tab: AppTab): String =
  when (tab) {
    AppTab.TRANSLATE -> stringResource(R.string.nav_translate)
    AppTab.LEXICON -> stringResource(R.string.nav_lexicon)
    AppTab.SOUNDS -> stringResource(R.string.nav_sounds)
    AppTab.GUIDE -> stringResource(R.string.nav_guide)
  }
