package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTranslationState
import com.example.data.HeteronymPair
import com.example.data.HistoryItem
import com.example.data.LexiconEntry
import com.example.data.LexiconFilterState
import com.example.data.LexiconSortOrder
import com.example.data.SearchScope
import com.example.data.TalamikAiTranslator
import com.example.data.TalamikGuideRepository
import com.example.data.TalamikPhonology
import com.example.data.TranslationMode
import com.example.data.TranslationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val VM_TAG = "TalamikViewModel"

enum class AppTab {
  TRANSLATE,
  LEXICON,
  SOUNDS,
  GUIDE,
}

data class TranslatorUiState(
  val isLoading: Boolean = true,
  val loadError: String? = null,
  val activeTab: AppTab = AppTab.TRANSLATE,
  val mode: TranslationMode = TranslationMode.TL_TO_EN,
  val inputText: String = "Talu mika loke vrali.",
  val stressOverrides: Map<Int, Boolean> = emptyMap(),
  val wordOverrides: Map<Int, String> = emptyMap(),
  val useLegacyLongY: Boolean = false,
  val showLokuTameMarks: Boolean = true,
  val result: TranslationResult? = null,
  val aiState: AiTranslationState = AiTranslationState.Idle,
  val history: List<HistoryItem> = emptyList(),
  val filterState: LexiconFilterState = LexiconFilterState(),
  val totalEntries: Int = 0,
  val categories: List<String> = emptyList(),
  val categoryCounts: Map<String, Int> = emptyMap(),
  val homographCount: Int = 0,
  val rawGuideSizeBytes: Int = 0,
  val selectedEntry: LexiconEntry? = null,
  val selectedHeteronym: HeteronymPair? = null,
)

class TalamikViewModel(application: Application) : AndroidViewModel(application) {

  private var repository: TalamikGuideRepository? = null
  private var aiTranslator: TalamikAiTranslator? = null
  private var aiJob: Job? = null
  private val _repoReady = MutableStateFlow<TalamikGuideRepository?>(null)

  private val _uiState = MutableStateFlow(TranslatorUiState())
  val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

