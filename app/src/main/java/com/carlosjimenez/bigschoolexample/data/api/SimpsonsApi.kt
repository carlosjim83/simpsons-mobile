package com.carlosjimenez.bigschoolexample.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API interface for thesimpsonsapi.com
 */
interface SimpsonsApi {
    
    /**
     * Get paginated list of characters
     * 
     * @param page Page number (starts at 1)
     * @return Paginated response with characters
     */
    @GET("characters")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
    ): ApiPaginatedResponse<CharacterDto>

    /**
     * Get single character by ID
     * 
     * @param id Character ID
     * @return Character details
     */
    @GET("characters/{id}")
    suspend fun getCharacter(
        @Path("id") id: Int,
    ): CharacterDto
}
