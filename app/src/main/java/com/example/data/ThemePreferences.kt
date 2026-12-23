package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.LuxuryTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sanctuaryDataStore by preferencesDataStore(name = "ds_global_studio_prefs")

class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("preferred_luxury_theme")

    val selectedTheme: Flow<LuxuryTheme> = context.sanctuaryDataStore.data.map { prefs ->
        LuxuryTheme.fromId(prefs[themeKey])
    }

    suspend fun saveTheme(theme: LuxuryTheme) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[themeKey] = theme.id
        }
    }
}
