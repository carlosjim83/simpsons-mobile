package com.carlosjimenez.bigschoolexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.carlosjimenez.bigschoolexample.components.AboutDialog
import com.carlosjimenez.bigschoolexample.components.AppDrawerContent
import com.carlosjimenez.bigschoolexample.components.SimpsonsBottomNavigationBar
import com.carlosjimenez.bigschoolexample.components.SimpsonsTopBar
import com.carlosjimenez.bigschoolexample.model.Character
import com.carlosjimenez.bigschoolexample.ui.navigation.Screen
import com.carlosjimenez.bigschoolexample.ui.screens.CharacterDetailScreen
import com.carlosjimenez.bigschoolexample.ui.screens.FavoritesScreen
import com.carlosjimenez.bigschoolexample.ui.screens.HomeScreenPaging
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme
import com.carlosjimenez.bigschoolexample.ui.viewmodel.CharactersViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CharactersViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            
            BigSchoolExampleTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Drawer state
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // About dialog state
                var showAboutDialog by remember { mutableStateOf(false) }

                // Show bottom nav only on Home and Favorites screens
                val showBottomBar = currentRoute in listOf(
                    Screen.Home.route,
                    Screen.Favorites.route,
                )

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        AppDrawerContent(
                            isDarkMode = isDarkMode,
                            onDarkModeToggle = {
                                viewModel.toggleDarkMode()
                            },
                            onAboutClick = {
                                showAboutDialog = true
                            },
                            onSettingsClick = {
                                // TODO: Navigate to settings
                            },
                            onCloseDrawer = {
                                scope.launch {
                                    drawerState.close()
                                }
                            },
                        )
                    },
                ) {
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
                                var isSearching by remember { mutableStateOf(false) }
                                val searchQuery by viewModel.searchQuery.collectAsState()
                                val viewMode by viewModel.viewMode.collectAsState()

                                Scaffold(
                                    topBar = {
                                        SimpsonsTopBar(
                                            isSearching = isSearching,
                                            searchQuery = searchQuery,
                                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                            onMenuClick = {
                                                scope.launch {
                                                    drawerState.open()
                                                }
                                            },
                                            onSearchClick = { isSearching = true },
                                            onSearchClose = {
                                                isSearching = false
                                                viewModel.clearSearch()
                                            },
                                            viewMode = viewMode,
                                            onViewModeToggle = { viewModel.toggleViewMode() },
                                        )
                                    },
                                ) { padding ->
                                    HomeScreenPaging(
                                        viewModel = viewModel,
                                        navController = navController,
                                        modifier = Modifier.padding(padding),
                                        isSearching = isSearching,
                                    )
                                }
                            }

                            // Favorites Screen
                            composable(Screen.Favorites.route) {
                                val favoriteCharacters by viewModel.favoriteCharacters.collectAsState()
                                val viewMode by viewModel.viewMode.collectAsState()

                                Scaffold(
                                    topBar = {
                                        SimpsonsTopBar(
                                            onMenuClick = {
                                                scope.launch {
                                                    drawerState.open()
                                                }
                                            },
                                            onSearchClick = { /* TODO: Handle search click */ },
                                            viewMode = viewMode,
                                            onViewModeToggle = { viewModel.toggleViewMode() },
                                        )
                                    },
                                ) { padding ->
                                    FavoritesScreen(
                                        favoriteCharacters = favoriteCharacters,
                                        navController = navController,
                                        onFavoriteClick = { characterId ->
                                            viewModel.toggleFavorite(characterId)
                                        },
                                        viewMode = viewMode,
                                        modifier = Modifier.padding(padding),
                                    )
                                }
                            }

                            // Character Detail Screen
                            composable(Screen.CharacterDetail.route) { backStackEntry ->
                                val characterId = backStackEntry.arguments?.getString("characterId")
                                var character by remember {
                                    androidx.compose.runtime.mutableStateOf<Character?>(
                                        null
                                    )
                                }
                                var isLoading by remember {
                                    androidx.compose.runtime.mutableStateOf(
                                        true
                                    )
                                }

                                // Load character by ID
                                LaunchedEffect(characterId) {
                                    if (characterId != null) {
                                        character = viewModel.getCharacterById(characterId)
                                        isLoading = false
                                    }
                                }

                                when {
                                    isLoading -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    character != null -> {
                                        CharacterDetailScreen(
                                            character = character!!,
                                            onBackClick = { navController.popBackStack() },
                                            onFavoriteClick = { viewModel.toggleFavorite(character!!.id) },
                                        )
                                    }

                                    else -> {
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
                    }  // End Scaffold

                    // About Dialog
                    if (showAboutDialog) {
                        AboutDialog(
                            onDismiss = { showAboutDialog = false }
                        )
                    }
                }  // End ModalNavigationDrawer
            }  // End Theme
        }  // End setContent
    }  // End onCreate
}