  val filteredEntries: StateFlow<List<LexiconEntry>> =
    combine(_repoReady, _uiState) { repo, state ->
      repo?.filterEntries(state.filterState, state.useLegacyLongY).orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val homographWords: StateFlow<Set<String>> =
    combine(_repoReady) { (repo) ->
      repo?.homographWords.orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

  init {
    loadGuide()
  }

  private fun loadGuide() {
    viewModelScope.launch(Dispatchers.IO) {
      runCatching { TalamikGuideRepository.fromAssets(getApplication()) }
        .onSuccess { repo ->
          repository = repo
          aiTranslator = TalamikAiTranslator(repo.rawGuideText)
          _repoReady.value = repo
          val initial = _uiState.value
          val initialResult =
            repo.translator.translate(
              input = initial.inputText,
              mode = initial.mode,
              useLegacyLongY = initial.useLegacyLongY,
            )
          _uiState.update {
            it.copy(
              isLoading = false,
              loadError = null,
              totalEntries = repo.allEntries.size,
              categories = repo.categories,
              categoryCounts = repo.categoryCounts,
              homographCount = repo.homographWords.size,
              rawGuideSizeBytes = repo.rawGuideSizeBytes,
              result = initialResult,
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              loadError = error.localizedMessage ?: "Failed to load Talamik guide.",
            )
          }
        }
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun selectMode(mode: TranslationMode) {
    cancelAi()
    _uiState.update { state ->
      val newResult =
        repository?.translator?.translate(
          input = state.inputText,
          mode = mode,
          stressOverrides = emptyMap(),
          wordOverrides = emptyMap(),
          useLegacyLongY = state.useLegacyLongY,
        )
      state.copy(
        mode = mode,
        stressOverrides = emptyMap(),
        wordOverrides = emptyMap(),
        result = newResult,
        aiState = AiTranslationState.Idle,
      )
    }
  }

  fun swapDirection() {
    cancelAi()
    val state = _uiState.value
    val nextMode =
      when (state.mode) {
        TranslationMode.EN_TO_TL -> TranslationMode.TL_TO_EN
        TranslationMode.TL_TO_EN -> TranslationMode.EN_TO_TL
        TranslationMode.TL_TO_IPA -> TranslationMode.TL_TO_EN
      }
    val nextInput =
      if (state.mode == TranslationMode.TL_TO_IPA) state.inputText
      else {
        val aiOut = (state.aiState as? AiTranslationState.Success)?.result?.translation
        aiOut?.takeIf { it.isNotBlank() } ?: state.result?.output?.takeIf { it.isNotBlank() } ?: state.inputText
      }
    _uiState.update {
      val newResult =
        repository?.translator?.translate(
          input = nextInput,
          mode = nextMode,
          useLegacyLongY = it.useLegacyLongY,
        )
      it.copy(
        mode = nextMode,
        inputText = nextInput,
        stressOverrides = emptyMap(),
        wordOverrides = emptyMap(),
        result = newResult,
        aiState = AiTranslationState.Idle,
      )
    }
  }

  fun updateInput(newText: String) {
    cancelAi()
    _uiState.update { state ->
      val newResult =
        repository?.translator?.translate(
          input = newText,
          mode = state.mode,
          stressOverrides = emptyMap(),
          wordOverrides = emptyMap(),
          useLegacyLongY = state.useLegacyLongY,
        )
      state.copy(
        inputText = newText,
        stressOverrides = emptyMap(),
        wordOverrides = emptyMap(),
        result = newResult,
        aiState = AiTranslationState.Idle,
      )
    }
  }

  fun clearInput() = updateInput("")

  fun applyExample(text: String, mode: TranslationMode) {
    cancelAi()
    _uiState.update { state ->
      val newResult =
        if (mode == TranslationMode.TL_TO_IPA) {
          repository?.translator?.translate(
            input = text,
            mode = mode,
            useLegacyLongY = state.useLegacyLongY,
          )
        } else null
      state.copy(
        activeTab = AppTab.TRANSLATE,
        mode = mode,
        inputText = text,
        stressOverrides = emptyMap(),
        wordOverrides = emptyMap(),
        result = newResult,
        aiState = AiTranslationState.Idle,
      )
    }
    if (mode == TranslationMode.TL_TO_IPA) {
      recordHistory()
    } else {
      translateWithAi()
    }
  }

  fun translateWithAi() {
    val state = _uiState.value
    val text = state.inputText.trim()
    val service = aiTranslator
    if (text.isEmpty() || service == null) return

    aiJob?.cancel()
    _uiState.update { it.copy(aiState = AiTranslationState.Loading) }
    aiJob =
      viewModelScope.launch {
        try {
          val draftForIpaOnly =
            if (state.mode == TranslationMode.TL_TO_IPA) state.result?.output else null
          val aiResult =
            service.translate(
              input = text,
              mode = state.mode,
              useLegacyLongY = state.useLegacyLongY,
              draftOutput = draftForIpaOnly,
            )
          _uiState.update { it.copy(aiState = AiTranslationState.Success(aiResult)) }
          val historyItem =
            HistoryItem(
              id = System.nanoTime(),
              mode = state.mode,
              input = text,
              output = aiResult.translation,
              ipaOutput = aiResult.ipa,
            )
          _uiState.update { curr ->
            curr.copy(history = (listOf(historyItem) + curr.history.filterNot { it.input == text && it.mode == state.mode }).take(12))
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(VM_TAG, "Translation timed out", e)
          _uiState.update {
            it.copy(aiState = AiTranslationState.Error("Translation timed out. Please try again."))
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(VM_TAG, "Translation failed", e)
          _uiState.update {
            it.copy(
              aiState =
                AiTranslationState.Error(
                  e.localizedMessage ?: "Translation failed. Check connection and try again."
                )
            )
          }
        }
      }
  }

  fun clearAiResult() {
    cancelAi()
    _uiState.update { it.copy(aiState = AiTranslationState.Idle) }
  }

  private fun cancelAi() {
    aiJob?.cancel()
    aiJob = null
  }

  fun toggleTokenStress(tokenIndex: Int, currentIsVerbStress: Boolean) {
    _uiState.update { state ->
      val updatedOverrides = state.stressOverrides.toMutableMap()
      updatedOverrides[tokenIndex] = !currentIsVerbStress
      val updatedWordOverrides = state.wordOverrides.toMutableMap().apply { remove(tokenIndex) }
      val newResult =
        repository?.translator?.translate(
          input = state.inputText,
          mode = state.mode,
          stressOverrides = updatedOverrides,
          wordOverrides = updatedWordOverrides,
          useLegacyLongY = state.useLegacyLongY,
        )
      state.copy(
        stressOverrides = updatedOverrides,
        wordOverrides = updatedWordOverrides,
        result = newResult,
      )
    }
  }

  fun selectTokenAlternative(tokenIndex: Int, replacement: String, isVerbStress: Boolean? = null) {
    _uiState.update { state ->
      val updatedWordOverrides = state.wordOverrides.toMutableMap()
      val updatedStressOverrides = state.stressOverrides.toMutableMap()
      if (state.mode == TranslationMode.TL_TO_IPA && isVerbStress != null) {
        updatedStressOverrides[tokenIndex] = isVerbStress
      } else {
        updatedWordOverrides[tokenIndex] = replacement
        if (isVerbStress != null) {
          updatedStressOverrides[tokenIndex] = isVerbStress
        }
      }
      val newResult =
        repository?.translator?.translate(
          input = state.inputText,
          mode = state.mode,
          stressOverrides = updatedStressOverrides,
          wordOverrides = updatedWordOverrides,
          useLegacyLongY = state.useLegacyLongY,
        )
      state.copy(
        wordOverrides = updatedWordOverrides,
        stressOverrides = updatedStressOverrides,
        result = newResult,
      )
    }
  }

  fun toggleLegacyLongY() {
    _uiState.update { state ->
      val next = !state.useLegacyLongY
      val newResult =
        repository?.translator?.translate(
          input = state.inputText,
          mode = state.mode,
          stressOverrides = state.stressOverrides,
          wordOverrides = state.wordOverrides,
          useLegacyLongY = next,
        )
      state.copy(useLegacyLongY = next, result = newResult)
    }
  }

  fun toggleLokuTameMarks() {
    _uiState.update { it.copy(showLokuTameMarks = !it.showLokuTameMarks) }
  }

  fun recordHistory() {
    val state = _uiState.value
    val outputText: String
    val ipaText: String
    if (state.mode == TranslationMode.TL_TO_IPA) {
      val result = state.result ?: return
      outputText = result.output.trim()
      ipaText = result.ipaOutput.trim()
    } else {
      val aiRes = (state.aiState as? AiTranslationState.Success)?.result ?: return
      outputText = aiRes.translation.trim()
      ipaText = aiRes.ipa.trim()
    }
    if (state.inputText.isBlank() || outputText.isBlank()) return
    val existing = state.history.firstOrNull { it.input == state.inputText && it.mode == state.mode }
    if (existing != null) return
    val item =
      HistoryItem(
        id = System.nanoTime(),
        mode = state.mode,
        input = state.inputText.trim(),
        output = outputText,
        ipaOutput = ipaText,
      )
    _uiState.update { it.copy(history = (listOf(item) + it.history).take(12)) }
  }

  fun restoreHistory(item: HistoryItem) {
    applyExample(item.input, item.mode)
  }

  fun clearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  // ---- Dictionary / Lexicon Search & Filter actions ----

  fun updateLexiconQuery(query: String) {
    _uiState.update { it.copy(filterState = it.filterState.copy(query = query)) }
  }

  fun updateSearchScope(scope: SearchScope) {
    _uiState.update { it.copy(filterState = it.filterState.copy(searchScope = scope)) }
  }

  fun toggleGroupFilter(group: String?) {
    _uiState.update { state ->
      val next = if (state.filterState.selectedGroup == group) null else group
      // Reset category if it doesn't belong to newly picked group
      val cat =
        if (next != null && state.filterState.selectedCategory != null) {
          val matchesGroup =
            repository?.allEntries?.any {
              it.group.equals(next, true) && it.category.equals(state.filterState.selectedCategory, true)
            } == true
          if (matchesGroup) state.filterState.selectedCategory else null
        } else state.filterState.selectedCategory
      state.copy(filterState = state.filterState.copy(selectedGroup = next, selectedCategory = cat))
    }
  }

  fun toggleCategoryFilter(category: String?) {
    _uiState.update { state ->
      val next = if (state.filterState.selectedCategory == category) null else category
      state.copy(filterState = state.filterState.copy(selectedCategory = next))
    }
  }

  fun toggleOnlyHeteronyms() {
    _uiState.update {
      it.copy(filterState = it.filterState.copy(onlyHeteronyms = !it.filterState.onlyHeteronyms))
    }
  }

  fun toggleOnlyClusters() {
    _uiState.update {
      it.copy(filterState = it.filterState.copy(onlyClusters = !it.filterState.onlyClusters))
    }
  }

  fun toggleOnlyHomographs() {
    _uiState.update {
      it.copy(filterState = it.filterState.copy(onlyHomographs = !it.filterState.onlyHomographs))
    }
  }

  fun toggleOnlyContainsY() {
    _uiState.update {
      it.copy(filterState = it.filterState.copy(onlyContainsY = !it.filterState.onlyContainsY))
    }
  }

  fun toggleOnlyContainsJ() {
    _uiState.update {
      it.copy(filterState = it.filterState.copy(onlyContainsJ = !it.filterState.onlyContainsJ))
    }
  }

  fun updateSortOrder(order: LexiconSortOrder) {
    _uiState.update { it.copy(filterState = it.filterState.copy(sortOrder = order)) }
  }

  fun resetLexiconFilters() {
    _uiState.update { it.copy(filterState = LexiconFilterState()) }
  }

  fun selectEntry(entry: LexiconEntry?) {
    val hetero = entry?.let { TalamikPhonology.HETERONYM_MAP[it.talamik.lowercase().removePrefix("-")] }
    _uiState.update { it.copy(selectedEntry = entry, selectedHeteronym = hetero) }
  }

  fun relatedEntriesFor(word: String): List<LexiconEntry> {
    return repository?.entriesByWord?.get(word.lowercase()).orEmpty()
  }
}
