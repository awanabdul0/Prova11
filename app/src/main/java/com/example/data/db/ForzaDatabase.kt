package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineExerciseEntity
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.WorkoutSessionEntity
import com.example.data.model.WorkoutSetLogEntity

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutRoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ForzaDatabase : RoomDatabase() {
    abstract fun forzaDao(): ForzaDao

    companion object {
        @Volatile
        private var INSTANCE: ForzaDatabase? = null

        fun getInstance(context: Context): ForzaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ForzaDatabase::class.java,
                    "forzalab_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
