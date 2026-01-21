package com.carlosjimenez.bigschoolexample.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.carlosjimenez.bigschoolexample.data.network.ConnectivityObserver
import com.carlosjimenez.bigschoolexample.data.paging.CharactersPagingSource
import com.carlosjimenez.bigschoolexample.data.repository.CharactersRepository
import com.carlosjimenez.bigschoolexample.data.repository.FavoritesRepository
import com.carlosjimenez.bigschoolexample.data.repository.PreferencesRepository
import com.carlosjimenez.bigschoolexample.model.Character
import com.carlosjimenez.bigschoolexample.ui.ViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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
    private val preferencesRepository = PreferencesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)
    
    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()
    
    private val _favoriteCharacters = MutableStateFlow<List<Character>>(emptyList())
    val favoriteCharacters: StateFlow<List<Character>> = _favoriteCharacters.asStateFlow()
    
    /**
     * View mode (LIST or GRID) from DataStore
     */
    val viewMode: StateFlow<ViewMode> = preferencesRepository.viewModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ViewMode.LIST
        )
    
    /**
     * Dark mode state from DataStore
     */
    val isDarkMode: StateFlow<Boolean> = preferencesRepository.isDarkModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    /**
     * Base Paging Flow (reloads when category changes)
     */
    private val basePagingFlow: Flow<PagingData<Character>> = _selectedCategory
        .flatMapLatest { category ->
            Log.d("CharactersViewModel", "🔄 Category changed to: $category - Creating new PagingSource")
            Pager(
                config = PagingConfig(
                    pageSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                    initialLoadSize = 20,
                    maxSize = 200,
                ),
                pagingSourceFactory = {
                    CharactersPagingSource(repository)
                }
            ).flow.map { pagingData ->
                // Filter by category (without gaps)
                pagingData.filter { character ->
                    category == "all" || character.category.equals(category, ignoreCase = true)
                }
            }
        }
        .cachedIn(viewModelScope)

    /**
     * Final Paging Flow (updates favorite status + search filter reactively)
     * 
     * This is THE MAGIC of Paging 3:
     * - Category changes → reloads data (flatMapLatest)
     * - Favorite changes → only updates isFavorite flag (map, no reload)
     * - Search changes → filters by name (filter, no reload)
     * - Filters by selected category WITHOUT leaving gaps
     * - Updates favorite status reactively WITHOUT full reload
     */
    val charactersPagingFlow: Flow<PagingData<Character>> = combine(
        basePagingFlow,
        _favoriteIds,
        _searchQuery
    ) { pagingData, favorites, query ->
        Log.d("CharactersViewModel", "💛 Favorites: ${favorites.size} | 🔍 Search: '$query'")
        pagingData
            // Filter by search query
            .filter { character ->
                if (query.isBlank()) {
                    true
                } else {
                    character.name.contains(query, ignoreCase = true)
                }
            }
            // Update favorite status
            .map { character ->
                character.copy(isFavorite = favorites.contains(character.id))
            }
    }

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
     * Update search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Clear search query
     */
    fun clearSearch() {
        _searchQuery.value = ""
    }
    
    /**
     * Toggle view mode between LIST and GRID
     */
    fun toggleViewMode() {
        viewModelScope.launch {
            preferencesRepository.toggleViewMode()
        }
    }
    
    /**
     * Toggle dark mode
     */
    fun toggleDarkMode() {
        viewModelScope.launch {
            preferencesRepository.toggleDarkMode()
        }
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
