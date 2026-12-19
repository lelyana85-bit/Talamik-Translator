package com.example.data

object TalamikPhonology {
  val VOWELS = setOf('a', 'e', 'i', 'o', 'u', 'y')
  val FRICATIVES = setOf('f', 'v', 's', 'z') // h is explicitly excluded
  val APPROXIMANTS = setOf('l', 'r', 'w', 'j')
  val VALID_ALPHABET =
    setOf(
      'a', 'b', 'd', 'e', 'f', 'g', 'h', 'i', 'k', 'l', 'm', 'n', 'o', 'p', 'r', 's', 't', 'u', 'v',
      'w', 'y', 'j', 'z',
    )
  val FORBIDDEN_LETTERS = setOf('c', 'q', 'x')

  /** Confirmed Dec 2026 stress-shifted heteronyms from Part I §4 of the grammar guide. */
  val HETERONYMS: List<HeteronymPair> =
    listOf(
      HeteronymPair(
        word = "tame",
        baseIpa = "[ˈta.me]",
        basePos = "noun",
        baseGloss = "water, stream",
        shiftedIpa = "[ta.ˈme]",
        shiftedPos = "verb",
        shiftedGloss = "to write, inscribe",
        exampleTalamik = "TAme taME kile.",
        exampleEnglish = "The water inscribes a symbol.",
      ),
      HeteronymPair(
        word = "kame",
        baseIpa = "[ˈka.me]",
        basePos = "noun",
        baseGloss = "seed, grain",
        shiftedIpa = "[ka.ˈme]",
        shiftedPos = "verb",
        shiftedGloss = "to read, decipher",
        exampleTalamik = "Kyma kaME KAme.",
        exampleEnglish = "The person reads the seed.",
      ),
      HeteronymPair(
        word = "mika",
        baseIpa = "[ˈmi.ka]",
        basePos = "noun",
        baseGloss = "steam, vapor",
        shiftedIpa = "[mi.ˈka]",
        shiftedPos = "verb",
        shiftedGloss = "to sing, chant",
        exampleTalamik = "MIka miKA sweli.",
        exampleEnglish = "The steam sings quietly.",
      ),
      HeteronymPair(
        word = "tuka",
        baseIpa = "[ˈtu.ka]",
        basePos = "noun",
        baseGloss = "house, dwelling",
        shiftedIpa = "[tu.ˈka]",
        shiftedPos = "verb",
        shiftedGloss = "to build, craft",
        exampleTalamik = "Kyma tuKA TUka.",
        exampleEnglish = "The person builds a house.",
      ),
      HeteronymPair(
        word = "flami",
        baseIpa = "[ˈfla.mi]",
        basePos = "adjective",
        baseGloss = "bright, radiant",
        shiftedIpa = "[fla.ˈmi]",
        shiftedPos = "verb",
        shiftedGloss = "to shine, glow",
        exampleTalamik = "FLAmi lume flaMI.",
        exampleEnglish = "The bright eye glows.",
      ),
      HeteronymPair(
        word = "vrami",
        baseIpa = "[ˈvra.mi]",
        basePos = "noun",
        baseGloss = "cave, cavern",
        shiftedIpa = "[vra.ˈmi]",
        shiftedPos = "verb",
        shiftedGloss = "to hide, conceal",
        exampleTalamik = "VRAmi vraMI talu.",
        exampleEnglish = "The cave conceals the hawk.",
      ),
      HeteronymPair(
        word = "swami",
        baseIpa = "[ˈswa.mi]",
        basePos = "noun",
        baseGloss = "harmony, balance",
        shiftedIpa = "[swa.ˈmi]",
        shiftedPos = "verb",
        shiftedGloss = "to meet, gather",
        exampleTalamik = "Mile swaMI lo SWAmi.",
        exampleEnglish = "We gather in harmony.",
      ),
      HeteronymPair(
        word = "tyma",
        baseIpa = "[ˈtʏ.ma]",
        basePos = "noun",
        baseGloss = "sun, daylight",
        shiftedIpa = "[tʏ.ˈma]",
        shiftedPos = "verb",
        shiftedGloss = "to run, sprint",
        exampleTalamik = "TYma tyMA talu.",
        exampleEnglish = "The sun races across the sky.",
      ),
      HeteronymPair(
        word = "kyma",
        baseIpa = "[ˈkʏ.ma]",
        basePos = "noun",
        baseGloss = "person, traveler",
        shiftedIpa = "[kʏ.ˈma]",
        shiftedPos = "verb",
        shiftedGloss = "to jump, leap",
        exampleTalamik = "KYma kyMA vrali.",
        exampleEnglish = "The traveler leaps swiftly.",
      ),
      HeteronymPair(
        word = "loke",
        baseIpa = "[ˈlo.ke]",
        basePos = "noun",
        baseGloss = "melody, song",
        shiftedIpa = "[lo.ˈke]",
        shiftedPos = "verb",
        shiftedGloss = "to echo, resonate",
        exampleTalamik = "LOke loKE zjwali.",
        exampleEnglish = "The melody echoes far away.",
      ),
      HeteronymPair(
        word = "flote",
        baseIpa = "[ˈflo.te]",
        basePos = "noun",
        baseGloss = "stream, current",
        shiftedIpa = "[flo.ˈte]",
        shiftedPos = "verb",
        shiftedGloss = "to flow, drift",
        exampleTalamik = "FLOte floTE sweli.",
        exampleEnglish = "The current flows quietly.",
      ),
      HeteronymPair(
        word = "kila",
        baseIpa = "[ˈki.la]",
        basePos = "noun",
        baseGloss = "ice, glacier",
        shiftedIpa = "[ki.ˈla]",
        shiftedPos = "verb",
        shiftedGloss = "to see, observe",
        exampleTalamik = "Kyma kiLA KIla.",
        exampleEnglish = "The person sees the glacier.",
      ),
    )

