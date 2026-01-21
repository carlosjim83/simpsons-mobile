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
import com.carlosjimenez.bigschoolexample.components.CategoryFilter
import com.carlosjimenez.bigschoolexample.components.CategoryFilterChips
import com.carlosjimenez.bigschoolexample.components.CharacterCard
import com.carlosjimenez.bigschoolexample.components.SimpsonsTopBar
import com.carlosjimenez.bigschoolexample.ui.HomeUiState
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme
import com.carlosjimenez.bigschoolexample.ui.viewmodel.CharactersViewModel

class MainActivity : ComponentActivity() {
    
    private val viewModel: CharactersViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BigSchoolExampleTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        SimpsonsTopBar(
                            onMenuClick = { /* TODO: Handle menu click */ },
                            onSearchClick = { /* TODO: Handle search click */ },
                            onGridClick = { /* TODO: Handle grid click */ },
                        )
                    },
                ) { innerPadding ->
                    HomeScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: CharactersViewModel,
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
                            onFavoriteClick = {
                                // TODO: Handle favorite click
                            },
                        )
                    }
                }
            }
        }
    }
}
