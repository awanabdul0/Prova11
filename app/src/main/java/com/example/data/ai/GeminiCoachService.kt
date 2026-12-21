package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.Difficulty
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseEntity
import com.example.data.model.encodeStringList
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiCoachService"
// Fast interactive-first routing: flash-lite MINIMAL cuts latency dramatically, hydrogen LOW acts as failover.
private const val PRIMARY_MODEL = "gemini-3.5-flash-lite"
private const val FALLBACK_MODEL = "gemini-4-hydrogen"
private const val PRIMARY_TIMEOUT_MS = 12_000L
private const val FALLBACK_TIMEOUT_MS = 25_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class RecognizedExerciseDraft(
    val name: String,
    val category: ExerciseCategory,
    val difficulty: Difficulty,
    val equipment: String,
    val shortDescription: String,
    val tutorialSteps: List<String>,
    val commonMistakes: List<String>,
    val primaryMuscles: List<String>,
    val secondaryMuscles: List<String>,
    val benefits: List<String>,
    val defaultSets: Int,
    val defaultReps: String,
    val defaultRestSeconds: Int,
    val confidenceNote: String
) {
    fun toEntity(sourceUrl: String = ""): ExerciseEntity = ExerciseEntity(
        id = "custom_${UUID.randomUUID()}",
        name = name.trim().ifBlank { "Esercizio Importato" },
        category = category.name,
        difficulty = difficulty.name,
        equipment = equipment.trim().ifBlank { "Corpo libero" },
        shortDescription = shortDescription.trim().ifBlank { "Esercizio riconosciuto con ForzaLab AI." },
        tutorialStepsJson = encodeStringList(tutorialSteps),
        commonMistakesJson = encodeStringList(commonMistakes),
        primaryMusclesJson = encodeStringList(primaryMuscles),
        secondaryMusclesJson = encodeStringList(secondaryMuscles),
        benefitsJson = encodeStringList(benefits),
        defaultSets = defaultSets.coerceIn(1, 15),
        defaultReps = defaultReps.trim().ifBlank { "10-12" },
        defaultRestSeconds = defaultRestSeconds.coerceIn(15, 300),
        sourceUrl = sourceUrl.trim(),
        isCustom = true
    )
}

class GeminiCoachService {

    private val coachSystemInstruction = content {
        text(
            """
            Sei il Coach AI di ForzaLab, app per allenarsi A CASA SENZA ATTREZZI (solo corpo libero).
            Rispondi SEMPRE in italiano, in modo diretto, essenziale e pratico (massimo 3-4 punti brevi).
            Non proporre pesi, manubri, bilancieri, panche o sbarre salvo richiesta esplicita.
            Indica brevemente quale muscolo migliora e come eseguirlo bene.
            Se ci sono dolori acuti, consiglia un professionista.
            """.trimIndent()
        )
    }

