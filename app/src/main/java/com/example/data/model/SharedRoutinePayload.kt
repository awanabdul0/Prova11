package com.example.data.model

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.UUID

/**
 * Payload portatile v1 per esportare/importare schede via JSON, testo o link di test
 * (forzalab://routine?data=...), mantenendo separati profilo personale e test condivisi.
 */
data class SharedRoutinePayload(
    val schemaVersion: Int = 1,
    val name: String,
    val description: String,
    val focusTag: String,
    val estimatedMinutes: Int,
    val authorLabel: String,
    val exercises: List<SharedExerciseItem>
)

data class SharedExerciseItem(
    val exerciseId: String,
    val name: String,
    val category: String,
    val difficulty: String,
    val equipment: String,
    val targetSets: Int,
    val targetReps: String,
    val restSeconds: Int,
    val notes: String,
    val shortDescription: String = "",
    val tutorialSteps: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val primaryMuscles: List<String> = emptyList(),
    val secondaryMuscles: List<String> = emptyList(),
    val benefits: List<String> = emptyList(),
    val sourceUrl: String = ""
)

object RoutineShareCodec {
    private const val DEEP_LINK_PREFIX = "forzalab://routine?data="

    fun buildPayload(
        routine: RoutineWithExercises,
        catalogById: Map<String, ExerciseEntity>,
        authorLabel: String
    ): SharedRoutinePayload {
        val items = routine.sortedItems.map { re ->
            val ex = catalogById[re.exerciseId]
            SharedExerciseItem(
                exerciseId = re.exerciseId,
                name = re.exerciseName,
                category = ex?.category ?: ExerciseCategory.IMPORTATI.name,
                difficulty = ex?.difficulty ?: Difficulty.INTERMEDIO.name,
                equipment = ex?.equipment ?: "Libero",
                targetSets = re.targetSets,
                targetReps = re.targetReps,
                restSeconds = re.restSeconds,
                notes = re.notes,
                shortDescription = ex?.shortDescription.orEmpty(),
                tutorialSteps = ex?.tutorialSteps.orEmpty(),
                commonMistakes = ex?.commonMistakes.orEmpty(),
                primaryMuscles = ex?.primaryMuscles.orEmpty(),
                secondaryMuscles = ex?.secondaryMuscles.orEmpty(),
                benefits = ex?.benefits.orEmpty(),
                sourceUrl = ex?.sourceUrl.orEmpty()
            )
        }
        return SharedRoutinePayload(
            schemaVersion = 1,
            name = routine.routine.name,
            description = routine.routine.description,
            focusTag = routine.routine.focusTag,
            estimatedMinutes = routine.routine.estimatedMinutes,
            authorLabel = authorLabel.ifBlank { "ForzaLab" },
            exercises = items
        )
    }

    fun toJsonString(payload: SharedRoutinePayload, pretty: Boolean = true): String {
        val root = JSONObject()
        root.put("schema", "forzalab.routine")
        root.put("version", payload.schemaVersion)
        root.put("name", payload.name)
        root.put("description", payload.description)
        root.put("focusTag", payload.focusTag)
        root.put("estimatedMinutes", payload.estimatedMinutes)
        root.put("authorLabel", payload.authorLabel)

        val arr = JSONArray()
        payload.exercises.forEach { ex ->
            val obj = JSONObject()
            obj.put("exerciseId", ex.exerciseId)
            obj.put("name", ex.name)
            obj.put("category", ex.category)
            obj.put("difficulty", ex.difficulty)
            obj.put("equipment", ex.equipment)
            obj.put("targetSets", ex.targetSets)
            obj.put("targetReps", ex.targetReps)
            obj.put("restSeconds", ex.restSeconds)
            obj.put("notes", ex.notes)
            if (ex.shortDescription.isNotBlank()) obj.put("shortDescription", ex.shortDescription)
            if (ex.tutorialSteps.isNotEmpty()) obj.put("tutorialSteps", JSONArray(ex.tutorialSteps))
            if (ex.commonMistakes.isNotEmpty()) obj.put("commonMistakes", JSONArray(ex.commonMistakes))
            if (ex.primaryMuscles.isNotEmpty()) obj.put("primaryMuscles", JSONArray(ex.primaryMuscles))
            if (ex.secondaryMuscles.isNotEmpty()) obj.put("secondaryMuscles", JSONArray(ex.secondaryMuscles))
            if (ex.benefits.isNotEmpty()) obj.put("benefits", JSONArray(ex.benefits))
            if (ex.sourceUrl.isNotBlank()) obj.put("sourceUrl", ex.sourceUrl)
            arr.put(obj)
        }
        root.put("exercises", arr)
        return if (pretty) root.toString(2) else root.toString()
    }

