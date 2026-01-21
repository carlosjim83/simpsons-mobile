package com.carlosjimenez.bigschoolexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.carlosjimenez.bigschoolexample.components.CategoryFilter
import com.carlosjimenez.bigschoolexample.components.CategoryFilterChips
import com.carlosjimenez.bigschoolexample.components.CharacterCard
import com.carlosjimenez.bigschoolexample.components.SimpsonsBottomNavigationBar
import com.carlosjimenez.bigschoolexample.components.SimpsonsTopBar
import com.carlosjimenez.bigschoolexample.ui.HomeUiState
import com.carlosjimenez.bigschoolexample.ui.navigation.Screen
import com.carlosjimenez.bigschoolexample.ui.screens.CharacterDetailScreen
import com.carlosjimenez.bigschoolexample.ui.screens.FavoritesScreen
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme
import com.carlosjimenez.bigschoolexample.ui.viewmodel.CharactersViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CharactersViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BigSchoolExampleTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Show bottom nav only on Home and Favorites screens
                val showBottomBar = currentRoute in listOf(
                    Screen.Home.route,
                    Screen.Favorites.route,
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            SimpsonsBottomNavigationBar(
                                selectedRoute = currentRoute ?: Screen.Home.route,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo(Screen.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                            )
                        }
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        // Home Screen
                        composable(Screen.Home.route) {
                            Scaffold(
                                topBar = {
                                    SimpsonsTopBar(
                                        onMenuClick = { /* TODO: Handle menu click */ },
                                        onSearchClick = { /* TODO: Handle search click */ },
                                        onGridClick = { /* TODO: Handle grid click */ },
                                    )
                                },
                            ) { padding ->
                                HomeScreen(
                                    viewModel = viewModel,
                                    navController = navController,
                                    modifier = Modifier.padding(padding),
                                )
                            }
                        }

                        // Favorites Screen
                        composable(Screen.Favorites.route) {
                            val uiState by viewModel.uiState.collectAsState()
                            val favoriteCharacters = if (uiState is HomeUiState.Success) {
                                viewModel.getFavoriteCharacters()
                            } else {
                                emptyList()
                            }

                            Scaffold(
                                topBar = {
                                    SimpsonsTopBar(
                                        onMenuClick = { /* TODO: Handle menu click */ },
                                        onSearchClick = { /* TODO: Handle search click */ },
                                        onGridClick = { /* TODO: Handle grid click */ },
                                    )
                                },
                            ) { padding ->
                                FavoritesScreen(
                                    favoriteCharacters = favoriteCharacters,
                                    navController = navController,
                                    onFavoriteClick = { characterId ->
                                        viewModel.toggleFavorite(characterId)
                                    },
                                    modifier = Modifier.padding(padding),
                                )
                            }
                        }

                        // Character Detail Screen
                        composable(Screen.CharacterDetail.route) { backStackEntry ->
                            val characterId = backStackEntry.arguments?.getString("characterId")
                            val uiState by viewModel.uiState.collectAsState()

                            // Find character from current state
                            val character = if (uiState is HomeUiState.Success) {
                                (uiState as HomeUiState.Success).characters.find {
                                    it.id == characterId
                                }
                            } else null

                            if (character != null) {
                                CharacterDetailScreen(
                                    character = character,
                                    onBackClick = { navController.popBackStack() },
                                    onFavoriteClick = { viewModel.toggleFavorite(character.id) },
                                )
                            } else {
                                // Error: Character not found
                                Scaffold { innerPadding ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text("Character not found")
                                        Button(onClick = { navController.popBackStack() }) {
                                            Text("Go Back")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun HomeScreen(
        viewModel: CharactersViewModel,
        navController: NavHostController,
        modifier: Modifier = Modifier,
    ) {
        val uiState by viewModel.uiState.collectAsState()
        val selectedCategory by viewModel.selectedCategory.collectAsState()

        val categories = listOf(
            CategoryFilter("all", "All"),
            CategoryFilter("family", "Family"),
            CategoryFilter("neighbors", "Neighbors"),
            CategoryFilter("school", "School"),
        )

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            CategoryFilterChips(
                categories = categories,
                selectedCategoryId = selectedCategory,
                onCategorySelected = { viewModel.setCategory(it) },
            )

            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    // Loading state
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFDD835))
                        Text(
                            text = "Loading characters...",
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                }

                is HomeUiState.Error -> {
                    // Error state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = state.message,
                            color = Color.Red,
                            modifier = Modifier.padding(bottom = 16.dp),
                        )
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }

                is HomeUiState.Success -> {
                    // Filter characters based on selected category
                    val filteredCharacters = if (selectedCategory == "all") {
                        state.characters
                    } else {
                        state.characters.filter {
                            it.category.equals(selectedCategory, ignoreCase = true)
                        }
                    }

                    // Character List
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(filteredCharacters) { character ->
                            CharacterCard(
                                character = character,
                                onCardClick = {
                                    navController.navigate(
                                        Screen.CharacterDetail.createRoute(character.id)
                                    )
                                },
                                onFavoriteClick = {
                                    viewModel.toggleFavorite(character.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
