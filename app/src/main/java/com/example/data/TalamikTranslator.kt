package com.example.data

class TalamikTranslator(private val entries: List<LexiconEntry>) {

  private val byTalamik: Map<String, List<LexiconEntry>> =
    entries.groupBy { it.talamik.lowercase() }

  private val byEnglishExact: Map<String, List<LexiconEntry>>
  private val byEnglishVerbStem: Map<String, List<LexiconEntry>>

  private val tenseMoodParticles =
    setOf(
      "tako", "myla", "kalo", "tyma", "lyka", "mika",
      "tali", "mote", "keli", "flami", "sweli", "vrali", "zjali", "kame", "tyke",
    )

  private val particleGlosses =
    mapOf(
      "tako" to "[past]",
      "myla" to "[will]",
      "kalo" to "[ongoing]",
      "tyma" to "[have done]",
      "lyka" to "[usually]",
      "mika" to "[about to]",
      "kume" to "not",
      "tali" to "can",
      "mote" to "must",
      "keli" to "may",
      "flami" to "want to",
      "sweli" to "should",
      "vrali" to "let's",
      "zjali" to "would",
      "kame" to "might",
      "tyke" to "truly",
      "ko" to "by",
      "li" to "?",
    )

  private val englishPronouns =
    mapOf(
      "i" to "mi", "me" to "mi",
      "you" to "tu",
      "he" to "ka", "him" to "ka", "she" to "ka", "her" to "ka", "it" to "ka", "they" to "ka",
      "we" to "mile", "us" to "mile",
      "them" to "kale",
      "my" to "mine", "mine" to "mine",
      "your" to "tune", "yours" to "tune",
      "their" to "kane", "theirs" to "kane", "its" to "kane", "his" to "kane",
      "this" to "tame", "that" to "kome", "these" to "tameli", "those" to "komeli",
      "who" to "kima", "what" to "kime", "where" to "kulo", "when" to "kuta",
      "why" to "kule", "how" to "kumi",
      "someone" to "tika", "anyone" to "tika", "something" to "tike", "anything" to "tike",
      "nothing" to "kume", "none" to "kume",
    )

  private val englishPossessives = setOf("my", "your", "their", "its", "his", "her")

  private val englishArticles = setOf("a", "an", "the")

  private val englishOrdinals =
    mapOf(
      "first" to "tamite", "1st" to "tamite",
      "second" to "tamete", "2nd" to "tamete",
      "third" to "talute", "3rd" to "talute",
      "fourth" to "kalute", "4th" to "kalute",
      "fifth" to "malute", "5th" to "malute",
      "sixth" to "lamute", "6th" to "lamute",
      "seventh" to "tylate", "7th" to "tylate",
      "eighth" to "kylate", "8th" to "kylate",
      "ninth" to "mylate", "9th" to "mylate",
      "zeroth" to "kumete", "0th" to "kumete",
    )

  private val englishNumbers =
    mapOf(
      "zero" to "kume", "0" to "kume",
      "one" to "tami", "1" to "tami",
      "two" to "tame", "2" to "tame",
      "three" to "talu", "3" to "talu",
      "four" to "kalu", "4" to "kalu",
      "five" to "malu", "5" to "malu",
      "six" to "lamu", "6" to "lamu",
      "seven" to "tyla", "7" to "tyla",
      "eight" to "kyla", "8" to "kyla",
      "nine" to "myla", "9" to "myla",
    )

  private val irregularVerbs =
    mapOf(
      "sang" to "sing", "sung" to "sing", "singing" to "sing",
      "wrote" to "write", "written" to "write", "writing" to "write",
      "read" to "read", "reading" to "read",
      "built" to "build", "building" to "build",
      "ran" to "run", "running" to "run",
      "saw" to "see", "seen" to "see", "seeing" to "see",
      "ate" to "eat", "eaten" to "eat", "eating" to "eat",
      "drank" to "drink", "drunk" to "drink", "drinking" to "drink",
      "spoke" to "speak", "spoken" to "speak", "speaking" to "speak",
      "took" to "take", "taken" to "take", "taking" to "take",
      "gave" to "give", "given" to "give", "giving" to "give",
      "held" to "hold", "holding" to "hold",
      "flew" to "fly", "flown" to "fly", "flying" to "fly",
      "swam" to "swim", "swum" to "swim", "swimming" to "swim",
      "met" to "meet", "meeting" to "meet",
      "hid" to "hide", "hidden" to "hide", "hiding" to "hide",
      "shone" to "shine", "shining" to "shine",
      "slept" to "sleep", "sleeping" to "sleep",
      "woke" to "wake", "woken" to "wake", "waking" to "wake",
      "sat" to "sit", "sitting" to "sit",
      "stood" to "stand", "standing" to "stand",
      "threw" to "throw", "thrown" to "throw", "throwing" to "throw",
      "caught" to "catch", "catching" to "catch",
      "dug" to "dig", "digging" to "dig",
      "drew" to "draw", "drawn" to "draw", "drawing" to "draw",
      "bought" to "buy", "buying" to "buy",
      "sold" to "sell", "selling" to "sell",
      "broke" to "break", "broken" to "break", "breaking" to "break",
      "began" to "begin", "begun" to "begin", "beginning" to "begin",
      "fell" to "fall", "fallen" to "fall", "falling" to "fall",
      "cut" to "cut", "cutting" to "cut",
      "wept" to "cry", "cried" to "cry",
      "flowed" to "flow", "flowing" to "flow",
      "echoed" to "echo", "echoing" to "echo",
      "leapt" to "leap", "leaped" to "leap",
    )

  private val irregularPastSet =
    setOf(
      "sang", "wrote", "built", "ran", "saw", "ate", "drank", "spoke", "took", "gave", "held",
      "flew", "swam", "met", "hid", "shone", "slept", "woke", "sat", "stood", "threw", "caught",
      "dug", "drew", "bought", "sold", "broke", "began", "fell", "did", "was", "were", "leapt",
    )

