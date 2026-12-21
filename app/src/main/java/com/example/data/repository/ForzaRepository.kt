package com.example.data.repository

import com.example.data.db.ForzaDao
import com.example.data.local.UserProfileStore
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SessionWithSets
import com.example.data.model.SharedRoutinePayload
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.WorkoutSessionEntity
import com.example.data.model.WorkoutSetLogEntity
import com.example.data.model.encodeStringList
import com.example.data.seed.ExerciseSeedData
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ForzaRepository(
    private val dao: ForzaDao,
    private val profileStore: UserProfileStore
) {
    val exercises: Flow<List<ExerciseEntity>> = dao.observeAllExercises()
    val routines: Flow<List<RoutineWithExercises>> = dao.observeAllRoutinesWithExercises()
    val sessions: Flow<List<SessionWithSets>> = dao.observeAllSessionsWithSets()
    val userProfile: Flow<UserProfile> = profileStore.profileFlow

    suspend fun ensureSeeded() {
        if (dao.getExerciseCount() == 0) {
            dao.insertExercisesIgnore(ExerciseSeedData.exercises)
        }
        if (dao.getRoutineCount() == 0) {
            ExerciseSeedData.starterRoutines.forEach { dao.insertRoutine(it) }
            dao.insertRoutineExercises(ExerciseSeedData.starterRoutineExercises)
        }
    }

    suspend fun saveProfile(profile: UserProfile) {
        profileStore.updateProfile(profile)
    }

    suspend fun awardSetXp(deltaXp: Int, deltaSets: Int, categoryTag: String) {
        profileStore.awardSetXp(deltaXp, deltaSets, categoryTag)
    }

    suspend fun awardWorkoutBonus(bonusXp: Int) {
        profileStore.awardWorkoutBonus(bonusXp)
    }

    suspend fun saveExercise(exercise: ExerciseEntity) {
        dao.insertExercise(exercise)
    }

    suspend fun deleteCustomExercise(exerciseId: String) {
        dao.deleteCustomExercise(exerciseId)
    }

    suspend fun createRoutine(name: String, description: String, focusTag: String, estimatedMinutes: Int = 40): String {
        val id = "routine_${UUID.randomUUID()}"
        dao.insertRoutine(
            WorkoutRoutineEntity(
                id = id,
                name = name.trim(),
                description = description.trim(),
                focusTag = focusTag.trim().ifBlank { "Generale" },
                estimatedMinutes = estimatedMinutes.coerceIn(10, 180)
            )
        )
        return id
    }

    suspend fun updateRoutine(routine: WorkoutRoutineEntity) {
        dao.updateRoutine(routine)
    }

    suspend fun deleteRoutine(routineId: String) {
        dao.deleteRoutine(routineId)
    }

    suspend fun addExerciseToRoutine(
        routineId: String,
        exercise: ExerciseEntity,
        targetSets: Int = exercise.defaultSets,
        targetReps: String = exercise.defaultReps,
        restSeconds: Int = exercise.defaultRestSeconds,
        notes: String = ""
    ) {
        val nextIndex = dao.getNextOrderIndex(routineId)
        dao.insertRoutineExercise(
            RoutineExerciseEntity(
                id = "re_${UUID.randomUUID()}",
                routineId = routineId,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                orderIndex = nextIndex,
                targetSets = targetSets.coerceIn(1, 20),
                targetReps = targetReps.ifBlank { "10" },
                restSeconds = restSeconds.coerceIn(10, 600),
                notes = notes
            )
        )
    }

    suspend fun removeRoutineExercise(id: String) {
        dao.deleteRoutineExercise(id)
    }

    suspend fun importSharedRoutineToPersonal(payload: SharedRoutinePayload): String {
        val routineId = "routine_${UUID.randomUUID()}"
        dao.insertRoutine(
            WorkoutRoutineEntity(
                id = routineId,
                name = payload.name,
                description = payload.description.ifBlank { "Importata da ${payload.authorLabel}" },
                focusTag = payload.focusTag.ifBlank { "Condivisa" },
                estimatedMinutes = payload.estimatedMinutes,
                isSharedOrigin = true
            )
        )

        val routineItems = payload.exercises.mapIndexed { idx, item ->
            val existing = dao.getExerciseById(item.exerciseId)
            val resolvedId = if (existing != null) {
                existing.id
            } else {
                val newExId = item.exerciseId.ifBlank { "shared_${UUID.randomUUID()}" }
                dao.insertExercise(
                    ExerciseEntity(
                        id = newExId,
                        name = item.name,
                        category = item.category,
                        difficulty = item.difficulty,
                        equipment = item.equipment,
                        shortDescription = item.shortDescription.ifBlank { "Esercizio importato da scheda condivisa." },
                        tutorialStepsJson = encodeStringList(
                            item.tutorialSteps.ifEmpty { listOf("Controlla la postura, esegui lentamente e respira in modo regolare.") }
                        ),
                        commonMistakesJson = encodeStringList(
                            item.commonMistakes.ifEmpty { listOf("Non usare slancio e mantieni sempre la tecnica pulita.") }
                        ),
                        primaryMusclesJson = encodeStringList(item.primaryMuscles.ifEmpty { listOf("Full body") }),
                        secondaryMusclesJson = encodeStringList(item.secondaryMuscles),
                        benefitsJson = encodeStringList(
                            item.benefits.ifEmpty { listOf("Amplia la tua varietà di allenamento.") }
                        ),
                        defaultSets = item.targetSets,
                        defaultReps = item.targetReps,
                        defaultRestSeconds = item.restSeconds,
                        sourceUrl = item.sourceUrl,
                        isCustom = true
                    )
                )
                newExId
            }

            RoutineExerciseEntity(
                id = "re_${UUID.randomUUID()}",
                routineId = routineId,
                exerciseId = resolvedId,
                exerciseName = item.name,
                orderIndex = idx,
                targetSets = item.targetSets,
                targetReps = item.targetReps,
                restSeconds = item.restSeconds,
                notes = item.notes
            )
        }
        dao.insertRoutineExercises(routineItems)
        return routineId
    }

    suspend fun saveCompletedSession(
        session: WorkoutSessionEntity,
        setLogs: List<WorkoutSetLogEntity>
    ) {
        dao.insertSession(session)
        if (setLogs.isNotEmpty()) {
            dao.insertSetLogs(setLogs)
        }
    }

    suspend fun deleteSession(sessionId: String) {
        dao.deleteSession(sessionId)
    }

    suspend fun clearAllSessions() {
        dao.clearAllSessions()
    }
}
