package com.carlosjimenez.bigschoolexample.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * API client for thesimpsonsapi.com using Retrofit
 */
class SimpsonsApiService {
    
    private val baseUrl = "https://thesimpsonsapi.com/api/"
    private val cdnBaseUrl = "https://cdn.thesimpsonsapi.com"
    
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    private val api: SimpsonsApi = retrofit.create(SimpsonsApi::class.java)

    /**
     * Get paginated list of characters
     * 
     * @param page Page number (starts at 1)
     * @return Paginated response with characters
     */
    suspend fun getCharacters(page: Int = 1): ApiPaginatedResponse<CharacterDto> {
        return api.getCharacters(page)
    }

    /**
     * Get single character by ID
     * 
     * @param id Character ID
     * @return Character details
     */
    suspend fun getCharacter(id: Int): CharacterDto {
        return api.getCharacter(id)
    }

    /**
     * Build full CDN URL for character portrait
     * 
     * @param portraitPath Relative path from API (e.g., "/character/1.webp")
     * @return Full CDN URL
     */
    fun buildImageUrl(portraitPath: String): String {
        return "$cdnBaseUrl/500$portraitPath"
    }
}