    fun toReadableText(payload: SharedRoutinePayload): String = buildString {
        appendLine("SCHEDA FORZALAB — ${payload.name}")
        if (payload.description.isNotBlank()) appendLine(payload.description)
        appendLine("Focus: ${payload.focusTag} • ~${payload.estimatedMinutes} min • Condivisa da: ${payload.authorLabel}")
        appendLine()
        payload.exercises.forEachIndexed { idx, ex ->
            appendLine("${idx + 1}. ${ex.name} — ${ex.targetSets}x${ex.targetReps} (rec. ${ex.restSeconds}s)")
            if (ex.notes.isNotBlank()) appendLine("   Nota: ${ex.notes}")
        }
        appendLine()
        appendLine("Importala in ForzaLab usando il JSON o il link di test.")
    }

    fun toDeepLink(payload: SharedRoutinePayload): String {
        val compact = toJsonString(payload, pretty = false)
        val encoded = Base64.encodeToString(
            compact.toByteArray(StandardCharsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return "$DEEP_LINK_PREFIX$encoded"
    }

    fun parseFromAnyInput(rawInput: String): Result<SharedRoutinePayload> = runCatching {
        val trimmed = rawInput.trim()
        require(trimmed.isNotEmpty()) { "Incolla un JSON o un link ForzaLab valido." }

        val jsonText = when {
            trimmed.startsWith(DEEP_LINK_PREFIX) -> {
                val dataPart = trimmed.removePrefix(DEEP_LINK_PREFIX).substringBefore("&").trim()
                val decoded = Base64.decode(
                    dataPart,
                    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                )
                String(decoded, StandardCharsets.UTF_8)
            }
            trimmed.contains(DEEP_LINK_PREFIX) -> {
                val after = trimmed.substringAfter(DEEP_LINK_PREFIX).substringBefore(" ").substringBefore("\n").substringBefore("&")
                val decoded = Base64.decode(
                    after.trim(),
                    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                )
                String(decoded, StandardCharsets.UTF_8)
            }
            else -> trimmed
        }

        val root = JSONObject(jsonText)
        val name = root.optString("name").trim()
        require(name.isNotEmpty()) { "Il file JSON non contiene il nome della scheda." }

        val exArray = root.optJSONArray("exercises") ?: JSONArray()
        require(exArray.length() > 0) { "La scheda non contiene esercizi." }

        val exercises = buildList {
            for (i in 0 until exArray.length()) {
                val obj = exArray.optJSONObject(i) ?: continue
                val exName = obj.optString("name").trim()
                if (exName.isEmpty()) continue
                add(
                    SharedExerciseItem(
                        exerciseId = obj.optString("exerciseId").ifBlank { "shared_${UUID.randomUUID()}" },
                        name = exName,
                        category = obj.optString("category").ifBlank { ExerciseCategory.IMPORTATI.name },
                        difficulty = obj.optString("difficulty").ifBlank { Difficulty.INTERMEDIO.name },
                        equipment = obj.optString("equipment").ifBlank { "Libero" },
                        targetSets = obj.optInt("targetSets", 3).coerceIn(1, 20),
                        targetReps = obj.optString("targetReps").ifBlank { "10" },
                        restSeconds = obj.optInt("restSeconds", 60).coerceIn(10, 600),
                        notes = obj.optString("notes"),
                        shortDescription = obj.optString("shortDescription"),
                        tutorialSteps = obj.optJSONArray("tutorialSteps").toStringList(),
                        commonMistakes = obj.optJSONArray("commonMistakes").toStringList(),
                        primaryMuscles = obj.optJSONArray("primaryMuscles").toStringList(),
                        secondaryMuscles = obj.optJSONArray("secondaryMuscles").toStringList(),
                        benefits = obj.optJSONArray("benefits").toStringList(),
                        sourceUrl = obj.optString("sourceUrl")
                    )
                )
            }
        }
        require(exercises.isNotEmpty()) { "Nessun esercizio valido trovato nel JSON." }

        SharedRoutinePayload(
            schemaVersion = root.optInt("version", 1),
            name = name,
            description = root.optString("description"),
            focusTag = root.optString("focusTag").ifBlank { "Condivisa" },
            estimatedMinutes = root.optInt("estimatedMinutes", 40).coerceIn(5, 180),
            authorLabel = root.optString("authorLabel").ifBlank { "Amico" },
            exercises = exercises
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }
}
