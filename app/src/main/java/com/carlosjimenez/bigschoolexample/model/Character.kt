package com.carlosjimenez.bigschoolexample.model

/**
 * App model for a Simpsons character
 * 
 * This is the model used by the UI layer.
 * Mapped from CharacterDto (API model) in the Repository.
 */
data class Character(
    val id: String,
    val name: String,
    val imageUrl: String,
    val role: String,
    val category: String,
    val quote: String,
    val age: String?,
    val status: String,
    val isFavorite: Boolean = false,
)
