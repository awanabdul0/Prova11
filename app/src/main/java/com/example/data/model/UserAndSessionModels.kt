package com.example.data.model

data class UserProfile(
    val name: String = "Atleta",
    val goal: String = "Forza a casa",
    val level: String = "Intermedio",
    val defaultRestSeconds: Int = 60,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val xp: Int = 0,
    val totalSetsCompleted: Int = 0,
    val totalWorkoutsCompleted: Int = 0,
    val pushUpSetsCompleted: Int = 0,
    val coreSetsCompleted: Int = 0,
    val legSetsCompleted: Int = 0
)

/**
 * Stato in-memory per un singolo set durante l'allenamento attivo.
 */
data class ActiveSetState(
    val id: String,
    val setNumber: Int,
    val repsText: String,
    val weightKgText: String,
    val completed: Boolean = false
)

/**
 * Stato in-memory per un esercizio nella sessione attiva.
 */
data class ActiveExerciseState(
    val exerciseId: String,
    val name: String,
    val targetReps: String,
    val restSeconds: Int,
    val note: String = "",
    val sets: List<ActiveSetState>
)

/**
 * Sessione di allenamento attiva (puo essere Personale o Modalita Test Condivisa).
 */
data class ActiveWorkoutState(
    val routineId: String?,
    val routineName: String,
    val isTestSandbox: Boolean,
    val startedAt: Long = System.currentTimeMillis(),
    val exercises: List<ActiveExerciseState>
) {
    val completedSetsCount: Int
        get() = exercises.sumOf { ex -> ex.sets.count { it.completed } }

    val totalSetsCount: Int
        get() = exercises.sumOf { it.sets.size }

    val totalVolumeKg: Double
        get() = exercises.sumOf { ex ->
            ex.sets.filter { it.completed }.sumOf { s ->
                val reps = s.repsText.toIntOrNull() ?: 0
                val kg = s.weightKgText.replace(",", ".").toDoubleOrNull() ?: 0.0
                reps * kg
            }
        }
}