  val HETERONYM_MAP: Map<String, HeteronymPair> = HETERONYMS.associateBy { it.word }

  fun isValidOnsetCluster(chars: String): Boolean {
    if (chars.length == 2) {
      return chars[0] in FRICATIVES && chars[1] in APPROXIMANTS
    }
    // Lexicon includes attested 3-letter fricative + j + w clusters (sjweli, sjwali, sjwami, zjwami)
    if (chars.length == 3) {
      return chars[0] in FRICATIVES && chars[1] == 'j' && chars[2] == 'w'
    }
    return false
  }

  fun hasValidCluster(word: String): Boolean {
    val clean = word.lowercase().filter { it.isLetter() }
    var run = StringBuilder()
    for (ch in clean) {
      if (ch !in VOWELS) {
        run.append(ch)
      } else {
        if (run.length >= 2) return true
        run = StringBuilder()
      }
    }
    return run.length >= 2
  }

  /**
   * Splits a Talamik word into CV / CCV syllables following the fricative + approximant rule
   * (plus attested sjw-/zjw- onsets from the lexicon).
   */
  fun syllabify(rawWord: String): List<String> {
    val clean = rawWord.lowercase().filter { it.isLetter() }
    if (clean.isEmpty()) return emptyList()

    val vowelIndices = clean.indices.filter { clean[it] in VOWELS }
    if (vowelIndices.isEmpty()) return listOf(clean)
    if (vowelIndices.size == 1) return listOf(clean)

    val syllables = mutableListOf<String>()
    var start = 0
    for (vPos in 0 until vowelIndices.size - 1) {
      val currV = vowelIndices[vPos]
      val nextV = vowelIndices[vPos + 1]
      val betweenStart = currV + 1
      val between = clean.substring(betweenStart, nextV)

      val splitAt =
        when (between.length) {
          0 -> nextV
          1 -> betweenStart
          2 -> {
            if (isValidOnsetCluster(between)) betweenStart else betweenStart + 1
          }
          3 -> {
            if (isValidOnsetCluster(between)) {
              betweenStart
            } else if (isValidOnsetCluster(between.substring(1))) {
              betweenStart + 1
            } else {
              betweenStart + 2
            }
          }
          else -> {
            // Keep longest valid trailing onset cluster
            val tail3 = between.takeLast(3)
            val tail2 = between.takeLast(2)
            when {
              isValidOnsetCluster(tail3) -> nextV - 3
              isValidOnsetCluster(tail2) -> nextV - 2
              else -> nextV - 1
            }
          }
        }
      syllables.add(clean.substring(start, splitAt))
      start = splitAt
    }
    syllables.add(clean.substring(start))
    return syllables.filter { it.isNotEmpty() }
  }

