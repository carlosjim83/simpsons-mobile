package com.carlosjimenez.bigschoolexample.data.paging

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.carlosjimenez.bigschoolexample.data.repository.CharactersRepository
import com.carlosjimenez.bigschoolexample.model.Character

/**
 * PagingSource for The Simpsons Characters
 * 
 * Manages pagination logic for infinite scroll:
 * - Loads pages from API (20 characters per page)
 * - Handles errors gracefully
 * - Determines next/previous page keys
 * 
 * As per ARCHITECTURE.md: PagingSource → Repository → API
 */
class CharactersPagingSource(
    private val repository: CharactersRepository,
) : PagingSource<Int, Character>() {

    companion object {
        private const val TAG = "CharactersPagingSource"
        private const val STARTING_PAGE = 1
    }

    /**
     * Load a page of characters
     * 
     * @param params Contains the page key to load
     * @return LoadResult with data or error
     */
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        return try {
            val page = params.key ?: STARTING_PAGE
            
            Log.d(TAG, "📄 Loading page: $page")
            
            // Fetch characters from repository
            val characters = repository.getCharacters(page)
            
            Log.d(TAG, "✅ Loaded ${characters.size} characters from page $page")
            
            // Determine next page
            // If we got 20 characters, there might be more
            val nextPage = if (characters.size >= 20) page + 1 else null
            
            // Previous page (for bi-directional paging)
            val prevPage = if (page > 1) page - 1 else null
            
            LoadResult.Page(
                data = characters,
                prevKey = prevPage,
                nextKey = nextPage,
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error loading page: ${e.message}", e)
            LoadResult.Error(e)
        }
    }

    /**
     * Get refresh key for when user pulls to refresh
     * 
     * Returns the page closest to the current scroll position
     */
    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        // Try to find the page key of the closest item to the current scroll position
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}
