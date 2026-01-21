package com.carlosjimenez.bigschoolexample.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.carlosjimenez.bigschoolexample.data.network.ConnectivityObserver
import com.carlosjimenez.bigschoolexample.data.repository.CharactersRepository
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
    private val connectivityObserver = ConnectivityObserver(application)
    
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    init {
        loadCharacters()
    }

    /**
     * Load characters from repository
     * 
     * Checks connectivity before making API call
     */
    fun loadCharacters(page: Int = 1) {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            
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
                _uiState.value = HomeUiState.Success(
                    characters = characters,
                    selectedCategory = _selectedCategory.value,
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
    fun getFilteredCharacters(): List<com.carlosjimenez.bigschoolexample.model.Character> {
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
}