  private val englishContractions =
    mapOf(
      "don't" to "do not",
      "doesn't" to "does not",
      "didn't" to "did not",
      "won't" to "will not",
      "can't" to "can not",
      "cannot" to "can not",
      "shouldn't" to "should not",
      "wouldn't" to "would not",
      "isn't" to "is not",
      "aren't" to "are not",
      "wasn't" to "was not",
      "weren't" to "were not",
      "i'm" to "i am",
      "you're" to "you are",
      "we're" to "we are",
      "they're" to "they are",
      "let's" to "lets",
      "it's" to "it is",
      "haven't" to "have not",
      "hasn't" to "has not",
    )

  init {
    val exact = mutableMapOf<String, MutableList<LexiconEntry>>()
    val verbStem = mutableMapOf<String, MutableList<LexiconEntry>>()

    for (entry in entries) {
      for (rawPart in entry.meaningList) {
        val cleaned =
          rawPart
            .replace(Regex("""\([^)]*\)"""), "")
            .replace(Regex("""[?!.]"""), "")
            .trim()
            .lowercase()
        if (cleaned.isEmpty()) continue
        exact.getOrPut(cleaned) { mutableListOf() }.add(entry)
        if (cleaned.startsWith("to ")) {
          val bare = cleaned.removePrefix("to ").trim()
          if (bare.isNotEmpty()) {
            exact.getOrPut(bare) { mutableListOf() }.add(entry)
            verbStem.getOrPut(bare) { mutableListOf() }.add(entry)
          }
        }
      }
    }
    byEnglishExact = exact
    byEnglishVerbStem = verbStem
  }