  /**
   * Maps a single Talamik syllable to IPA characters.
   * Uses [ʏ] for vowel 'y' per the December 2026 confirmed heteronym IPA transcriptions.
   */
  fun syllableToIpa(syllable: String, useLegacyLongY: Boolean = false): String {
    val sb = StringBuilder()
    for (ch in syllable.lowercase()) {
      when (ch) {
        'y' -> sb.append(if (useLegacyLongY) "ɪː" else "ʏ")
        'a', 'e', 'i', 'o', 'u',
        'b', 'd', 'f', 'g', 'h', 'k', 'l', 'm', 'n', 'p', 'r', 's', 't', 'v', 'w', 'j', 'z' ->
          sb.append(ch)
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  /**
   * Detects explicit capitalization stress cue used in the grammar guide
   * (e.g., "TAme" -> index 0, "taME" -> index 1, "taLAmi" -> index 1).
   * Returns null if word is all lowercase, all uppercase, or normal sentence-initial Titlecase.
   */
  fun detectExplicitStressIndex(rawWord: String, syllables: List<String>): Int? {
    val letters = rawWord.filter { it.isLetter() }
    if (letters.isEmpty() || syllables.size <= 1) return null
    if (letters.all { it.isLowerCase() } || letters.all { it.isUpperCase() }) return null
    // Ignore standard Titlecase (only first char uppercase)
    if (letters.first().isUpperCase() && letters.drop(1).all { it.isLowerCase() }) return null

    var offset = 0
    val syllableUpperFlags =
      syllables.map { syl ->
        val slice = letters.substring(offset, (offset + syl.length).coerceAtMost(letters.length))
        offset += syl.length
        slice.any { it.isUpperCase() } && slice.all { it.isUpperCase() || it !in VOWELS.map { v -> v.uppercaseChar() } } && slice.count { it.isUpperCase() } >= slice.count { it.isLowerCase() }
      }
    val upperSyllables = syllableUpperFlags.withIndex().filter { it.value }.map { it.index }
    return if (upperSyllables.size == 1) upperSyllables.first() else null
  }

  /** Checks a Talamik word against the documented phonological rules. */
  fun checkPhonotactics(cleanLower: String): List<PhonotacticWarning> {
    if (cleanLower.isEmpty()) return emptyList()
    val warnings = mutableListOf<PhonotacticWarning>()

    val forbidden = cleanLower.filter { it in FORBIDDEN_LETTERS }.toSet()
    if (forbidden.isNotEmpty()) {
      warnings.add(
        PhonotacticWarning(
          cleanLower,
          "Contains non-Talamik letter(s): ${forbidden.joinToString(", ") { "'$it'" }} (c, q, x are excluded).",
        )
      )
    }

    if (cleanLower.endsWith('y')) {
      warnings.add(
        PhonotacticWarning(
          cleanLower,
          "Word-final 'y' is strictly forbidden in Talamik.",
        )
      )
    }

    // Check consonant clusters
    var cluster = StringBuilder()
    var clusterStart = 0
    for (i in cleanLower.indices) {
      val ch = cleanLower[i]
      if (ch.isLetter() && ch !in VOWELS) {
        if (cluster.isEmpty()) clusterStart = i
        cluster.append(ch)
      } else {
        if (cluster.length >= 2) {
          val cStr = cluster.toString()
          if (clusterStart == 0 && !isValidOnsetCluster(cStr)) {
            warnings.add(
              PhonotacticWarning(
                cleanLower,
                "Cluster '$cStr' violates the fricative (f,v,s,z) + approximant (l,r,w,j) rule.",
              )
            )
          } else if (clusterStart > 0 && !isValidOnsetCluster(cStr)) {
            warnings.add(
              PhonotacticWarning(
                cleanLower,
                "Cluster '$cStr' is not a permitted fricative + approximant cluster (h excluded).",
              )
            )
          }
        }
        cluster = StringBuilder()
      }
    }
    if (cluster.length >= 2) {
      warnings.add(
        PhonotacticWarning(
          cleanLower,
          "Word-final consonant cluster '$cluster' is avoided in Talamik.",
        )
      )
    }

    // Check vowel dissimilation across adjacent syllables
    val syls = syllabify(cleanLower)
    for (i in 0 until syls.size - 1) {
      val v1 = syls[i].firstOrNull { it in VOWELS }
      val v2 = syls[i + 1].firstOrNull { it in VOWELS }
      if (v1 != null && v1 == v2 && v1 != 'e') {
        warnings.add(
          PhonotacticWarning(
            cleanLower,
            "Vowel dissimilation hint: adjacent '$v1' vowels usually mutate the second to 'e'.",
          )
        )
      }
    }

    return warnings
  }

  /**
   * Produces complete phonological analysis, IPA transcription, and Loku-Tame superscript ▽ stress marking.
   */
  fun analyzeWord(
    rawWord: String,
    forceVerbFinalStress: Boolean? = null,
    useLegacyLongY: Boolean = false,
  ): WordPhonology {
    val isAffix = rawWord.startsWith("-")
    val cleanLower = rawWord.lowercase().filter { it.isLetter() }
    if (cleanLower.isEmpty()) {
      return WordPhonology(
        original = rawWord,
        cleanLower = "",
        syllables = emptyList(),
        stressIndex = 0,
        isStressShifted = false,
        stressSource = "",
        ipa = "",
        lokuTameMarked = rawWord,
        warnings = emptyList(),
        hasCluster = false,
        hasY = false,
        hasJ = false,
      )
    }

    val syllables = syllabify(cleanLower)
    val explicitIdx = detectExplicitStressIndex(rawWord, syllables)

    val (stressIndex, isShifted, stressSource) =
      when {
        syllables.size == 1 -> Triple(0, false, "single syllable")
        forceVerbFinalStress == true -> Triple(syllables.lastIndex, true, "final stress (verb)")
        forceVerbFinalStress == false ->
          Triple(syllables.lastIndex - 1, false, "penultimate (default)")
        explicitIdx != null -> {
          val shifted = explicitIdx == syllables.lastIndex
          Triple(explicitIdx, shifted, "explicit stress mark")
        }
        else -> Triple(syllables.lastIndex - 1, false, "penultimate (default)")
      }

    val ipaSyllables =
      syllables.mapIndexed { idx, syl ->
        val transcribed = syllableToIpa(syl, useLegacyLongY)
        if (idx == stressIndex && syllables.size > 1) "ˈ$transcribed" else transcribed
      }
    val ipaBody = ipaSyllables.joinToString(".")
    val ipa = if (isAffix) "[-$ipaBody]" else "[$ipaBody]"

    val lokuTameMarked =
      if (syllables.size == 1) {
        if (isAffix) "-$cleanLower" else cleanLower
      } else {
        val marked =
          syllables.mapIndexed { idx, syl ->
            if (idx == stressIndex) "▽$syl" else syl
          }.joinToString("")
        if (isAffix) "-$marked" else marked
      }

    return WordPhonology(
      original = rawWord,
      cleanLower = cleanLower,
      syllables = syllables,
      stressIndex = stressIndex,
      isStressShifted = isShifted,
      stressSource = stressSource,
      ipa = ipa,
      lokuTameMarked = lokuTameMarked,
      warnings = checkPhonotactics(cleanLower),
      hasCluster = hasValidCluster(cleanLower),
      hasY = 'y' in cleanLower,
      hasJ = 'j' in cleanLower,
    )
  }

  /** Fast inline IPA string without brackets for building sentence-level transcriptions. */
  fun wordIpaCore(
    rawWord: String,
    forceVerbFinalStress: Boolean? = null,
    useLegacyLongY: Boolean = false,
  ): String {
    val analysis = analyzeWord(rawWord, forceVerbFinalStress, useLegacyLongY)
    return analysis.ipa.removePrefix("[").removeSuffix("]")
  }
}
