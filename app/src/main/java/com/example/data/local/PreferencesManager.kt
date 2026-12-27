package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.paperPrepDataStore: DataStore<Preferences> by preferencesDataStore(name = "paperprep_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val chunkSize: Int = 10,
    val negativeMarkingEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CHUNK_SIZE = intPreferencesKey("chunk_size")
        val NEGATIVE_MARKING = booleanPreferencesKey("negative_marking_enabled")
    }

    val preferences: Flow<UserPreferences> = context.paperPrepDataStore.data.map { prefs ->
        val rawChunk = prefs[Keys.CHUNK_SIZE] ?: 10
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            chunkSize = if (rawChunk == 15) 15 else 10,
            negativeMarkingEnabled = prefs[Keys.NEGATIVE_MARKING] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.paperPrepDataStore.edit { it[Keys.THEME_MODE] = mode.storageKey }
    }

    suspend fun setChunkSize(size: Int) {
        val normalized = if (size == 15) 15 else 10
        context.paperPrepDataStore.edit { it[Keys.CHUNK_SIZE] = normalized }
    }

    suspend fun setNegativeMarkingEnabled(enabled: Boolean) {
        context.paperPrepDataStore.edit { it[Keys.NEGATIVE_MARKING] = enabled }
    }
}