  /** Public helper to translate according to mode with optional manual token overrides. */
  fun translate(
    input: String,
    mode: TranslationMode,
    stressOverrides: Map<Int, Boolean> = emptyMap(),
    wordOverrides: Map<Int, String> = emptyMap(),
    useLegacyLongY: Boolean = false,
  ): TranslationResult {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) {
      return TranslationResult(mode, "", "", "", "", emptyList(), emptyList(), emptyList())
    }
    return when (mode) {
      TranslationMode.TL_TO_IPA -> transcribeToIpa(trimmed, stressOverrides, useLegacyLongY)
      TranslationMode.TL_TO_EN -> translateTalamikToEnglish(trimmed, stressOverrides, wordOverrides, useLegacyLongY)
      TranslationMode.EN_TO_TL -> translateEnglishToTalamik(trimmed, wordOverrides, useLegacyLongY)
    }
  }

  private fun tokenizePreservingPunct(text: String): List<String> {
    val regex = Regex("""[A-Za-z0-9'-]+|[.,!?;:()"]""")
    return regex.findAll(text).map { it.value }.toList()
  }

  private fun isPunct(token: String): Boolean =
    token.length == 1 && !token[0].isLetterOrDigit() && token[0] != '-'

  /**
   * Dedicated Talamik → IPA transcriber with syllabification, Loku-Tame ▽ stress notation,
   * heteronym stress-shift detection, and phonotactic diagnostics.
   */
  fun transcribeToIpa(
    input: String,
    stressOverrides: Map<Int, Boolean> = emptyMap(),
    useLegacyLongY: Boolean = false,
  ): TranslationResult {
    val rawTokens = tokenizePreservingPunct(input)
    val wordCount = rawTokens.count { !isPunct(it) }
    val warnings = mutableListOf<PhonotacticWarning>()
    val grammarNotes = mutableListOf<String>()

    var nonPunctSeen = 0
    val tokens =
      rawTokens.mapIndexed { idx, raw ->
        if (isPunct(raw)) {
          TranslatedToken(
            index = idx,
            sourceText = raw,
            outputText = raw,
            ipa = raw,
            lokuTameMarked = raw,
            isPunctuation = true,
          )
        } else {
          val lower = raw.lowercase()
          val hetero = TalamikPhonology.HETERONYM_MAP[lower]
          val prevWord = findPrevWord(rawTokens, idx)
          val nextWord = findNextWord(rawTokens, idx)
          val isExplicitUpper =
            TalamikPhonology.detectExplicitStressIndex(raw, TalamikPhonology.syllabify(lower)) != null

          val inferredVerbStress =
            when {
              stressOverrides.containsKey(idx) -> stressOverrides[idx]
              hetero != null && !isExplicitUpper ->
                inferHeteronymIsVerb(lower, nonPunctSeen, wordCount, prevWord, nextWord)
              else -> null
            }

          val analysis =
            TalamikPhonology.analyzeWord(
              rawWord = raw,
              forceVerbFinalStress = inferredVerbStress,
              useLegacyLongY = useLegacyLongY,
            )
          warnings.addAll(analysis.warnings)

          val roleTag =
            when {
              hetero != null && analysis.isStressShifted -> "verb · final stress"
              hetero != null -> "${hetero.basePos} · penultimate"
              analysis.isStressShifted -> "final stress"
              analysis.syllables.size == 1 -> "1 syl"
              else -> "penultimate"
            }

          val alts =
            if (hetero != null) {
              listOf(
                TokenAlternative("${hetero.basePos}: ${hetero.baseGloss}", hetero.baseIpa, hetero.basePos, isVerbStress = false),
                TokenAlternative("${hetero.shiftedPos}: ${hetero.shiftedGloss}", hetero.shiftedIpa, hetero.shiftedPos, isVerbStress = true),
              )
            } else emptyList()

          nonPunctSeen++
          TranslatedToken(
            index = idx,
            sourceText = raw,
            outputText = analysis.ipa.removePrefix("[").removeSuffix("]"),
            ipa = analysis.ipa,
            lokuTameMarked = analysis.lokuTameMarked,
            roleTag = roleTag,
            category = if (hetero != null) "Stress-shifted heteronym" else analysis.stressSource,
            alternatives = alts,
            isHeteronym = hetero != null,
            isVerbStress = analysis.isStressShifted,
            stressNote =
              if (hetero != null) {
                if (analysis.isStressShifted) "${hetero.shiftedPos}: ${hetero.shiftedGloss}"
                else "${hetero.basePos}: ${hetero.baseGloss}"
              } else "",
            syllableBreakdown = analysis.syllables,
            stressIndex = analysis.stressIndex,
          )
        }
      }

    val ipaLine = formatSentence(tokens.map { if (it.isPunctuation) it.outputText else it.outputText })
    val lokuLine = formatSentence(tokens.map { it.lokuTameMarked })
    val heteroCount = tokens.count { it.isHeteronym }
    if (heteroCount > 0) {
      grammarNotes.add("Detected $heteroCount stress-shifted heteronym${if (heteroCount > 1) "s" else ""}. Tap a highlighted chip to switch penultimate (noun/adj) vs. final (verb) stress.")
    }
    if (tokens.any { it.sourceText.contains('y', ignoreCase = true) }) {
      grammarNotes.add(
        if (useLegacyLongY) "Vowel 'y' is shown with the earlier [ɪː] transcription."
        else "Vowel 'y' is transcribed [ʏ] per the Dec 2026 confirmed heteronym examples."
      )
    }

    return TranslationResult(
      mode = TranslationMode.TL_TO_IPA,
      input = input,
      output = "[$ipaLine]",
      ipaOutput = "[$ipaLine]",
      lokuTameOutput = lokuLine,
      tokens = tokens,
      warnings = warnings.distinctBy { it.word to it.message },
      grammarNotes = grammarNotes,
    )
  }

  /**
   * Talamik → English translator with passive detection, pre-verbal TAM/negation particles,
   * sentence-final 'li' yes/no questions, possessive reordering, heteronym stress-shift detection,
   * and homograph alternatives per word.
   */
  fun translateTalamikToEnglish(
    input: String,
    stressOverrides: Map<Int, Boolean> = emptyMap(),
    wordOverrides: Map<Int, String> = emptyMap(),
    useLegacyLongY: Boolean = false,
  ): TranslationResult {
    val rawTokens = tokenizePreservingPunct(input)
    val wordsOnly = rawTokens.filter { !isPunct(it) }.map { it.lowercase() }
    val grammarNotes = mutableListOf<String>()
    val warnings = mutableListOf<PhonotacticWarning>()

    val isYesNoQuestion =
      wordsOnly.isNotEmpty() && wordsOnly.last() == "li"
    val hasPassiveKo = wordsOnly.contains("ko") && wordsOnly.any { it.endsWith("te") && it.length > 2 }
    if (isYesNoQuestion) {
      grammarNotes.add("Sentence-final 'li' marks a yes/no question.")
    }
    if (hasPassiveKo) {
      grammarNotes.add("Passive structure detected: Verb-te + ko + agent ('by').")
    }

    val tokens = mutableListOf<TranslatedToken>()
    var wordPos = 0
    val totalWords = wordsOnly.size

    // Track contextual state across the sentence
    var hasSeenSubject = false
    var expectVerb = false
    var prevWasVerbOrNeg = false
    var activeTense = "" // "past", "future", "prog", "perf"

    for (idx in rawTokens.indices) {
      val raw = rawTokens[idx]
      if (isPunct(raw)) {
        tokens.add(
          TranslatedToken(idx, raw, raw, raw, raw, isPunctuation = true)
        )
        continue
      }

      val lower = raw.lowercase()
      val prevWord = findPrevWord(rawTokens, idx)
      val nextWord = findNextWord(rawTokens, idx)
      val hetero = TalamikPhonology.HETERONYM_MAP[lower]
      val isExplicitUpper =
        TalamikPhonology.detectExplicitStressIndex(raw, TalamikPhonology.syllabify(lower)) != null
      val inferredVerbStress =
        when {
          stressOverrides.containsKey(idx) -> stressOverrides[idx]
          hetero != null && !isExplicitUpper ->
            inferHeteronymIsVerb(lower, wordPos, totalWords, prevWord, nextWord)
          else -> null
        }

      val analysis = TalamikPhonology.analyzeWord(raw, inferredVerbStress, useLegacyLongY)
      warnings.addAll(analysis.warnings)

      // Handle passive/ordinal -te suffix
      if (lower.endsWith("te") && lower.length > 2 && lower !in byTalamik) {
        val base = lower.removeSuffix("te")
        val baseEntries = byTalamik[base].orEmpty()
        val ordMap =
          mapOf(
            "tami" to "first", "tame" to "second", "talu" to "third", "kalu" to "fourth",
            "malu" to "fifth", "lamu" to "sixth", "tyla" to "seventh", "kyla" to "eighth",
            "myla" to "ninth", "kume" to "zeroth",
          )
        val outputWord =
          wordOverrides[idx]
            ?: ordMap[base]
            ?: baseEntries.firstOrNull { it.category.contains("Verb") }?.primaryMeaning?.let { verb ->
              val gerund = toGerund(verb.removePrefix("to ").trim())
              "$gerund is done"
            }
            ?: "$base-te"
        tokens.add(
          TranslatedToken(
            index = idx,
            sourceText = raw,
            outputText = outputWord,
            ipa = analysis.ipa,
            lokuTameMarked = analysis.lokuTameMarked,
            roleTag = if (ordMap.containsKey(base)) "ordinal (-te)" else "passive (-te)",
            category = "Morphology",
            alternatives =
              baseEntries.map {
                TokenAlternative(it.primaryMeaning, it.primaryMeaning, it.category, it.id)
              },
            syllableBreakdown = analysis.syllables,
            stressIndex = analysis.stressIndex,
          )
        )
        wordPos++
        continue
      }

      val matches = byTalamik[lower].orEmpty()
      val isTrailingLi = lower == "li" && wordPos == totalWords - 1
      val isNegationKume = lower == "kume" && (nextWord in tenseMoodParticles || nextWord in byTalamik)
      val isAgentKo = lower == "ko" && hasPassiveKo

      // Choose best default gloss based on grammar context
      val chosenOutput: String
      val roleTag: String
      val selectedEntryId: Int?

      when {
        wordOverrides.containsKey(idx) -> {
          chosenOutput = wordOverrides[idx]!!
          roleTag = "chosen"
          selectedEntryId = matches.firstOrNull { it.primaryMeaning == chosenOutput }?.id
        }
        isTrailingLi -> {
          chosenOutput = ""
          roleTag = "Y/N question"
          selectedEntryId = 75
        }
        isAgentKo -> {
          chosenOutput = "by"
          roleTag = "passive agent"
          selectedEntryId = 26
        }
        isNegationKume -> {
          chosenOutput = "not"
          roleTag = "negation"
          selectedEntryId = 27
        }
        lower == "tako" && wordPos > 0 && wordPos < totalWords - 1 && (nextWord?.let { hasVerbEntry(it) } == true || prevWord == "kume") -> {
          activeTense = "past"
          chosenOutput = "did"
          roleTag = "past tense"
          selectedEntryId = 19
        }
        lower == "myla" && wordPos > 0 && (nextWord?.let { hasVerbEntry(it) } == true) -> {
          activeTense = "future"
          chosenOutput = "will"
          roleTag = "future tense"
          selectedEntryId = 20
        }
        lower == "kalo" && (nextWord?.let { hasVerbEntry(it) } == true) -> {
          activeTense = "prog"
          chosenOutput = "is"
          roleTag = "progressive"
          selectedEntryId = 21
        }
        lower == "tyma" && wordPos > 0 && (nextWord?.let { hasVerbEntry(it) } == true) -> {
          activeTense = "perf"
          chosenOutput = "has"
          roleTag = "perfect"
          selectedEntryId = 22
        }
        hetero != null && analysis.isStressShifted -> {
          val verbEntry = matches.firstOrNull { it.category.contains("Verb") }
          chosenOutput = cleanGloss(verbEntry?.primaryMeaning ?: hetero.shiftedGloss)
          roleTag = "verb (final stress)"
          selectedEntryId = verbEntry?.id
          prevWasVerbOrNeg = true
          hasSeenSubject = true
        }
        hetero != null -> {
          val baseEntry = matches.firstOrNull {
            !it.category.contains("Verb") && !it.category.contains("Tense") && !it.category.contains("Conjunction")
          } ?: matches.firstOrNull()
          val gloss = if (wordPos == 0 || !hasSeenSubject) hetero.baseGloss.split(",").first().trim() else cleanGloss(baseEntry?.primaryMeaning ?: hetero.baseGloss)
          chosenOutput = gloss
          roleTag = "${hetero.basePos} (penult.)"
          selectedEntryId = baseEntry?.id
          if (!hasSeenSubject) {
            hasSeenSubject = true
            expectVerb = true
          }
        }
        matches.isNotEmpty() -> {
          val best = pickBestTalamikEntry(matches, wordPos, totalWords, hasSeenSubject, expectVerb, prevWasVerbOrNeg, prevWord, nextWord)
          val rawGloss = cleanGloss(best.primaryMeaning)
          chosenOutput =
            if (activeTense == "prog" && best.category.contains("Verb")) {
              activeTense = ""
              toGerund(rawGloss)
            } else {
              rawGloss
            }
          roleTag = shortCategory(best.category)
          selectedEntryId = best.id
          if (best.category.contains("Pronoun") || best.category.contains("Animals") || best.category.contains("People") || best.category.contains("Nature") || best.category.contains("Food")) {
            if (!hasSeenSubject) {
              hasSeenSubject = true
              expectVerb = true
            }
          } else if (best.category.contains("Verb")) {
            expectVerb = false
            prevWasVerbOrNeg = true
          } else if (best.category.contains("Tense")) {
            expectVerb = true
          }
        }
        else -> {
          chosenOutput = "[$raw]"
          roleTag = "unknown"
          selectedEntryId = null
        }
      }

      val alternatives =
        buildList {
          if (hetero != null) {
            add(TokenAlternative("${hetero.basePos}: ${hetero.baseGloss}", hetero.baseGloss.split(",").first().trim(), hetero.basePos, isVerbStress = false))
            add(TokenAlternative("${hetero.shiftedPos}: ${hetero.shiftedGloss}", cleanGloss(hetero.shiftedGloss.split(",").first().trim()), hetero.shiftedPos, isVerbStress = true))
          }
          for (entry in matches) {
            for (m in entry.meaningList.take(2)) {
              val clean = cleanGloss(m)
              if (none { it.word.equals(clean, ignoreCase = true) }) {
                add(TokenAlternative(m, clean, shortCategory(entry.category), entry.id))
              }
            }
          }
        }

      tokens.add(
        TranslatedToken(
          index = idx,
          sourceText = raw,
          outputText = chosenOutput,
          ipa = analysis.ipa,
          lokuTameMarked = analysis.lokuTameMarked,
          roleTag = roleTag,
          category = matches.firstOrNull()?.category ?: "Unlisted",
          alternatives = alternatives,
          isHeteronym = hetero != null,
          isVerbStress = analysis.isStressShifted,
          isUnknown = matches.isEmpty() && !isTrailingLi && !isAgentKo,
          stressNote =
            hetero?.let {
              if (analysis.isStressShifted) "${it.shiftedPos}: ${it.shiftedGloss}"
              else "${it.basePos}: ${it.baseGloss}"
            }.orEmpty(),
          syllableBreakdown = analysis.syllables,
          stressIndex = analysis.stressIndex,
          entryId = selectedEntryId,
        )
      )
      wordPos++
    }

    // Reorder possessive noun + mine/tune/kane -> my/your/their + noun
    val phraseParts = tokens.filter { it.outputText.isNotEmpty() }.map { it.outputText }.toMutableList()
    for (i in 0 until phraseParts.size - 1) {
      val next = phraseParts[i + 1].lowercase()
      if (next in setOf("my", "your", "their")) {
        val temp = phraseParts[i]
        phraseParts[i] = next
        phraseParts[i + 1] = temp
      }
    }

    // Note adjective reordering if needed and capitalize nicely
    var assembled = formatSentence(phraseParts)
    if (isYesNoQuestion && !assembled.endsWith("?")) {
      assembled = "$assembled?"
    }
    if (assembled.isNotEmpty()) {
      assembled = assembled.replaceFirstChar { it.uppercase() }
    }

    val ipaLine =
      formatSentence(
        tokens.map {
          if (it.isPunctuation) it.sourceText else it.ipa.removePrefix("[").removeSuffix("]")
        }
      )
    val lokuLine = formatSentence(tokens.map { it.lokuTameMarked })

    if (tokens.any { it.alternatives.size > 1 }) {
      grammarNotes.add("Tap any word chip below to switch homograph meanings or heteronym stress.")
    }

    return TranslationResult(
      mode = TranslationMode.TL_TO_EN,
      input = input,
      output = assembled,
      ipaOutput = "[$ipaLine]",
      lokuTameOutput = lokuLine,
      tokens = tokens,
      warnings = warnings.distinctBy { it.word to it.message },
      grammarNotes = grammarNotes,
    )
  }

  /**
   * English → Talamik translator handling articles, contractions, tense/aspect/mood particles,
   * negation (kume), yes/no questions (li?), passive (V-te ko S), possession (mine/tune/kane/te),
   * ordinals (-te), and adjective-after-noun reordering.
   */
  fun translateEnglishToTalamik(
    input: String,
    wordOverrides: Map<Int, String> = emptyMap(),
    useLegacyLongY: Boolean = false,
  ): TranslationResult {
    val grammarNotes = mutableListOf<String>()
    val hadQuestionMark = input.trim().endsWith("?")
    val trailingPunct =
      when {
        input.trim().endsWith("?") -> "?"
        input.trim().endsWith("!") -> "!"
        input.trim().endsWith(".") -> "."
        else -> ""
      }

    // Expand contractions and tokenize
    var normalized = input.trim()
    for ((k, v) in englishContractions) {
      normalized = normalized.replace(Regex("""\b${Regex.escape(k)}\b""", RegexOption.IGNORE_CASE), v)
    }

    val rawTokens =
      tokenizePreservingPunct(normalized)
        .filter { !(isPunct(it) && (it == "." || it == "?" || it == "!")) }

    val wordsOnly = rawTokens.filter { !isPunct(it) }.map { it.lowercase() }
    val firstWord = wordsOnly.firstOrNull().orEmpty()
    val whWords = setOf("who", "what", "where", "when", "why", "how")
    val isYesNoQ =
      hadQuestionMark &&
        firstWord !in whWords &&
        firstWord in setOf("do", "does", "did", "will", "shall", "can", "could", "should", "would", "is", "are", "was", "were", "have", "has", "may")

    var detectedPast = firstWord == "did"
    var detectedFuture = firstWord == "will" || firstWord == "shall"
    var detectedProgressive = false
    var detectedPerfect = false
    var detectedNegation = false
    var detectedPassive = false

    // Filter auxiliary starters for Yes/No questions
    val workingWords = mutableListOf<String>()
    for (i in rawTokens.indices) {
      val raw = rawTokens[i]
      val low = raw.lowercase()
      if (i == 0 && isYesNoQ && low in setOf("do", "does", "did", "is", "are")) {
        if (low == "did") detectedPast = true
        continue
      }
      if (low in englishArticles) continue
      if (low == "do" || low == "does") {
        // check if next is "not"
        continue
      }
      if (low == "did") {
        detectedPast = true
        continue
      }
      if (low in setOf("not", "never")) {
        detectedNegation = true
        continue
      }
      if (low == "will" || low == "shall") {
        detectedFuture = true
        continue
      }
      if (low in setOf("am", "is", "are", "was", "were")) {
        val next = rawTokens.getOrNull(i + 1)?.lowercase()
        val nextNext = rawTokens.getOrNull(i + 2)?.lowercase()
        if (low in setOf("was", "were")) detectedPast = true
        if (next == "done" && nextNext == "by") {
          detectedPassive = true
          continue
        }
        if (next != null && next.endsWith("ing")) {
          detectedProgressive = true
          continue
        }
        // skip copula in simple statements
        continue
      }
      if (low == "done" && rawTokens.getOrNull(i + 1)?.lowercase() == "by") {
        detectedPassive = true
        continue
      }
      if (low == "have" || low == "has") {
        val next = rawTokens.getOrNull(i + 1)?.lowercase()
        if (next == "not") {
          detectedNegation = true
          detectedPerfect = true
          continue
        }
        if (next != null && (next.endsWith("ed") || next in irregularVerbs)) {
          detectedPerfect = true
          continue
        }
      }
      workingWords.add(raw)
    }

    // Track output word items with metadata
    val translated = mutableListOf<TranslatedToken>()
    var tokenIdx = 0
    var i = 0

    // Passive "singing is done by hawk" -> V-te ko S
    val passiveByIdx = workingWords.indexOfFirst { it.equals("by", ignoreCase = true) }
    if (detectedPassive && passiveByIdx > 0 && passiveByIdx < workingWords.lastIndex) {
      val actionWord = workingWords.first()
      val stem = stemEnglishWord(actionWord.lowercase())
      val verbEntry = findEnglishEntries(stem).firstOrNull { it.category.contains("Verb") }
        ?: findEnglishEntries(stem).firstOrNull()
      val verbTl = verbEntry?.talamik ?: stem
      val passiveForm = "${verbTl}te"
      if (detectedNegation) {
        translated.add(makeEnToTlToken(tokenIdx++, "not", "kume", "negation", emptyList(), useLegacyLongY))
      }
      if (detectedPast) {
        translated.add(makeEnToTlToken(tokenIdx++, "[past]", "tako", "past tense", emptyList(), useLegacyLongY))
      }
      translated.add(makeEnToTlToken(tokenIdx++, actionWord, passiveForm, "passive (-te)", emptyList(), useLegacyLongY))
      translated.add(makeEnToTlToken(tokenIdx++, "by", "ko", "passive agent", emptyList(), useLegacyLongY))
      for (agentWord in workingWords.subList(passiveByIdx + 1, workingWords.size)) {
        translated.add(translateSingleEnglishWord(tokenIdx++, agentWord, wordOverrides[tokenIdx - 1], useLegacyLongY))
      }
      grammarNotes.add("Converted English passive to Talamik V-te + ko + agent.")
    } else {
      var particlesInserted = false

      while (i < workingWords.size) {
        val raw = workingWords[i]
        val low = raw.lowercase()

        if (isPunct(raw)) {
          translated.add(TranslatedToken(tokenIdx++, raw, raw, raw, raw, isPunctuation = true))
          i++
          continue
        }

        // Handle "how many" / "how much"
        if (low == "how" && workingWords.getOrNull(i + 1)?.lowercase() in setOf("many", "much")) {
          val phrase = "$raw ${workingWords[i + 1]}"
          translated.add(makeEnToTlToken(tokenIdx++, phrase, wordOverrides[tokenIdx - 1] ?: "kuma", "question", emptyList(), useLegacyLongY))
          i += 2
          continue
        }

        // Handle possessive pronoun + noun reordering: "my song" -> "loke mine"
        if (low in englishPossessives && i + 1 < workingWords.size && !isPunct(workingWords[i + 1])) {
          val nextRaw = workingWords[i + 1]
          val possTl = englishPronouns[low] ?: "kane"
          val nounTok = translateSingleEnglishWord(tokenIdx++, nextRaw, wordOverrides[tokenIdx - 1], useLegacyLongY)
          translated.add(nounTok)
          translated.add(makeEnToTlToken(tokenIdx++, raw, possTl, "possessive", emptyList(), useLegacyLongY))
          grammarNotes.add("Placed possessive '$possTl' after the noun '$nextRaw'.")
          i += 2
          continue
        }

        // Handle adjective + noun reordering: "big hawk" -> "talu tako"
        val currEntries = findEnglishEntries(stemEnglishWord(low))
        val nextRaw = workingWords.getOrNull(i + 1)
        val nextEntries = nextRaw?.let { findEnglishEntries(stemEnglishWord(it.lowercase())) }.orEmpty()
        val currIsAdj = currEntries.any { it.category.contains("Adjective") } && !currEntries.any { it.category.contains("Verb") || it.category.contains("Pronoun") || it.category.contains("Quantifier") }
        val nextIsNoun = nextEntries.any { isNounCategory(it.category) }
        if (currIsAdj && nextRaw != null && nextIsNoun) {
          val nounTok = translateSingleEnglishWord(tokenIdx++, nextRaw, wordOverrides[tokenIdx - 1], useLegacyLongY)
          val adjTok = translateSingleEnglishWord(tokenIdx++, raw, wordOverrides[tokenIdx - 1], useLegacyLongY)
          translated.add(nounTok)
          translated.add(adjTok)
          grammarNotes.add("Reordered adjective '${adjTok.outputText}' after noun '${nounTok.outputText}'.")
          i += 2
          continue
        }

        // Detect verb & inject TAM/negation particles right before the verb
        val isVerbWord =
          currEntries.any { it.category.contains("Verb") } || low in irregularVerbs
        if (isVerbWord && !particlesInserted && (detectedNegation || detectedPast || detectedFuture || detectedProgressive || detectedPerfect)) {
          if (detectedNegation) {
            translated.add(makeEnToTlToken(tokenIdx++, "not", "kume", "negation", emptyList(), useLegacyLongY))
          }
          if (detectedPast) {
            translated.add(makeEnToTlToken(tokenIdx++, "[past]", "tako", "past tense", emptyList(), useLegacyLongY))
          }
          if (detectedFuture) {
            translated.add(makeEnToTlToken(tokenIdx++, "will", "myla", "future tense", emptyList(), useLegacyLongY))
          }
          if (detectedProgressive) {
            translated.add(makeEnToTlToken(tokenIdx++, "[ongoing]", "kalo", "progressive", emptyList(), useLegacyLongY))
          }
          if (detectedPerfect) {
            translated.add(makeEnToTlToken(tokenIdx++, "[perfect]", "tyma", "perfect", emptyList(), useLegacyLongY))
          }
          particlesInserted = true
        }

        // Check irregular past tense detection
        if (low in irregularPastSet && !particlesInserted) {
          if (detectedNegation) {
            translated.add(makeEnToTlToken(tokenIdx++, "not", "kume", "negation", emptyList(), useLegacyLongY))
          }
          translated.add(makeEnToTlToken(tokenIdx++, "[past]", "tako", "past tense", emptyList(), useLegacyLongY))
          particlesInserted = true
          grammarNotes.add("Added pre-verbal past marker 'tako'.")
        }

        val tok = translateSingleEnglishWord(tokenIdx++, raw, wordOverrides[tokenIdx - 1], useLegacyLongY)
        translated.add(tok)
        i++
      }

      // If negation/TAM was detected but no lexicon verb matched, prepend before the second token
      if (!particlesInserted && (detectedNegation || detectedPast || detectedFuture)) {
        val insertPos = if (translated.size > 1) 1 else 0
        if (detectedNegation) {
          translated.add(insertPos, makeEnToTlToken(tokenIdx++, "not", "kume", "negation", emptyList(), useLegacyLongY))
        }
        if (detectedPast) {
          translated.add(insertPos, makeEnToTlToken(tokenIdx++, "[past]", "tako", "past tense", emptyList(), useLegacyLongY))
        }
        if (detectedFuture) {
          translated.add(insertPos, makeEnToTlToken(tokenIdx++, "will", "myla", "future tense", emptyList(), useLegacyLongY))
        }
      }
    }

    if (isYesNoQ) {
      translated.add(makeEnToTlToken(tokenIdx++, "?", "li", "Y/N question", emptyList(), useLegacyLongY))
      grammarNotes.add("Added sentence-final 'li' for yes/no question.")
    }

    var sentence = formatSentence(translated.map { it.outputText })
    if (trailingPunct.isNotEmpty() && !sentence.endsWith(trailingPunct)) {
      sentence += trailingPunct
    }
    if (sentence.isNotEmpty() && sentence[0].isLowerCase()) {
      sentence = sentence.replaceFirstChar { it.uppercase() }
    }

    val ipaLine =
      formatSentence(
        translated.map {
          if (it.isPunctuation) it.outputText else it.ipa.removePrefix("[").removeSuffix("]")
        }
      ) + trailingPunct
    val lokuLine = formatSentence(translated.map { it.lokuTameMarked }) + trailingPunct

    return TranslationResult(
      mode = TranslationMode.EN_TO_TL,
      input = input,
      output = sentence,
      ipaOutput = "[$ipaLine]",
      lokuTameOutput = lokuLine,
      tokens = translated,
      warnings = emptyList(),
      grammarNotes = grammarNotes.distinct(),
    )
  }

  private fun translateSingleEnglishWord(
    idx: Int,
    raw: String,
    overrideWord: String?,
    useLegacyLongY: Boolean,
  ): TranslatedToken {
    val low = raw.lowercase()
    englishOrdinals[low]?.let { ord ->
      return makeEnToTlToken(idx, raw, overrideWord ?: ord, "ordinal (-te)", emptyList(), useLegacyLongY)
    }
    englishNumbers[low]?.let { num ->
      return makeEnToTlToken(idx, raw, overrideWord ?: num, "number", emptyList(), useLegacyLongY)
    }
    englishPronouns[low]?.let { pro ->
      return makeEnToTlToken(idx, raw, overrideWord ?: pro, "pronoun", emptyList(), useLegacyLongY)
    }
    // Common prepositions
    val prepMap =
      mapOf(
        "in" to "lo", "inside" to "lo", "on" to "ta", "upon" to "ta", "at" to "ku",
        "to" to "ma", "toward" to "ma", "from" to "li", "of" to "te",
        "with" to "ke", "without" to "me", "for" to "le",
        "above" to "talu", "over" to "talu", "below" to "kalu", "under" to "kalu",
        "behind" to "malu", "after" to "malu", "before" to "lamu",
        "beside" to "tami", "between" to "kami", "among" to "kami",
        "around" to "mali", "through" to "lami", "across" to "lami",
        "into" to "flote", "near" to "swale", "against" to "kyle",
        "and" to "la", "or" to "to", "but" to "mu", "however" to "mu",
        "so" to "ka", "therefore" to "ka", "if" to "kame", "whether" to "kame",
        "when" to "tako", "while" to "tako", "because" to "tyle", "since" to "tyle",
        "although" to "myle", "until" to "vrami", "unless" to "zjwami",
        "all" to "tola", "every" to "tola", "many" to "mola", "much" to "mola",
        "some" to "lyma", "few" to "tymi", "little" to "tymi", "each" to "kamo",
        "other" to "tamo", "another" to "tamo", "more" to "flami", "most" to "vrami",
      )
    prepMap[low]?.let { prep ->
      val alts = findEnglishEntries(low).map { TokenAlternative("${it.talamik} (${it.primaryMeaning})", it.talamik, shortCategory(it.category), it.id) }
      return makeEnToTlToken(idx, raw, overrideWord ?: prep, "grammar", alts, useLegacyLongY)
    }

    val stemmed = stemEnglishWord(low)
    val matches = findEnglishEntries(low).ifEmpty { findEnglishEntries(stemmed) }
    if (matches.isEmpty()) {
      return TranslatedToken(
        index = idx,
        sourceText = raw,
        outputText = raw,
        ipa = "",
        lokuTameMarked = raw,
        roleTag = "not in lexicon",
        isUnknown = true,
      )
    }

    val best = matches.first()
    val chosenWord = overrideWord ?: best.talamik
    val hetero = TalamikPhonology.HETERONYM_MAP[chosenWord.lowercase()]
    val isVerbChosen = best.category.contains("Verb") && hetero != null
    val analysis = TalamikPhonology.analyzeWord(chosenWord, forceVerbFinalStress = if (hetero != null) isVerbChosen else null, useLegacyLongY = useLegacyLongY)
    val alts =
      matches.distinctBy { it.talamik }.map {
        TokenAlternative("${it.talamik} — ${it.primaryMeaning}", it.talamik, shortCategory(it.category), it.id)
      }

    return TranslatedToken(
      index = idx,
      sourceText = raw,
      outputText = chosenWord,
      ipa = analysis.ipa,
      lokuTameMarked = analysis.lokuTameMarked,
      roleTag = shortCategory(best.category),
      category = best.category,
      alternatives = alts,
      isHeteronym = hetero != null,
      isVerbStress = analysis.isStressShifted,
      syllableBreakdown = analysis.syllables,
      stressIndex = analysis.stressIndex,
      entryId = best.id,
    )
  }

  private fun makeEnToTlToken(
    idx: Int,
    source: String,
    tlWord: String,
    role: String,
    alternatives: List<TokenAlternative>,
    useLegacyLongY: Boolean,
  ): TranslatedToken {
    val analysis = TalamikPhonology.analyzeWord(tlWord, useLegacyLongY = useLegacyLongY)
    return TranslatedToken(
      index = idx,
      sourceText = source,
      outputText = tlWord,
      ipa = analysis.ipa,
      lokuTameMarked = analysis.lokuTameMarked,
      roleTag = role,
      alternatives = alternatives,
      isHeteronym = tlWord.lowercase() in TalamikPhonology.HETERONYM_MAP,
      syllableBreakdown = analysis.syllables,
      stressIndex = analysis.stressIndex,
    )
  }

  private fun findEnglishEntries(query: String): List<LexiconEntry> {
    val low = query.lowercase().trim()
    if (low.isEmpty()) return emptyList()
    byEnglishExact[low]?.let { if (it.isNotEmpty()) return it.distinctBy { e -> e.id } }
    byEnglishVerbStem[low]?.let { if (it.isNotEmpty()) return it.distinctBy { e -> e.id } }
    return emptyList()
  }

  private fun stemEnglishWord(word: String): String {
    irregularVerbs[word]?.let { return it }
    if (word.length <= 3) return word
    return when {
      word.endsWith("ies") && word.length > 4 -> word.dropLast(3) + "y"
      word.endsWith("ing") && word.length > 5 -> {
        val base = word.dropLast(3)
        if (findEnglishEntries(base).isNotEmpty()) base
        else if (findEnglishEntries(base + "e").isNotEmpty()) base + "e"
        else base
      }
      word.endsWith("ed") && word.length > 4 -> {
        val base = word.dropLast(2)
        if (findEnglishEntries(base).isNotEmpty()) base
        else if (findEnglishEntries(base + "e").isNotEmpty()) base + "e"
        else base
      }
      word.endsWith("es") && word.length > 4 -> {
        val base = word.dropLast(2)
        if (findEnglishEntries(base).isNotEmpty()) base else word.dropLast(1)
      }
      word.endsWith("s") && !word.endsWith("ss") -> {
        val base = word.dropLast(1)
        if (findEnglishEntries(base).isNotEmpty()) base else word
      }
      else -> word
    }
  }

  /**
   * Context-aware heuristic predicting whether a confirmed heteronym acts as a verb (final stress)
   * or noun/adjective (penultimate stress) in a Talamik clause.
   */
  private fun inferHeteronymIsVerb(
    lower: String,
    wordPos: Int,
    totalWords: Int,
    prevWord: String?,
    nextWord: String?,
  ): Boolean {
    if (prevWord != null && prevWord in tenseMoodParticles || prevWord == "kume") return true
    if (prevWord in setOf("lo", "ta", "ku", "ma", "li", "te", "ke", "me", "le", "ko")) return false
    if (wordPos == 0 && totalWords >= 2) return false
    if (wordPos == 1 && totalWords >= 2) {
      // In SV / SVO / SVA, the 2nd word is typically the verb unless preceded by a modifier
      return lower != "flami" || totalWords == 2
    }
    if (wordPos == totalWords - 1 && totalWords >= 3 && prevWord !in setOf("lo", "ta", "te")) {
      return lower == "flami"
    }
    return false
  }

  private fun hasVerbEntry(word: String): Boolean =
    byTalamik[word.lowercase()]?.any { it.category.contains("Verb") } == true

  private fun isNounCategory(cat: String): Boolean =
    cat.contains("Nature") || cat.contains("Animals") || cat.contains("People") ||
      cat.contains("Food") || cat.contains("Cognition")

  private fun pickBestTalamikEntry(
    matches: List<LexiconEntry>,
    wordPos: Int,
    totalWords: Int,
    hasSeenSubject: Boolean,
    expectVerb: Boolean,
    prevWasVerbOrNeg: Boolean,
    prevWord: String?,
    nextWord: String?,
  ): LexiconEntry {
    if (matches.size == 1) return matches.first()

    // Strong contextual priority
    if (prevWord == "te") {
      matches.firstOrNull { isNounCategory(it.category) }?.let { return it }
    }
    if (expectVerb && !prevWasVerbOrNeg) {
      matches.firstOrNull { it.category.contains("Verb") }?.let { return it }
      matches.firstOrNull { it.category.contains("Tense") }?.let { return it }
    }
    if (!hasSeenSubject && wordPos == 0) {
      matches.firstOrNull { it.category.contains("Pronoun") }?.let { return it }
      matches.firstOrNull { it.category.contains("Animals") || it.category.contains("People") }?.let { return it }
      matches.firstOrNull { isNounCategory(it.category) }?.let { return it }
    }
    if (prevWasVerbOrNeg && wordPos == totalWords - 1) {
      matches.firstOrNull { it.category.contains("Adjectives") }?.let { return it }
    }
    if (prevWasVerbOrNeg) {
      matches.firstOrNull { isNounCategory(it.category) }?.let { return it }
      matches.firstOrNull { it.category.contains("Adjectives") }?.let { return it }
    }
    if (nextWord != null && nextWord in setOf("mine", "tune", "kane", "te")) {
      matches.firstOrNull { isNounCategory(it.category) }?.let { return it }
    }

    // Fallback: prefer core vocabulary nouns/verbs/adjectives over obscure duplicates
    return matches.firstOrNull { it.category.contains("Pronoun") }
      ?: matches.firstOrNull { it.category.contains("Verb") }
      ?: matches.firstOrNull { isNounCategory(it.category) }
      ?: matches.first()
  }

  private fun cleanGloss(raw: String): String =
    raw
      .removePrefix("to ")
      .replace(Regex("""\([^)]*\)"""), "")
      .trim()

  private fun toGerund(verb: String): String {
    val v = verb.lowercase().trim()
    return when {
      v.endsWith("ie") -> v.dropLast(2) + "ying"
      v.endsWith("e") && !v.endsWith("ee") -> v.dropLast(1) + "ing"
      else -> v + "ing"
    }
  }

  private fun shortCategory(category: String): String =
    when {
      category.contains("Pronoun") -> "pronoun"
      category.contains("Tense") -> "TAM/voice"
      category.contains("Preposition") -> "prep"
      category.contains("Conjunction") -> "conj"
      category.contains("Questions") -> "Q/quant"
      category.contains("Numbers") -> "number"
      category.contains("Nature") -> "nature"
      category.contains("Animals") -> "flora/fauna"
      category.contains("People") -> "people/body"
      category.contains("Food") -> "object"
      category.contains("Verb") -> "verb"
      category.contains("Cognition") -> "abstract"
      category.contains("Adjective") -> "adj/adv"
      else -> category.lowercase()
    }

  private fun findPrevWord(tokens: List<String>, index: Int): String? {
    for (i in index - 1 downTo 0) {
      if (!isPunct(tokens[i])) return tokens[i].lowercase()
    }
    return null
  }

  private fun findNextWord(tokens: List<String>, index: Int): String? {
    for (i in index + 1 until tokens.size) {
      if (!isPunct(tokens[i])) return tokens[i].lowercase()
    }
    return null
  }

  private fun formatSentence(parts: List<String>): String {
    val sb = StringBuilder()
    for (part in parts) {
      if (part.isEmpty()) continue
      if (sb.isNotEmpty() && !(part.length == 1 && part[0] in ".,!?;:)")) {
        if (sb.last() != '(') sb.append(' ')
      }
      sb.append(part)
    }
    return sb.toString()
  }
}
