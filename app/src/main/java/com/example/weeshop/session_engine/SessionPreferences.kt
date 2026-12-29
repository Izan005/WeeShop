package com.example.weeshop.session_engine

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "session_settings")

class SessionPreferences(private val context: Context) {

    companion object {
        val SESSIONS_LOCAL_STORED = stringPreferencesKey("session_local_stored")
    }

    val storedSessionsFlow: Flow<List<Pair<String, String>>> = context.dataStore.data.map { preferences ->
        val jsonString = preferences[SESSIONS_LOCAL_STORED] ?: "[]"
        try {
            Json.decodeFromString<List<Pair<String, String>>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveSessions(sessions: List<Pair<String, String>>) {

        val jsonString = Json.encodeToString(sessions)
        context.dataStore.edit { preferences ->
            preferences[SESSIONS_LOCAL_STORED] = jsonString
        }
    }

}