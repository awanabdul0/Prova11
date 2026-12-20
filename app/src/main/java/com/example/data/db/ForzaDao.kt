package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SessionWithSets
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.WorkoutSessionEntity
import com.example.data.model.WorkoutSetLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ForzaDao {

    // Exercises
    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, category ASC, name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getExerciseById(id: String): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExercisesIgnore(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomExercise(id: String)

    // Routines
    @Transaction
    @Query("SELECT * FROM workout_routines ORDER BY createdAt DESC")
    fun observeAllRoutinesWithExercises(): Flow<List<RoutineWithExercises>>

    @Query("SELECT COUNT(*) FROM workout_routines")
    suspend fun getRoutineCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity)

    @Update
    suspend fun updateRoutine(routine: WorkoutRoutineEntity)

    @Query("DELETE FROM workout_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercise(item: RoutineExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) + 1 FROM routine_exercises WHERE routineId = :routineId")
    suspend fun getNextOrderIndex(routineId: String): Int

    @Query("DELETE FROM routine_exercises WHERE id = :id")
    suspend fun deleteRoutineExercise(id: String)

    // Workout History
    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY finishedAt DESC")
    fun observeAllSessionsWithSets(): Flow<List<SessionWithSets>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(sets: List<WorkoutSetLogEntity>)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearAllSessions()
}
