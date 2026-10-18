package com.example.weeshop.desktop_widgets

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Extensión para inicializar el DataStore en el context de la app
private val Context.dataStore by preferencesDataStore(name = "widget_settings")

const val DEFAULT_LIST_NAME = "Lista"
class WidgetPreferences(private val context: Context) {

    companion object {
        val WIDGET_ENABLED_KEY = booleanPreferencesKey("widget_enabled")
        val SELECTED_LIST_NAME_KEY = stringPreferencesKey("selected_list_name")
    }

    // Obtenemos el flujo del estado de si está habilitado o no
    val isWidgetEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[WIDGET_ENABLED_KEY] ?: true
    }

    // Obtenemos el nombre de la lista asignada al widget
    val shoppingListNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_LIST_NAME_KEY] ?: DEFAULT_LIST_NAME
    }

    // Obtenemos el estado actual
    suspend fun isWidgetEnabled(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[WIDGET_ENABLED_KEY] ?: true
    }

    // Guardamos el estado de habilitado/deshabilitado
    suspend fun setWidgetEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[WIDGET_ENABLED_KEY] = enabled
        }
    }

    // Obtenemos el nombre actual
    suspend fun getShoppingListName(): String {
        val preferences = context.dataStore.data.first()
        return preferences[SELECTED_LIST_NAME_KEY] ?: DEFAULT_LIST_NAME
    }

    // Guardamos el nuevo nombre de la lista seleccionada
    suspend fun setShoppingListName(newName: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_LIST_NAME_KEY] = newName
        }
    }
}
