package com.example

import com.example.data.LexiconFilterState
import com.example.data.LexiconSortOrder
import com.example.data.SearchScope
import com.example.data.TalamikGuideRepository
import com.example.data.TalamikPhonology
import com.example.data.TranslationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class TalamikEngineTest {

  private lateinit var repo: TalamikGuideRepository

  @Before
  fun setUp() {
    val file = File("src/main/assets/Talamik_Grammar_and_Complete_Lexicon.txt")
    val resolved = if (file.exists()) file else File("app/src/main/assets/Talamik_Grammar_and_Complete_Lexicon.txt")
    val text = resolved.readText(Charsets.UTF_8)
    repo = TalamikGuideRepository(TalamikGuideRepository.parseLexiconFromText(text), text.toByteArray().size)
  }

  @Test
  fun parsesAll500LexiconEntries() {
    assertEquals(500, repo.allEntries.size)
    assertEquals("mi", repo.allEntries.first().talamik)
    assertEquals("kyme", repo.allEntries.last().talamik)
    assertTrue(repo.allEntries.any { it.talamik == "-te" })
  }

  @Test
  fun syllabifiesAndTranscribesIpaAccurately() {
    assertEquals(listOf("ta", "la", "mi", "ke"), TalamikPhonology.syllabify("Talamike"))
    assertEquals("[ta.la.ˈmi.ke]", TalamikPhonology.analyzeWord("Talamike").ipa)
    assertEquals("[lo.ˈki.me]", TalamikPhonology.analyzeWord("lokime").ipa)
    assertEquals("[ˈsjwe.li]", TalamikPhonology.analyzeWord("sjweli").ipa)
    assertEquals("[ˈtʏ.ma]", TalamikPhonology.analyzeWord("tyma", forceVerbFinalStress = false).ipa)
    assertEquals("[tʏ.ˈma]", TalamikPhonology.analyzeWord("tyma", forceVerbFinalStress = true).ipa)
    assertEquals("[ˈtɪː.ma]", TalamikPhonology.analyzeWord("tyma", useLegacyLongY = true).ipa)
  }

  @Test
  fun detectsExplicitCapitalizationStressInHeteronymExamples() {
    val result = repo.translator.translate("TAme taME kile.", TranslationMode.TL_TO_IPA)
    assertEquals("[ˈta.me ta.ˈme ˈki.le.]", result.ipaOutput)
    assertTrue(result.tokens[0].isHeteronym)
    assertFalse(result.tokens[0].isVerbStress)
    assertTrue(result.tokens[1].isVerbStress)
  }

  @Test
  fun flagsPhonotacticViolations() {
    val warnings = TalamikPhonology.checkPhonotactics("caty")
    assertTrue(warnings.any { it.message.contains("'c'") })
    assertTrue(warnings.any { it.message.contains("Word-final 'y'") })
    val clusterWarnings = TalamikPhonology.checkPhonotactics("hlame")
    assertTrue(clusterWarnings.any { it.message.contains("hl") })
    val dissimWarnings = TalamikPhonology.checkPhonotactics("taka")
    assertTrue(dissimWarnings.any { it.message.contains("dissimilation") })
  }

  @Test
  fun translatesEnglishToTalamikWithGrammarRules() {
    val poss = repo.translator.translate("my song", TranslationMode.EN_TO_TL)
    assertEquals("Loke mine", poss.output)

    val adj = repo.translator.translate("big hawk", TranslationMode.EN_TO_TL)
    assertEquals("Talu tako", adj.output)

    val yn = repo.translator.translate("Does the hawk sing a song?", TranslationMode.EN_TO_TL)
    assertTrue(yn.output.endsWith("li?"))
  }

  @Test
  fun translatesTalamikToEnglishPassiveAndQuestion() {
    val q = repo.translator.translate("Talu mika loke li?", TranslationMode.TL_TO_EN)
    assertTrue(q.output.endsWith("?"))
    assertTrue(q.grammarNotes.any { it.contains("yes/no") })

    val p = repo.translator.translate("Mikate vrali ko talu.", TranslationMode.TL_TO_EN)
    assertTrue(p.grammarNotes.any { it.contains("Passive") })
  }

  @Test
  fun filtersAndSearchesLexiconCorrectly() {
    val heteroWords =
      repo.filterEntries(LexiconFilterState(onlyHeteronyms = true))
        .map { it.talamik.lowercase() }
        .toSet()
    assertEquals(12, heteroWords.size)

    val englishMatches =
      repo.filterEntries(LexiconFilterState(query = "glacier", searchScope = SearchScope.ENGLISH))
    assertTrue(englishMatches.any { it.talamik == "kila" })

    val ipaMatches =
      repo.filterEntries(LexiconFilterState(query = "sjw", searchScope = SearchScope.IPA))
    assertTrue(ipaMatches.any { it.talamik == "sjweli" })

    val clusterMatches = repo.filterEntries(LexiconFilterState(onlyClusters = true))
    assertTrue(clusterMatches.isNotEmpty())
    assertTrue(clusterMatches.all { TalamikPhonology.hasValidCluster(it.talamik) })

    val sortedAlpha = repo.filterEntries(LexiconFilterState(sortOrder = LexiconSortOrder.TALAMIK_ASC))
    assertTrue(sortedAlpha.first().talamik <= sortedAlpha.last().talamik)
  }

  @Test
  fun ipaGuideCoversAll23LettersAndStressMarks() {
    val letters = com.example.data.TalamikIpaGuideData.SYMBOLS
      .filter { it.category != com.example.data.IpaCategory.STRESS }
      .map { it.letter.first() }
      .toSet()
    assertEquals(TalamikPhonology.VALID_ALPHABET, letters)
    val vowels = com.example.data.TalamikIpaGuideData.SYMBOLS
      .filter { it.category == com.example.data.IpaCategory.VOWEL }
    assertEquals(6, vowels.size)
    assertTrue(
      vowels.all {
        val f = it.vowelFrontness
        val h = it.vowelHeight
        f != null && h != null && f in 0f..1f && h in 0f..1f
      }
    )
    val marks = com.example.data.TalamikIpaGuideData.SYMBOLS
      .filter { it.category == com.example.data.IpaCategory.STRESS }
      .map { it.ipa }
      .toSet()
    assertEquals(setOf("ˈ", ".", "▽"), marks)
  }
}
