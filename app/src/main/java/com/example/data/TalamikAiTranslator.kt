package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TalamikAiTranslator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class AiTranslationResult(
  val translation: String,
  val ipa: String,
  val lokuTameStress: String,
  val literalGloss: String,
  val notes: List<String>,
  val modelUsed: String,
)

sealed interface AiTranslationState {
  data object Idle : AiTranslationState
  data object Loading : AiTranslationState
  data class Success(val result: AiTranslationResult) : AiTranslationState
  data class Error(val message: String) : AiTranslationState
}

/**
 * Gemini-powered Talamik translator using Firebase AI Logic (no API key needed).
 * Grounded in the full Talamik grammar and 500-entry lexicon text as system instruction.
 */
class TalamikAiTranslator(private val guideText: String) {

  private val translationSchema =
    Schema.obj(
      properties =
        mapOf(
          "translation" to Schema.string(description = "Best natural translation in the target language"),
          "ipa" to Schema.string(description = "Square-bracket IPA transcription of the Talamik sentence using [ʏ] for y (or [ɪː] if requested) and ˈ before stressed syllables"),
          "lokuTameStress" to Schema.string(description = "Talamik text with superscript downward triangle ▽ placed directly before each stressed syllable in polysyllabic words"),
          "literalGloss" to Schema.string(description = "Concise word-by-word interlinear gloss explaining grammatical particles and choices"),
          "notes" to
            Schema.array(
              items = Schema.string(),
              description = "1 to 3 brief linguistic notes explaining word order, TAM/negation particles, heteronym stress shifts, or disambiguation choices",
            ),
        ),
    )

  private val systemPromptText: String by lazy {
    """
    You are an expert Talamik constructed-language linguist and translator.
    Translate strictly using the Talamik grammar rules, phonology, December 2026 updates, stress-shifted heteronyms, and 500-entry lexicon below.

    Core invariants:
    - Never invent arbitrary English-like roots; prefer exact lexicon words and compounds/particles from the guide.
    - Respect word order: SV, SVO, SVA, SVOA, Passive (V-te ko S), adjectives follow nouns, adverbs follow verbs/objects, possessives (mine, tune, kane) or 'te' follow possessed nouns.
    - Negation 'kume' precedes the verb or tense marker. Yes/no questions append sentence-final 'li' without changing word order.
    - Alphabet excludes c, q, x. Word-final 'y' is strictly forbidden. Only fricative (f, v, s, z — excluding h) + approximant (l, r, w, j) clusters (plus attested sjw-/zjw-) are permitted.
    - Vowel 'y' is short [ʏ] by default (or [ɪː] only if the prompt explicitly asks for legacy long y). Unstressed vowels remain full and unreduced.
    - Default stress is penultimate; the 12 confirmed heteronyms shift to final stress for their verb sense (mark explicitly with ▽ in lokuTameStress and ˈ in ipa).
    - Do not wrap the translation in quotes or markdown.

    === OFFICIAL TALAMIK GRAMMAR & COMPLETE LEXICON ===
    $guideText
    """.trimIndent()
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = translationSchema
          maxOutputTokens = 4096
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = content { text(systemPromptText) },
    )

  private val primaryModel: GenerativeModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel: GenerativeModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (model: GenerativeModel, modelLabel: String) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel, "gemini-4-hydrogen") }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, "gemini-3.5-flash-lite") }
  }

  suspend fun translate(
    input: String,
    mode: TranslationMode,
    useLegacyLongY: Boolean,
    draftOutput: String?,
  ): AiTranslationResult {
    val yRule =
      if (useLegacyLongY) "Use legacy long [ɪː] for vowel 'y' in IPA."
      else "Use updated Dec 2026 short [ʏ] for vowel 'y' in IPA."

    val taskLine =
      when (mode) {
        TranslationMode.EN_TO_TL ->
          "Translate this English text into natural, grammatically accurate Talamik."
        TranslationMode.TL_TO_EN ->
          "Translate this Talamik text into natural English, carefully disambiguating homographs and stress-shifted heteronyms from sentence context."
        TranslationMode.TL_TO_IPA ->
          "Provide the most accurate contextual IPA transcription, Loku-Tame ▽ stress marking, and meaning of this Talamik text, carefully resolving any heteronym stress shifts."
      }

    val draftHint =
      if (!draftOutput.isNullOrBlank()) "\nRule-based draft (for comparison only — improve it if needed): $draftOutput"
      else ""

    val prompt =
      """
      $taskLine
      $yRule$draftHint
      Source text: $input
      """.trimIndent()

    val (jsonString, usedModel) =
      runWithFallback { model, label ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) buffer.append(delta)
        }
        buffer.toString() to label
      }

    if (jsonString.isBlank()) {
      error("Empty translation response. Please try again.")
    }

    val json = JSONObject(jsonString)
    val notesArray = json.optJSONArray("notes")
    val notes =
      if (notesArray != null) {
        (0 until notesArray.length()).mapNotNull { i ->
          notesArray.optString(i).takeIf { it.isNotBlank() }
        }
      } else emptyList()

    return AiTranslationResult(
      translation = json.getString("translation").trim(),
      ipa = json.optString("ipa").trim(),
      lokuTameStress = json.optString("lokuTameStress").trim(),
      literalGloss = json.optString("literalGloss").trim(),
      notes = notes,
      modelUsed = usedModel,
    )
  }
}
