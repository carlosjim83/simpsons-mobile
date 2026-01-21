package com.carlosjimenez.bigschoolexample.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.carlosjimenez.bigschoolexample.data.network.ConnectivityObserver
import com.carlosjimenez.bigschoolexample.data.paging.CharactersPagingSource
import com.carlosjimenez.bigschoolexample.data.repository.CharactersRepository
import com.carlosjimenez.bigschoolexample.data.repository.FavoritesRepository
import com.carlosjimenez.bigschoolexample.model.Character
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * ViewModel for Home Screen - POWERED BY PAGING 3
 * 
 * Uses AndroidX Paging 3 library for professional infinite scroll
 * As per ARCHITECTURE.md: UI → ViewModel → PagingSource → Repository → API
 */
class CharactersViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = CharactersRepository()
    private val favoritesRepository = FavoritesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)
    
    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()
    
    private val _favoriteCharacters = MutableStateFlow<List<Character>>(emptyList())
    val favoriteCharacters: StateFlow<List<Character>> = _favoriteCharacters.asStateFlow()

    /**
     * PagingData Flow for characters
     * 
     * This is THE MAGIC of Paging 3:
     * - Automatically loads pages as user scrolls
     * - Handles loading states (Loading, Error, NotLoading)
     * - Manages memory (drops old pages)
     * - cachedIn(viewModelScope) keeps data across config changes
     */
    val charactersPagingFlow: Flow<PagingData<Character>> = Pager(
        config = PagingConfig(
            pageSize = 20,                    // Items per page (matches API)
            prefetchDistance = 5,             // Load next page when 5 items away from end
            enablePlaceholders = false,       // Don't show placeholders for unloaded items
            initialLoadSize = 20,             // First load size
            maxSize = 200,                    // Max items in memory (drops old ones)
        ),
        pagingSourceFactory = {
            Log.d("CharactersViewModel", "🔄 Creating new PagingSource")
            CharactersPagingSource(repository)
        }
    ).flow
        .map { pagingData ->
            // Map characters to add favorite status
            pagingData.map { character ->
                character.copy(isFavorite = _favoriteIds.value.contains(character.id))
            }
        }
        .cachedIn(viewModelScope)  // Cache data across config changes

    init {
        observeFavorites()
    }
    
    /**
     * Observe favorites from DataStore
     * 
     * When favorites change, the map() above will automatically
     * update the favorite status of characters
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesRepository.favoritesFlow.collect { favorites ->
                _favoriteIds.value = favorites
                // Load favorite characters for Favorites screen
                loadFavoriteCharacters()
            }
        }
    }
    
    /**
     * Load favorite characters by IDs
     */
    private fun loadFavoriteCharacters() {
        viewModelScope.launch {
            val favoriteIds = _favoriteIds.value.toList()
            if (favoriteIds.isEmpty()) {
                _favoriteCharacters.value = emptyList()
                return@launch
            }
            
            try {
                val characters = repository.getCharactersByIds(favoriteIds)
                _favoriteCharacters.value = characters.map { 
                    it.copy(isFavorite = true) 
                }
            } catch (e: Exception) {
                Log.e("CharactersViewModel", "Error loading favorites: ${e.message}")
                _favoriteCharacters.value = emptyList()
            }
        }
    }

    /**
     * Update selected category filter
     */
    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    /**
     * Toggle favorite status for a character
     */
    fun toggleFavorite(characterId: String) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(characterId)
        }
    }
    
    /**
     * Get all favorite characters (for Favorites screen)
     */
    fun getFavoriteCharacters(): List<Character> {
        return _favoriteCharacters.value
    }
    
    /**
     * Get single character by ID (for Detail screen)
     */
    suspend fun getCharacterById(characterId: String): Character? {
        return try {
            val character = repository.getCharacter(characterId.toInt())
            character.copy(isFavorite = _favoriteIds.value.contains(characterId))
        } catch (e: Exception) {
            Log.e("CharactersViewModel", "Error loading character $characterId: ${e.message}")
            null
        }
    }
}
