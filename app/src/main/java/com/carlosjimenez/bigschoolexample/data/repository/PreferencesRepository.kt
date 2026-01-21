package com.carlosjimenez.bigschoolexample.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.carlosjimenez.bigschoolexample.ui.ViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository for UI preferences
 * 
 * Stores user preferences like view mode (list/grid)
 */
class PreferencesRepository(private val context: Context) {
    
    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ui_preferences")
        private val VIEW_MODE_IS_GRID = booleanPreferencesKey("view_mode_is_grid")
    }
    
    /**
     * Flow of current view mode
     */
    val viewModeFlow: Flow<ViewMode> = context.dataStore.data.map { preferences ->
        val isGrid = preferences[VIEW_MODE_IS_GRID] ?: false
        if (isGrid) ViewMode.GRID else ViewMode.LIST
    }
    
    /**
     * Toggle view mode between LIST and GRID
     */
    suspend fun toggleViewMode() {
        context.dataStore.edit { preferences ->
            val currentIsGrid = preferences[VIEW_MODE_IS_GRID] ?: false
            preferences[VIEW_MODE_IS_GRID] = !currentIsGrid
        }
    }
    
    /**
     * Set view mode explicitly
     */
    suspend fun setViewMode(viewMode: ViewMode) {
        context.dataStore.edit { preferences ->
            preferences[VIEW_MODE_IS_GRID] = (viewMode == ViewMode.GRID)
        }
    }
}
