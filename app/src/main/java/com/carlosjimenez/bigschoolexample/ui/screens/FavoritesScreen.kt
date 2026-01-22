package com.carlosjimenez.bigschoolexample.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.carlosjimenez.bigschoolexample.components.CharacterCard
import com.carlosjimenez.bigschoolexample.model.Character
import com.carlosjimenez.bigschoolexample.ui.ViewMode
import com.carlosjimenez.bigschoolexample.ui.navigation.Screen

/**
 * Favorites Screen
 * 
 * Shows list of favorite characters in LIST or GRID mode
 */
@Composable
fun FavoritesScreen(
    favoriteCharacters: List<Character>,
    navController: NavHostController,
    onFavoriteClick: (String) -> Unit,
    viewMode: ViewMode,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (favoriteCharacters.isEmpty()) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "💛",
                    fontSize = 64.sp,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                Text(
                    text = "No favorites yet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Start adding characters to your favorites!",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            // Favorites List/Grid based on ViewMode
            when (viewMode) {
                ViewMode.LIST -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(favoriteCharacters) { character ->
                            CharacterCard(
                                character = character,
                                onCardClick = {
                                    navController.navigate(
                                        Screen.CharacterDetail.createRoute(character.id)
                                    )
                                },
                                onFavoriteClick = {
                                    onFavoriteClick(character.id)
                                },
                            )
                        }
                    }
                }
                
                ViewMode.GRID -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(favoriteCharacters) { character ->
                            CharacterCard(
                                character = character,
                                onCardClick = {
                                    navController.navigate(
                                        Screen.CharacterDetail.createRoute(character.id)
                                    )
                                },
                                onFavoriteClick = {
                                    onFavoriteClick(character.id)
                                },
                                isCompact = true,  // Compact mode for grid
                            )
                        }
                    }
                }
            }
        }
    }
}