    // Usiamo Schema.string con i valori ammessi nella descrizione per evitare rifiuti strict enum HTTP 400
    private val exerciseSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Nome preciso dell'esercizio in italiano"),
            "category" to Schema.string(
                description = "Esattamente uno tra: PUSH_UP, CORPO_LIBERO, GAMBE, CORE, IMPORTATI"
            ),
            "difficulty" to Schema.string(
                description = "Esattamente uno tra: PRINCIPIANTE, INTERMEDIO, AVANZATO"
            ),
            "equipment" to Schema.string(description = "Scrivi 'Senza attrezzi' per esercizi a casa a corpo libero"),
            "shortDescription" to Schema.string(description = "Breve descrizione sintetica in italiano (1 frase)"),
            "tutorialSteps" to Schema.array(
                items = Schema.string(),
                description = "3-5 passaggi pratici e numerati per eseguire bene l'esercizio"
            ),
            "commonMistakes" to Schema.array(
                items = Schema.string(),
                description = "2-4 errori comuni da evitare"
            ),
            "primaryMuscles" to Schema.array(
                items = Schema.string(),
                description = "Muscoli principali coinvolti"
            ),
            "secondaryMuscles" to Schema.array(
                items = Schema.string(),
                description = "Muscoli secondari o stabilizzatori"
            ),
            "benefits" to Schema.array(
                items = Schema.string(),
                description = "2-3 risultati concreti che si ottengono allenandolo"
            ),
            "defaultSets" to Schema.integer(description = "Numero di serie consigliate (1-6)"),
            "defaultReps" to Schema.string(description = "Range ripetizioni o durata (es. 8-12 o 30-45s)"),
            "defaultRestSeconds" to Schema.integer(description = "Recupero consigliato in secondi (30-180)"),
            "confidenceNote" to Schema.string(description = "Nota breve su cosa hai riconosciuto e eventuali limiti")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 700
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createExerciseParserModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = exerciseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.MINIMAL) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.LOW) }

    private val primaryParserModel by lazy { createExerciseParserModel(PRIMARY_MODEL, ThinkingLevel.MINIMAL) }
    private val fallbackParserModel by lazy { createExerciseParserModel(FALLBACK_MODEL, ThinkingLevel.LOW) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendCoachMessageStream(
        history: List<Content>,
        userMessage: String,
        profileContext: String,
        onPartialText: (String) -> Unit
    ): String {
        val enrichedPrompt = if (profileContext.isNotBlank()) {
            "[Contesto atleta: $profileContext]\n\n$userMessage"
        } else {
            userMessage
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun extractExerciseFromText(
        sourceText: String,
        sourceUrl: String = ""
    ): RecognizedExerciseDraft {
        val prompt = buildString {
            appendLine("Analizza questo contenuto proveniente da un video fitness / TikTok e identifica l'esercizio principale.")
            appendLine("Restituisci un JSON conforme allo schema in italiano.")
            if (sourceUrl.isNotBlank()) appendLine("Link sorgente: $sourceUrl")
            appendLine("Testo / didascalia / note:")
            appendLine(sourceText)
        }

        val jsonText = runWithFallback(primaryParserModel, fallbackParserModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }
        return parseExerciseDraftJson(jsonText)
    }

    /**
     * Analizza uno screenshot o frame (e opzionalmente la didascalia TikTok) con input multimodale.
     */
    suspend fun extractExerciseFromImage(
        bitmap: Bitmap,
        jpegBytes: ByteArray? = null,
        extraNotes: String = "",
        sourceUrl: String = ""
    ): RecognizedExerciseDraft {
        val instruction = buildString {
            appendLine("Osserva attentamente questo screenshot o fotogramma di un video fitness (es. TikTok).")
            appendLine("Riconosci l'esercizio mostrato dalla postura, attrezzatura o eventuale testo sovrimpresso nell'immagine.")
            appendLine("Compila tutti i campi dello schema JSON in italiano con passaggi precisi, errori comuni, muscoli e benefici.")
            if (sourceUrl.isNotBlank()) appendLine("Link sorgente: $sourceUrl")
            if (extraNotes.isNotBlank()) appendLine("Contesto / note aggiuntive: $extraNotes")
        }

        val prompt = content {
            if (jpegBytes != null && jpegBytes.isNotEmpty()) {
                inlineData(jpegBytes, "image/jpeg")
            } else {
                image(bitmap)
            }
            text(instruction)
        }

        val jsonText = runWithFallback(primaryParserModel, fallbackParserModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }
        return parseExerciseDraftJson(jsonText)
    }

    private fun parseExerciseDraftJson(rawJson: String): RecognizedExerciseDraft {
        require(rawJson.isNotBlank()) { "Il modello ha restituito una risposta vuota." }
        val json = JSONObject(rawJson.trim())
        return RecognizedExerciseDraft(
            name = json.optString("name", "Esercizio da verificare"),
            category = ExerciseCategory.fromName(json.optString("category", "IMPORTATI")),
            difficulty = Difficulty.fromName(json.optString("difficulty", "INTERMEDIO")),
            equipment = json.optString("equipment", "Corpo libero"),
            shortDescription = json.optString("shortDescription", ""),
            tutorialSteps = json.optJSONArray("tutorialSteps").toList(),
            commonMistakes = json.optJSONArray("commonMistakes").toList(),
            primaryMuscles = json.optJSONArray("primaryMuscles").toList(),
            secondaryMuscles = json.optJSONArray("secondaryMuscles").toList(),
            benefits = json.optJSONArray("benefits").toList(),
            defaultSets = json.optInt("defaultSets", 3).coerceIn(1, 15),
            defaultReps = json.optString("defaultReps", "10-12"),
            defaultRestSeconds = json.optInt("defaultRestSeconds", 60).coerceIn(15, 300),
            confidenceNote = json.optString("confidenceNote", "Verifica i dettagli prima di salvare.")
        )
    }

    private fun JSONArray?.toList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }
}
