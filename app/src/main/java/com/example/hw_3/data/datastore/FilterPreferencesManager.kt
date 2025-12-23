package com.example.hw_3.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.hw_3.data.model.FilterPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Расширение для создания DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_preferences")

// Ключи для хранения настроек
private object PreferencesKeys {
    val JOKE_TYPE = stringPreferencesKey("joke_type")
    val JOKE_COUNT = intPreferencesKey("joke_count")
    val SEARCH_TEXT = stringPreferencesKey("search_text")
}

class FilterPreferencesManager(private val context: Context) {
    
    // Получить поток настроек фильтров
    val filterPreferences: Flow<FilterPreferences> = context.dataStore.data.map { preferences ->
        FilterPreferences(
            jokeType = preferences[PreferencesKeys.JOKE_TYPE] ?: "all",
            jokeCount = preferences[PreferencesKeys.JOKE_COUNT] ?: 5,
            searchText = preferences[PreferencesKeys.SEARCH_TEXT] ?: ""
        )
    }
    
    // Сохранить настройки фильтров
    suspend fun saveFilterPreferences(preferences: FilterPreferences) {
        context.dataStore.edit { settings ->
            settings[PreferencesKeys.JOKE_TYPE] = preferences.jokeType
            settings[PreferencesKeys.JOKE_COUNT] = preferences.jokeCount
            settings[PreferencesKeys.SEARCH_TEXT] = preferences.searchText
        }
    }
    
    // Получить текущие настройки (синхронно, для одноразового чтения)
    suspend fun getFilterPreferences(): FilterPreferences {
        val prefs = context.dataStore.data.first()
        return FilterPreferences(
            jokeType = prefs[PreferencesKeys.JOKE_TYPE] ?: "all",
            jokeCount = prefs[PreferencesKeys.JOKE_COUNT] ?: 5,
            searchText = prefs[PreferencesKeys.SEARCH_TEXT] ?: ""
        )
    }
}

