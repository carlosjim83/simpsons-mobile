package com.carlosjimenez.bigschoolexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.carlosjimenez.bigschoolexample.components.CategoryFilter
import com.carlosjimenez.bigschoolexample.components.CategoryFilterChips
import com.carlosjimenez.bigschoolexample.components.CharacterCard
import com.carlosjimenez.bigschoolexample.components.SimpsonsTopBar
import com.carlosjimenez.bigschoolexample.model.Character
import com.carlosjimenez.bigschoolexample.model.SimpsonsApiCharacter
import com.carlosjimenez.bigschoolexample.model.toCharacter
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class MainActivity : ComponentActivity() {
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
                    HomeScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf("all") }
    var characters by remember { mutableStateOf<List<Character>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val categories = listOf(
        CategoryFilter("all", "All"),
        CategoryFilter("family", "Family"),
        CategoryFilter("neighbors", "Neighbors"),
        CategoryFilter("school", "School"),
    )

    // Load characters from API
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                isLoading = true
                errorMessage = null
                val loadedCharacters = loadSimpsonsCharacters()
                characters = loadedCharacters
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "Failed to load characters: ${e.message}"
                isLoading = false
            }
        }
    }

    // Filter characters by category
    val filteredCharacters = remember(characters, selectedCategory) {
        if (selectedCategory == "all") {
            characters
        } else {
            characters.filter { 
                it.category.equals(selectedCategory, ignoreCase = true) 
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        CategoryFilterChips(
            categories = categories,
            selectedCategoryId = selectedCategory,
            onCategorySelected = { selectedCategory = it },
        )

        when {
            isLoading -> {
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
            errorMessage != null -> {
                // Error state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(text = errorMessage ?: "Unknown error", color = Color.Red)
                }
            }
            else -> {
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

suspend fun loadSimpsonsCharacters(): List<Character> = withContext(Dispatchers.IO) {
    val url = "https://5fc9346b2af77700165ae514.mockapi.io/simpsons"
    val jsonString = URL(url).readText()
    val gson = Gson()
    val type = object : TypeToken<List<SimpsonsApiCharacter>>() {}.type
    val apiCharacters: List<SimpsonsApiCharacter> = gson.fromJson(jsonString, type)
    apiCharacters.map { it.toCharacter() }.take(20) // Limit to 20 characters
}
