package com.dawid.frontend.dataStore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore by preferencesDataStore("user_settings")

class SettingsRepository(private val context: Context) {
    private val DARK_MODE_KEY = stringPreferencesKey("dark_mode_enabled")

    val themeModeFlow: Flow<String> = context.settingsDataStore.data
        .map { preferences ->  preferences[DARK_MODE_KEY] ?: "system" }


    suspend fun setThemeMode(mode: String) {
        context.settingsDataStore.edit {
            preferences -> preferences[DARK_MODE_KEY] = mode
        }
    }
}