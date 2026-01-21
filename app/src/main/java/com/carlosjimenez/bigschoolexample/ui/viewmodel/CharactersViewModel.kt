package com.carlosjimenez.bigschoolexample.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.carlosjimenez.bigschoolexample.data.network.ConnectivityObserver
import com.carlosjimenez.bigschoolexample.data.repository.CharactersRepository
import com.carlosjimenez.bigschoolexample.data.repository.FavoritesRepository
import com.carlosjimenez.bigschoolexample.model.Character
import com.carlosjimenez.bigschoolexample.ui.ErrorType
import com.carlosjimenez.bigschoolexample.ui.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * ViewModel for Home Screen
 * 
 * Manages UI state and business logic for characters list
 * As per ARCHITECTURE.md: UI → ViewModel → Repository → API
 */
class CharactersViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = CharactersRepository()
    private val favoritesRepository = FavoritesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)
    
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    init {
        loadCharacters()
        observeFavorites()
    }
    
    /**
     * Observe favorites from DataStore
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesRepository.favoritesFlow.collect { favorites ->
                _favoriteIds.value = favorites
                updateCharactersFavoriteStatus()
            }
        }
    }
    
    /**
     * Update characters' favorite status based on favorites list
     */
    private fun updateCharactersFavoriteStatus() {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            val updatedCharacters = currentState.characters.map { character ->
                character.copy(isFavorite = _favoriteIds.value.contains(character.id))
            }
            _uiState.value = currentState.copy(characters = updatedCharacters)
        }
    }

    /**
     * Load characters from repository
     * 
     * Checks connectivity before making API call
     */
    fun loadCharacters(page: Int = 1, isRefresh: Boolean = false) {
        viewModelScope.launch {
            // Show appropriate loading state
            if (isRefresh) {
                val currentState = _uiState.value
                if (currentState is HomeUiState.Success) {
                    _uiState.value = currentState.copy(isRefreshing = true)
                } else {
                    _uiState.value = HomeUiState.Loading
                }
            } else {
                _uiState.value = HomeUiState.Loading
            }
            
            // Check connectivity first
            if (!connectivityObserver.isConnected()) {
                _uiState.value = HomeUiState.Error(
                    message = "No internet connection. Please check your network.",
                    type = ErrorType.NO_INTERNET,
                )
                return@launch
            }
            
            try {
                val characters = repository.getCharacters(page)
                // Mark favorites
                val charactersWithFavorites = characters.map { character ->
                    character.copy(isFavorite = _favoriteIds.value.contains(character.id))
                }
                _uiState.value = HomeUiState.Success(
                    characters = charactersWithFavorites,
                    selectedCategory = _selectedCategory.value,
                    currentPage = page,
                    hasMorePages = characters.size >= 20, // API returns 20 per page
                    isRefreshing = false,
                )
            } catch (e: IOException) {
                _uiState.value = HomeUiState.Error(
                    message = "Network error: ${e.message}",
                    type = ErrorType.NETWORK_ERROR,
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    message = "Failed to load characters: ${e.message}",
                    type = ErrorType.UNKNOWN,
                )
            }
        }
    }
    
    /**
     * Load more characters (pagination)
     */
    fun loadMoreCharacters() {
        val currentState = _uiState.value
        if (currentState !is HomeUiState.Success) return
        if (currentState.isLoadingMore) return // Already loading
        if (!currentState.hasMorePages) return // No more pages
        
        viewModelScope.launch {
            // Set loading more flag
            _uiState.value = currentState.copy(isLoadingMore = true)
            
            // Check connectivity
            if (!connectivityObserver.isConnected()) {
                _uiState.value = currentState.copy(isLoadingMore = false)
                return@launch
            }
            
            try {
                val nextPage = currentState.currentPage + 1
                val newCharacters = repository.getCharacters(nextPage)
                
                // Mark favorites
                val newCharactersWithFavorites = newCharacters.map { character ->
                    character.copy(isFavorite = _favoriteIds.value.contains(character.id))
                }
                
                // Append to existing list
                val allCharacters = currentState.characters + newCharactersWithFavorites
                
                _uiState.value = currentState.copy(
                    characters = allCharacters,
                    currentPage = nextPage,
                    hasMorePages = newCharacters.size >= 20,
                    isLoadingMore = false,
                )
            } catch (e: Exception) {
                // Silent fail for pagination errors
                _uiState.value = currentState.copy(
                    isLoadingMore = false,
                    hasMorePages = false,
                )
            }
        }
    }
    
    /**
     * Refresh characters (pull to refresh)
     */
    fun refreshCharacters() {
        loadCharacters(page = 1, isRefresh = true)
    }

    /**
     * Update selected category filter
     */
    fun setCategory(category: String) {
        _selectedCategory.value = category
        
        // Update UI state with new category
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            _uiState.update { 
                currentState.copy(selectedCategory = category)
            }
        }
    }

    /**
     * Retry loading characters (for error state)
     */
    fun retry() {
        loadCharacters()
    }

    /**
     * Get filtered characters based on selected category
     */
    fun getFilteredCharacters(): List<Character> {
        val currentState = _uiState.value
        if (currentState !is HomeUiState.Success) return emptyList()
        
        return if (_selectedCategory.value == "all") {
            currentState.characters
        } else {
            currentState.characters.filter { 
                it.category.equals(_selectedCategory.value, ignoreCase = true) 
            }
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
     * Get all favorite characters
     */
    fun getFavoriteCharacters(): List<Character> {
        val currentState = _uiState.value
        if (currentState !is HomeUiState.Success) return emptyList()
        
        return currentState.characters.filter { it.isFavorite }
    }
}
