package com.carlosjimenez.bigschoolexample.model

data class Character(
    val id: String,
    val name: String,
    val imageUrl: String,
    val role: String,
    val category: String,
    val quote: String,
    val isFavorite: Boolean = false,
)
