package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray

enum class ExerciseCategory(val label: String) {
    PUSH_UP("Push-up"),
    CORPO_LIBERO("Parte alta"),
    GAMBE("Gambe"),
    CORE("Core"),
    IMPORTATI("Importati");

    companion object {
        fun fromName(raw: String): ExerciseCategory =
            when (raw.trim().uppercase()) {
                "PESI" -> GAMBE
                else -> entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
                    ?: entries.firstOrNull { it.label.equals(raw, ignoreCase = true) }
                    ?: IMPORTATI
            }
    }
}

enum class Difficulty(val label: String) {
    PRINCIPIANTE("Principiante"),
    INTERMEDIO("Intermedio"),
    AVANZATO("Avanzato");

    companion object {
        fun fromName(raw: String): Difficulty =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
                ?: entries.firstOrNull { it.label.equals(raw, ignoreCase = true) }
                ?: INTERMEDIO
    }
}

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val difficulty: String,
    val equipment: String,
    val shortDescription: String,
    val tutorialStepsJson: String,
    val commonMistakesJson: String,
    val primaryMusclesJson: String,
    val secondaryMusclesJson: String,
    val benefitsJson: String,
    val defaultSets: Int = 3,
    val defaultReps: String = "10-12",
    val defaultRestSeconds: Int = 60,
    val sourceUrl: String = "",
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: ExerciseCategory get() = ExerciseCategory.fromName(category)
    val difficultyEnum: Difficulty get() = Difficulty.fromName(difficulty)
    val tutorialSteps: List<String> get() = decodeStringList(tutorialStepsJson)
    val commonMistakes: List<String> get() = decodeStringList(commonMistakesJson)
    val primaryMuscles: List<String> get() = decodeStringList(primaryMusclesJson)
    val secondaryMuscles: List<String> get() = decodeStringList(secondaryMusclesJson)
    val benefits: List<String> get() = decodeStringList(benefitsJson)
}

fun encodeStringList(items: List<String>): String {
    val array = JSONArray()
    items.map { it.trim() }.filter { it.isNotEmpty() }.forEach { array.put(it) }
    return array.toString()
}

fun decodeStringList(json: String): List<String> = try {
    val array = JSONArray(json)
    buildList {
        for (i in 0 until array.length()) {
            val value = array.optString(i).trim()
            if (value.isNotEmpty()) add(value)
        }
    }
} catch (_: Exception) {
    emptyList()
}
