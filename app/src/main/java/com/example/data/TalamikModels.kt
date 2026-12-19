package com.example.data

enum class TranslationMode(val shortLabel: String, val fullLabel: String, val sourceLabel: String, val targetLabel: String) {
  EN_TO_TL("EN → TL", "English to Talamik", "English", "Talamik"),
  TL_TO_EN("TL → EN", "Talamik to English", "Talamik", "English"),
  TL_TO_IPA("TL → IPA", "Talamik to IPA", "Talamik", "IPA Phonetics"),
}

data class LexiconEntry(
  val id: Int,
  val group: String,
  val category: String,
  val talamik: String,
  val rawMeanings: String,
  val meaningList: List<String>,
  val isAffix: Boolean = talamik.startsWith("-"),
) {
  val primaryMeaning: String
    get() = meaningList.firstOrNull() ?: rawMeanings

  val formattedId: String
    get() = id.toString().padStart(3, '0')
}

data class HeteronymPair(
  val word: String,
  val baseIpa: String,
  val basePos: String,
  val baseGloss: String,
  val shiftedIpa: String,
  val shiftedPos: String,
  val shiftedGloss: String,
  val exampleTalamik: String,
  val exampleEnglish: String,
)

data class PhonotacticWarning(
  val word: String,
  val message: String,
)

data class WordPhonology(
  val original: String,
  val cleanLower: String,
  val syllables: List<String>,
  val stressIndex: Int,
  val isStressShifted: Boolean,
  val stressSource: String, // "default penultimate", "verb final stress", "explicit capitalization", "single syllable"
  val ipa: String,
  val lokuTameMarked: String,
  val warnings: List<PhonotacticWarning>,
  val hasCluster: Boolean,
  val hasY: Boolean,
  val hasJ: Boolean,
)

data class TokenAlternative(
  val label: String,
  val word: String,
  val category: String,
  val entryId: Int? = null,
  val isVerbStress: Boolean = false,
)

data class TranslatedToken(
  val index: Int,
  val sourceText: String,
  val outputText: String,
  val ipa: String = "",
  val lokuTameMarked: String = "",
  val roleTag: String = "",
  val category: String = "",
  val alternatives: List<TokenAlternative> = emptyList(),
  val isHeteronym: Boolean = false,
  val isVerbStress: Boolean = false,
  val isUnknown: Boolean = false,
  val isPunctuation: Boolean = false,
  val stressNote: String = "",
  val syllableBreakdown: List<String> = emptyList(),
  val stressIndex: Int = 0,
  val entryId: Int? = null,
)

data class TranslationResult(
  val mode: TranslationMode,
  val input: String,
  val output: String,
  val ipaOutput: String,
  val lokuTameOutput: String,
  val tokens: List<TranslatedToken>,
  val warnings: List<PhonotacticWarning>,
  val grammarNotes: List<String>,
)

data class HistoryItem(
  val id: Long,
  val mode: TranslationMode,
  val input: String,
  val output: String,
  val ipaOutput: String,
)

data class ExamplePhrase(
  val label: String,
  val text: String,
  val mode: TranslationMode,
  val gloss: String,
)

enum class SearchScope(val label: String) {
  ALL("All"),
  TALAMIK("Talamik"),
  ENGLISH("English"),
  IPA("IPA"),
}

enum class LexiconSortOrder(val label: String) {
  INDEX("#001–500"),
  TALAMIK_ASC("Talamik A–Z"),
  ENGLISH_ASC("English A–Z"),
  SYLLABLES("Syllables"),
}

data class LexiconFilterState(
  val query: String = "",
  val searchScope: SearchScope = SearchScope.ALL,
  val selectedGroup: String? = null, // "Grammar", "Vocabulary"
  val selectedCategory: String? = null,
  val onlyHeteronyms: Boolean = false,
  val onlyClusters: Boolean = false,
  val onlyHomographs: Boolean = false,
  val onlyContainsY: Boolean = false,
  val onlyContainsJ: Boolean = false,
  val sortOrder: LexiconSortOrder = LexiconSortOrder.INDEX,
) {
  val activeFilterCount: Int
    get() =
      (if (selectedGroup != null) 1 else 0) +
        (if (selectedCategory != null) 1 else 0) +
        (if (onlyHeteronyms) 1 else 0) +
        (if (onlyClusters) 1 else 0) +
        (if (onlyHomographs) 1 else 0) +
        (if (onlyContainsY) 1 else 0) +
        (if (onlyContainsJ) 1 else 0) +
        (if (searchScope != SearchScope.ALL) 1 else 0) +
        (if (sortOrder != LexiconSortOrder.INDEX) 1 else 0)

  val hasAnyFilter: Boolean
    get() = query.isNotBlank() || activeFilterCount > 0
}

data class GrammarSection(
  val id: String,
  val number: String,
  val title: String,
  val subtitle: String,
  val points: List<GrammarPoint>,
)

data class GrammarPoint(
  val heading: String,
  val detail: String,
  val example: String? = null,
  val badge: String? = null,
)
