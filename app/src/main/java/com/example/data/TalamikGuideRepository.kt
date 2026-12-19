package com.example.data

import android.content.Context
import com.example.util.GuideFileExporter

class TalamikGuideRepository(
  private val entries: List<LexiconEntry>,
  val rawGuideSizeBytes: Int = 0,
  val rawGuideText: String = "",
) {

  val allEntries: List<LexiconEntry> = entries

  val entriesByWord: Map<String, List<LexiconEntry>> =
    entries.groupBy { it.talamik.lowercase() }

  val categories: List<String> =
    entries.map { it.category }.distinct()

  val groups: List<String> =
    entries.map { it.group }.distinct()

  val homographWords: Set<String> =
    entriesByWord.filter { it.value.size > 1 }.keys

  val categoryCounts: Map<String, Int> =
    entries.groupingBy { it.category }.eachCount()

  val translator: TalamikTranslator = TalamikTranslator(entries)

  fun filterEntries(state: LexiconFilterState, useLegacyLongY: Boolean = false): List<LexiconEntry> {
    val q = state.query.trim().lowercase()
    val filtered =
      entries.filter { entry ->
        if (state.selectedGroup != null && !entry.group.equals(state.selectedGroup, ignoreCase = true)) {
          return@filter false
        }
        if (state.selectedCategory != null && !entry.category.equals(state.selectedCategory, ignoreCase = true)) {
          return@filter false
        }
        val cleanWord = entry.talamik.lowercase().removePrefix("-")
        if (state.onlyHeteronyms && cleanWord !in TalamikPhonology.HETERONYM_MAP) {
          return@filter false
        }
        if (state.onlyClusters && !TalamikPhonology.hasValidCluster(cleanWord)) {
          return@filter false
        }
        if (state.onlyHomographs && entry.talamik.lowercase() !in homographWords) {
          return@filter false
        }
        if (state.onlyContainsY && 'y' !in cleanWord) {
          return@filter false
        }
        if (state.onlyContainsJ && 'j' !in cleanWord) {
          return@filter false
        }
        if (q.isEmpty()) return@filter true

        val ipa = TalamikPhonology.analyzeWord(entry.talamik, useLegacyLongY = useLegacyLongY).ipa.lowercase()
        val hetero = TalamikPhonology.HETERONYM_MAP[cleanWord]
        val heteroText =
          hetero?.let {
            "${it.baseIpa} ${it.shiftedIpa} ${it.exampleTalamik} ${it.exampleEnglish}".lowercase()
          }.orEmpty()

        when (state.searchScope) {
          SearchScope.ALL ->
            entry.talamik.lowercase().contains(q) ||
              entry.rawMeanings.lowercase().contains(q) ||
              entry.category.lowercase().contains(q) ||
              entry.formattedId.contains(q) ||
              ipa.contains(q) ||
              heteroText.contains(q)
          SearchScope.TALAMIK ->
            entry.talamik.lowercase().contains(q) || entry.formattedId == q
          SearchScope.ENGLISH ->
            entry.rawMeanings.lowercase().contains(q) ||
              (hetero?.exampleEnglish?.lowercase()?.contains(q) == true)
          SearchScope.IPA ->
            ipa.contains(q) || (hetero?.let { "${it.baseIpa} ${it.shiftedIpa}".lowercase().contains(q) } == true)
        }
      }

    return when (state.sortOrder) {
      LexiconSortOrder.INDEX -> filtered.sortedBy { it.id }
      LexiconSortOrder.TALAMIK_ASC -> filtered.sortedWith(compareBy({ it.talamik.lowercase().removePrefix("-") }, { it.id }))
      LexiconSortOrder.ENGLISH_ASC -> filtered.sortedWith(compareBy({ it.primaryMeaning.lowercase().removePrefix("to ").trim() }, { it.id }))
      LexiconSortOrder.SYLLABLES ->
        filtered.sortedWith(
          compareBy(
            { TalamikPhonology.syllabify(it.talamik).size },
            { it.talamik.lowercase().removePrefix("-") },
            { it.id },
          )
        )
    }
  }

  companion object {
    private val LEXICON_LINE_REGEX =
      Regex("""^(\d{3})\.\s+\[([^/\]]+?)\s*/\s*([^\]]+?)\]\s+(\S+)\s+—\s+(.+)$""")

    fun fromAssets(context: Context): TalamikGuideRepository {
      val bytes = GuideFileExporter.readGuideBytes(context)
      val text = bytes.toString(Charsets.UTF_8)
      return TalamikGuideRepository(
        entries = parseLexiconFromText(text),
        rawGuideSizeBytes = bytes.size,
        rawGuideText = text,
      )
    }

    fun parseLexiconFromText(fullText: String): List<LexiconEntry> {
      val results = mutableListOf<LexiconEntry>()
      for (line in fullText.lineSequence()) {
        val match = LEXICON_LINE_REGEX.matchEntire(line.trim()) ?: continue
        val id = match.groupValues[1].toIntOrNull() ?: continue
        val group = match.groupValues[2].trim()
        val category = match.groupValues[3].trim()
        val talamik = match.groupValues[4].trim()
        val rawMeanings = match.groupValues[5].trim()
        val meaningList =
          rawMeanings
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        results.add(
          LexiconEntry(
            id = id,
            group = group,
            category = category,
            talamik = talamik,
            rawMeanings = rawMeanings,
            meaningList = meaningList,
          )
        )
      }
      return results
    }

    val EXAMPLE_PHRASES: List<ExamplePhrase> =
      listOf(
        ExamplePhrase("Hawk sings", "Talu mika loke vrali.", TranslationMode.TL_TO_EN, "SVOA"),
        ExamplePhrase("Passive", "Mikate vrali ko talu.", TranslationMode.TL_TO_EN, "V-te + ko"),
        ExamplePhrase("Question", "Talu mika loke li?", TranslationMode.TL_TO_EN, "Yes/No li"),
        ExamplePhrase("Negation", "Talu kume mika loke.", TranslationMode.TL_TO_EN, "kume"),
        ExamplePhrase("EN → TL", "The hawk sings a song swiftly.", TranslationMode.EN_TO_TL, "SVOA"),
        ExamplePhrase("Possessive", "my song", TranslationMode.EN_TO_TL, "N + mine"),
        ExamplePhrase("Future Q", "Does the hawk sing a song?", TranslationMode.EN_TO_TL, "Yes/No"),
        ExamplePhrase("Heteronym", "TAme taME kile.", TranslationMode.TL_TO_IPA, "Stress shift"),
        ExamplePhrase("Read seed", "Kyma kaME KAme.", TranslationMode.TL_TO_IPA, "kaME vs KAme"),
        ExamplePhrase("Bright eye", "FLAmi lume flaMI.", TranslationMode.TL_TO_IPA, "flaMI"),
        ExamplePhrase("Clusters", "sjweli zjwali flote vrali", TranslationMode.TL_TO_IPA, "CCV"),
      )

    val GRAMMAR_SECTIONS: List<GrammarSection> =
      listOf(
        GrammarSection(
          id = "phonology",
          number = "I",
          title = "Sound System & Phonology",
          subtitle = "23 letters, 6 full vowels, and December 2026 updates",
          points =
            listOf(
              GrammarPoint(
                heading = "Alphabet (23 letters)",
                detail = "a, b, d, e, f, g, h, i, k, l, m, n, o, p, r, s, t, u, v, w, y, j, z. Letters c, q, and x are excluded. Core lexicon favors t, k, m, and l.",
                example = "Talamike · lokime · makile",
              ),
              GrammarPoint(
                heading = "Vowel Y (Dec 2026 update)",
                detail = "Short, more open I combining I and U — a single vowel transcribed [ʏ] in confirmed examples (superseding the earlier [ɪː] description). Word-final 'y' is strictly forbidden.",
                example = "tyma [ˈtʏ.ma] · kyma [ˈkʏ.ma]",
                badge = "Updated",
              ),
              GrammarPoint(
                heading = "Consonant J",
                detail = "Pronounced like English 'y' [j] (palatal approximant). Can appear word-initially or after fricatives.",
                example = "jomi · zjomi · sjweli",
              ),
              GrammarPoint(
                heading = "Vowel Dissimilation",
                detail = "When two adjacent syllables share the exact same vowel, the second vowel mutates to 'e'. Applies across roots and derivations.",
                example = "taka → take · mulu → mule · loko → loke",
              ),
              GrammarPoint(
                heading = "Unreduced Vowels & Stress",
                detail = "Default stress is penultimate (second-to-last syllable). Unstressed vowels retain full crisp quality; stress raises pitch and slightly increases volume.",
                example = "ta-LA-mi-ke · lo-KI-me",
              ),
            ),
        ),
        GrammarSection(
          id = "script",
          number = "II",
          title = "Syllables & Loku-Tame Script",
          subtitle = "CV top-bar connections, clusters, and voicing dots",
          points =
            listOf(
              GrammarPoint(
                heading = "Allowed Consonant Clusters",
                detail = "Only Fricative (f, v, s, z — excluding h) + Approximant (l, r, w, j) clusters are permitted. Attested lexicon words also include sjw- and zjw- onsets.",
                example = "flote · vrali · sweli · zjomi · sjweli",
              ),
              GrammarPoint(
                heading = "Top-Bar CV Script",
                detail = "Consonants connect to vowels through their top bars. In a fricative–approximant cluster, the approximant sits slightly to the right and above the fricative.",
              ),
              GrammarPoint(
                heading = "Voicing Dots & Liquid Shapes",
                detail = "Dots on consonants indicate voicing. L uses two strokes and one dot. W and J have flowing glyph shapes reflecting their liquid sound quality.",
              ),
              GrammarPoint(
                heading = "Superscript ▽ Stress Mark",
                detail = "A superscript downward triangle (▽) marks the stressed syllable when stress needs to be written explicitly (such as poetry, tongue twisters, or ambiguous heteronyms).",
                example = "▽tame (water) vs ta▽me (to write)",
                badge = "▽",
              ),
            ),
        ),
        GrammarSection(
          id = "syntax",
          number = "III",
          title = "Word Order & Syntax",
          subtitle = "SVO baseline with flexible focus and clean passives",
          points =
            listOf(
              GrammarPoint(
                heading = "SV & SVO",
                detail = "Intransitive clauses follow Subject + Verb. Transitive clauses follow Subject + Verb + Object.",
                example = "Talu mika loke. — The hawk sings a song.",
              ),
              GrammarPoint(
                heading = "SVA & SVOA",
                detail = "Adverbs follow the verb (or verb + object). The same lexical roots serve as both adjectives and adverbs.",
                example = "Talu mika loke vrali. — The hawk sings a song swiftly.",
              ),
              GrammarPoint(
                heading = "Passive Voice (V-te ko S)",
                detail = "Suffix -te turns the verb into a passive action noun; particle 'ko' marks the agent ('by'). Adverbs follow V-te, and tense precedes V-te.",
                example = "Mikate vrali ko talu. — Singing is swiftly done by the hawk.",
              ),
              GrammarPoint(
                heading = "Adjectives & Possession",
                detail = "Adjectives follow the noun they modify. Possessive pronouns (mine, tune, kane) or preposition 'te' (of) follow the possessed noun.",
                example = "talu tako (big hawk) · loke mine (my song) · loke te talu",
              ),
            ),
        ),
        GrammarSection(
          id = "morphology",
          number = "IV",
          title = "Particles & Morphology",
          subtitle = "Gender-neutral, uninflected verbs, and pre-verbal TAM",
          points =
            listOf(
              GrammarPoint(
                heading = "No Grammatical Gender",
                detail = "Nouns, pronouns, adjectives, and verbs carry zero grammatical gender. 'ka' covers he/she/it/they.",
                example = "ka · kale · kane",
              ),
              GrammarPoint(
                heading = "Tense, Aspect & Mood",
                detail = "Uninflected verbs take pre-verbal markers: tako (past), unmarked (present), myla (future), kalo (progressive), tyma (perfect), lyka (habitual), mika (immediate future), tali (can), mote (must), keli (may), flami (want), sweli (should), vrali (imperative), zjali (would), kame (might), tyke (truly).",
                example = "Talu tako mika. · Talu myla mika.",
              ),
              GrammarPoint(
                heading = "Negation & Questions",
                detail = "Place 'kume' before the verb (or before tense particle) to negate. Add sentence-final 'li' for yes/no questions without changing word order. Wh-words stay in-situ or front for focus.",
                example = "Talu kume mika loke. · Talu mika loke li? · Talu mika kime?",
              ),
              GrammarPoint(
                heading = "Ordinals (-te)",
                detail = "Suffix -te attaches to cardinal numbers, reusing the nominalizing/participial suffix.",
                example = "tami → tamite (first) · tame → tamete (second)",
              ),
            ),
        ),
      )
  }
}
