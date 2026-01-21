package com.carlosjimenez.bigschoolexample.data.repository

import com.carlosjimenez.bigschoolexample.data.api.CharacterDto
import com.carlosjimenez.bigschoolexample.data.api.SimpsonsApiService
import com.carlosjimenez.bigschoolexample.model.Character

/**
 * Repository for Simpsons characters
 * 
 * Single source of truth for character data.
 * Maps API DTOs to app models as per ARCHITECTURE.md
 */
class CharactersRepository(
    private val apiService: SimpsonsApiService = SimpsonsApiService(),
) {
    
    /**
     * Load characters from API
     * 
     * @param page Page number (starts at 1)
     * @return List of characters
     * @throws Exception if network fails
     */
    suspend fun getCharacters(page: Int = 1): List<Character> {
        val response = apiService.getCharacters(page)
        return response.results.map { it.toCharacter(apiService) }
    }

    /**
     * Load single character by ID
     * 
     * @param id Character ID
     * @return Character details
     * @throws Exception if network fails or not found
     */
    suspend fun getCharacter(id: Int): Character {
        val dto = apiService.getCharacter(id)
        return dto.toCharacter(apiService)
    }
    
    /**
     * Load multiple characters by IDs (for favorites)
     * 
     * @param ids List of character IDs
     * @return List of characters
     */
    suspend fun getCharactersByIds(ids: List<String>): List<Character> {
        return ids.mapNotNull { id ->
            try {
                getCharacter(id.toInt())
            } catch (e: Exception) {
                // Skip characters that fail to load
                null
            }
        }
    }
}

/**
 * Map API DTO to app model
 * 
 * Business logic for determining category based on occupation
 */
private fun CharacterDto.toCharacter(apiService: SimpsonsApiService): Character {
    // Select first phrase or use occupation as fallback
    val quote = phrases.firstOrNull() ?: occupation
    
    // Determine category based on name and occupation
    // Priority: Family (by name) > School > Neighbors
    val category = when {
        name.contains("Simpson", ignoreCase = true) -> "Family"  // ← PRIMERO: Homer, Marge, Bart, Lisa, Maggie
        occupation.contains("Student", ignoreCase = true) -> "School"
        occupation.contains("Teacher", ignoreCase = true) -> "School"
        occupation.contains("Principal", ignoreCase = true) -> "School"
        occupation.contains("Neighbor", ignoreCase = true) -> "Neighbors"
        occupation.contains("Flanders", ignoreCase = true) -> "Neighbors"
        name.contains("Flanders", ignoreCase = true) -> "Neighbors"  // Ned, Maude, Rod, Todd
        name.contains("Wiggum", ignoreCase = true) -> "Neighbors"
        name.contains("Krusty", ignoreCase = true) -> "Neighbors"
        name.contains("Apu", ignoreCase = true) -> "Neighbors"
        name.contains("Moe", ignoreCase = true) -> "Neighbors"
        name.contains("Barney", ignoreCase = true) -> "Neighbors"
        name.contains("Skinner", ignoreCase = true) -> "School"
        else -> "Neighbors"
    }
    
    // Build full image URL using CDN
    val imageUrl = apiService.buildImageUrl(portraitPath)
    
    // Format age display
    val ageDisplay = age?.let { "$it years" }
    
    return Character(
        id = id.toString(),
        name = name,
        imageUrl = imageUrl,
        role = occupation,
        category = category,
        quote = quote,
        age = ageDisplay,
        status = status,
        isFavorite = false,
    )
}
