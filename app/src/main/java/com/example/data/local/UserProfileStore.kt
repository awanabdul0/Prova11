package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "forzalab_profile"
)

class UserProfileStore(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val GOAL = stringPreferencesKey("goal")
        val LEVEL = stringPreferencesKey("level")
        val DEFAULT_REST = intPreferencesKey("default_rest_seconds")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val XP = intPreferencesKey("xp")
        val TOTAL_SETS = intPreferencesKey("total_sets_completed")
        val TOTAL_WORKOUTS = intPreferencesKey("total_workouts_completed")
        val PUSHUP_SETS = intPreferencesKey("pushup_sets_completed")
        val CORE_SETS = intPreferencesKey("core_sets_completed")
        val LEG_SETS = intPreferencesKey("leg_sets_completed")
    }

    val profileFlow: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "Atleta",
            goal = prefs[Keys.GOAL] ?: "Forza a casa",
            level = prefs[Keys.LEVEL] ?: "Intermedio",
            defaultRestSeconds = prefs[Keys.DEFAULT_REST] ?: 60,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            xp = prefs[Keys.XP] ?: 0,
            totalSetsCompleted = prefs[Keys.TOTAL_SETS] ?: 0,
            totalWorkoutsCompleted = prefs[Keys.TOTAL_WORKOUTS] ?: 0,
            pushUpSetsCompleted = prefs[Keys.PUSHUP_SETS] ?: 0,
            coreSetsCompleted = prefs[Keys.CORE_SETS] ?: 0,
            legSetsCompleted = prefs[Keys.LEG_SETS] ?: 0
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name.trim().ifBlank { "Atleta" }
            prefs[Keys.GOAL] = profile.goal.trim().ifBlank { "Forza a casa" }
            prefs[Keys.LEVEL] = profile.level
            prefs[Keys.DEFAULT_REST] = profile.defaultRestSeconds.coerceIn(15, 300)
            prefs[Keys.VIBRATION] = profile.vibrationEnabled
            prefs[Keys.SOUND] = profile.soundEnabled
            prefs[Keys.DARK_THEME] = profile.darkTheme
            prefs[Keys.XP] = profile.xp.coerceAtLeast(0)
            prefs[Keys.TOTAL_SETS] = profile.totalSetsCompleted.coerceAtLeast(0)
            prefs[Keys.TOTAL_WORKOUTS] = profile.totalWorkoutsCompleted.coerceAtLeast(0)
            prefs[Keys.PUSHUP_SETS] = profile.pushUpSetsCompleted.coerceAtLeast(0)
            prefs[Keys.CORE_SETS] = profile.coreSetsCompleted.coerceAtLeast(0)
            prefs[Keys.LEG_SETS] = profile.legSetsCompleted.coerceAtLeast(0)
        }
    }

    suspend fun awardSetXp(
        deltaXp: Int,
        deltaSets: Int,
        categoryTag: String
    ) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.XP] = ((prefs[Keys.XP] ?: 0) + deltaXp).coerceAtLeast(0)
            prefs[Keys.TOTAL_SETS] = ((prefs[Keys.TOTAL_SETS] ?: 0) + deltaSets).coerceAtLeast(0)
            when (categoryTag) {
                "PUSH_UP" -> prefs[Keys.PUSHUP_SETS] = ((prefs[Keys.PUSHUP_SETS] ?: 0) + deltaSets).coerceAtLeast(0)
                "CORE" -> prefs[Keys.CORE_SETS] = ((prefs[Keys.CORE_SETS] ?: 0) + deltaSets).coerceAtLeast(0)
                "GAMBE" -> prefs[Keys.LEG_SETS] = ((prefs[Keys.LEG_SETS] ?: 0) + deltaSets).coerceAtLeast(0)
            }
        }
    }

    suspend fun awardWorkoutBonus(bonusXp: Int) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.XP] = ((prefs[Keys.XP] ?: 0) + bonusXp).coerceAtLeast(0)
            prefs[Keys.TOTAL_WORKOUTS] = (prefs[Keys.TOTAL_WORKOUTS] ?: 0) + 1
        }
    }
}
