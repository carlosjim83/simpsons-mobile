package com.carlosjimenez.bigschoolexample.ui

import com.carlosjimenez.bigschoolexample.model.Character

/**
 * UI State for Home Screen
 * 
 * Represents all possible states of the characters list
 */
sealed interface HomeUiState {
    /**
     * Initial/Loading state
     */
    data object Loading : HomeUiState
    
    /**
     * Success state with characters
     */
    data class Success(
        val characters: List<Character>,
        val selectedCategory: String = "all",
        val currentPage: Int = 1,
        val isLoadingMore: Boolean = false,
        val hasMorePages: Boolean = true,
        val isRefreshing: Boolean = false,
    ) : HomeUiState
    
    /**
     * Error state
     */
    data class Error(
        val message: String,
        val type: ErrorType = ErrorType.UNKNOWN,
    ) : HomeUiState
}

/**
 * Types of errors that can occur
 */
enum class ErrorType {
    NO_INTERNET,
    NETWORK_ERROR,
    SERVER_ERROR,
    UNKNOWN,
}
