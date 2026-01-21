package com.carlosjimenez.bigschoolexample.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository for managing favorite characters
 * 
 * Uses DataStore Preferences for persistence
 */
class FavoritesRepository(private val context: Context) {
    
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")
    
    companion object {
        private val FAVORITES_KEY = stringSetPreferencesKey("favorite_character_ids")
    }
    
    /**
     * Observe favorite character IDs as Flow
     */
    val favoritesFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[FAVORITES_KEY] ?: emptySet()
    }
    
    /**
     * Get current favorites (synchronous snapshot)
     */
    suspend fun getFavorites(): Set<String> {
        var favorites = emptySet<String>()
        context.dataStore.data.map { preferences ->
            favorites = preferences[FAVORITES_KEY] ?: emptySet()
        }
        return favorites
    }
    
    /**
     * Add character to favorites
     */
    suspend fun addFavorite(characterId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[FAVORITES_KEY] ?: emptySet()
            preferences[FAVORITES_KEY] = currentFavorites + characterId
        }
    }
    
    /**
     * Remove character from favorites
     */
    suspend fun removeFavorite(characterId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[FAVORITES_KEY] ?: emptySet()
            preferences[FAVORITES_KEY] = currentFavorites - characterId
        }
    }
    
    /**
     * Toggle favorite status
     */
    suspend fun toggleFavorite(characterId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[FAVORITES_KEY]?.toMutableSet() ?: mutableSetOf()
            if (currentFavorites.contains(characterId)) {
                currentFavorites.remove(characterId)
            } else {
                currentFavorites.add(characterId)
            }
            preferences[FAVORITES_KEY] = currentFavorites
        }
    }
    
    /**
     * Check if character is favorite
     */
    suspend fun isFavorite(characterId: String): Boolean {
        var result = false
        context.dataStore.data.collect { preferences ->
            val favorites = preferences[FAVORITES_KEY] ?: emptySet()
            result = favorites.contains(characterId)
        }
        return result
    }
    
    /**
     * Clear all favorites
     */
    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.remove(FAVORITES_KEY)
        }
    }
}
