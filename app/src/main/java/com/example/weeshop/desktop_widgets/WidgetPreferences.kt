package com.example.weeshop.desktop_widgets

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Extensión para inicializar el DataStore en el context de la app
private val Context.dataStore by preferencesDataStore(name = "widget_settings")

const val DEFAULT_LIST_KEY = 0L

class WidgetPreferences(private val context: Context) {

    companion object {
        val WIDGET_ENABLED_KEY = booleanPreferencesKey("widget_enabled")
        val SELECTED_LIST_ID_KEY = longPreferencesKey("selected_list_id")
    }

    // Obtenemos el flujo del estado de si está habilitado o no
    val isWidgetEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[WIDGET_ENABLED_KEY] ?: true
    }

    // Obtenemos el flujo del ID de la lista asignada al widget
    val shoppingListIdFlow: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_LIST_ID_KEY] ?: DEFAULT_LIST_KEY
    }


    // Guardado de los estados del widget
    suspend fun saveWidgetSettings(enabled: Boolean, newListId: Long) {
        context.dataStore.edit { preferences ->
            preferences[WIDGET_ENABLED_KEY] = enabled
            preferences[SELECTED_LIST_ID_KEY] = newListId
        }
    }

    // Obtenemos los estados del widget
    suspend fun getWidgetSettings(): Pair<Boolean, Long> {
        val preferences = context.dataStore.data.first()
        val isEnabled = preferences[WIDGET_ENABLED_KEY] ?: true
        val shoppingListId = preferences[SELECTED_LIST_ID_KEY] ?: DEFAULT_LIST_KEY
        return Pair(isEnabled, shoppingListId)
    }
}
