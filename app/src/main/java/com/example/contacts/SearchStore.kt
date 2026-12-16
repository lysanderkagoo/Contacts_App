package com.example.contacts

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class SearchStore(private val context: Context) {
    // The name the value is saved under
    private val lastSearchKey = stringPreferencesKey("last_search")

    private val appOpenCount = intPreferencesKey("app_open_count")
    // The saved search, or "" if nothing has been saved yet
    val lastSearch: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[lastSearchKey] ?: ""
    }
    val appCount: Flow<Int> = context.dataStore.data.map { count ->
        count[appOpenCount] ?: 0
    }
    suspend fun save(text: String) {
        context.dataStore.edit { prefs ->
            Log.d("Store", "saving $text")
            prefs[lastSearchKey] = text
        }
    }
    suspend fun incrementAppCount(): Int {
        var newCount = 0

        context.dataStore.edit { prefs ->
            newCount = (prefs[appOpenCount] ?: 0) + 1
            prefs[appOpenCount] = newCount
        }

        return newCount
    }
}