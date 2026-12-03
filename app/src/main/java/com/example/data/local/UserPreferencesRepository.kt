package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ExperienceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mecanico_prefs")

class UserPreferencesRepository(private val context: Context) {
    private val modeKey = stringPreferencesKey("experience_mode")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val currencyKey = stringPreferencesKey("currency_code")

    val experienceMode: Flow<ExperienceMode> = context.dataStore.data.map { prefs ->
        when (prefs[modeKey]) {
            ExperienceMode.PROFESSIONAL.name -> ExperienceMode.PROFESSIONAL
            else -> ExperienceMode.BEGINNER
        }
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    val currencyCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[currencyKey] ?: "USD"
    }

    suspend fun setExperienceMode(mode: ExperienceMode) {
        context.dataStore.edit { it[modeKey] = mode.name }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[darkThemeKey] = dark }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[currencyKey] = code }
    }
}
