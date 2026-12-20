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
    }

    val profileFlow: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "Atleta",
            goal = prefs[Keys.GOAL] ?: "Forza & Calisthenics",
            level = prefs[Keys.LEVEL] ?: "Intermedio",
            defaultRestSeconds = prefs[Keys.DEFAULT_REST] ?: 75,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name.trim().ifBlank { "Atleta" }
            prefs[Keys.GOAL] = profile.goal.trim().ifBlank { "Forza & Calisthenics" }
            prefs[Keys.LEVEL] = profile.level
            prefs[Keys.DEFAULT_REST] = profile.defaultRestSeconds.coerceIn(15, 300)
            prefs[Keys.VIBRATION] = profile.vibrationEnabled
            prefs[Keys.SOUND] = profile.soundEnabled
            prefs[Keys.DARK_THEME] = profile.darkTheme
        }
    }
}
