package com.carlosjimenez.bigschoolexample.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.carlosjimenez.bigschoolexample.components.CategoryFilter
import com.carlosjimenez.bigschoolexample.components.CategoryFilterChips
import com.carlosjimenez.bigschoolexample.components.CharacterCard
import com.carlosjimenez.bigschoolexample.components.CharacterCardSkeleton
import com.carlosjimenez.bigschoolexample.components.LoadingItem
import com.carlosjimenez.bigschoolexample.ui.ViewMode
import com.carlosjimenez.bigschoolexample.ui.navigation.Screen
import com.carlosjimenez.bigschoolexample.ui.viewmodel.CharactersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenPaging(
    viewModel: CharactersViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
) {
    val pagingItems = viewModel.charactersPagingFlow.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()

    val isRefreshing = pagingItems.loadState.refresh is LoadState.Loading

    val categories = listOf(
        CategoryFilter("all", "All"),
        CategoryFilter("family", "Family"),
        CategoryFilter("neighbors", "Neighbors"),
        CategoryFilter("school", "School"),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (!isSearching) {
            CategoryFilterChips(
                categories = categories,
                selectedCategoryId = selectedCategory,
                onCategorySelected = { viewModel.setCategory(it) },
            )
        }

        // Pull-to-Refresh wrapper
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { pagingItems.refresh() },
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                pagingItems.loadState.refresh is LoadState.Loading -> {
                    when (viewMode) {
                        ViewMode.LIST -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                items(6) {
                                    CharacterCardSkeleton(isCompact = false)
                                }
                            }
                        }
                        ViewMode.GRID -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                items(6) {
                                    CharacterCardSkeleton(isCompact = true)
                                }
                            }
                        }
                    }
                }

                pagingItems.loadState.refresh is LoadState.Error -> {
                    val error = (pagingItems.loadState.refresh as LoadState.Error).error
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "Error: ${error.message}",
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 16.dp),
                            )
                            Button(onClick = { pagingItems.retry() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                else -> {
                    if (pagingItems.itemCount == 0 &&
                        pagingItems.loadState.refresh is LoadState.NotLoading
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        "🔍 No characters found for \"$searchQuery\""
                                    } else {
                                        "No characters available"
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        // Characters list/grid (switchable)
                        when (viewMode) {
                            ViewMode.LIST -> {
                                // LIST VIEW
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    items(
                                        count = pagingItems.itemCount,
                                        key = pagingItems.itemKey { it.id }
                                    ) { index ->
                                        val character = pagingItems[index]

                                        if (character != null) {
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

                                    // Loading more (pagination)
                                    when (pagingItems.loadState.append) {
                                        is LoadState.Loading -> {
                                            item {
                                                LoadingItem()
                                            }
                                        }

                                        is LoadState.Error -> {
                                            item {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "Error loading more",
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.padding(bottom = 8.dp)
                                                    )
                                                    Button(onClick = { pagingItems.retry() }) {
                                                        Text("Retry")
                                                    }
                                                }
                                            }
                                        }

                                        is LoadState.NotLoading -> {
                                            if (pagingItems.loadState.append.endOfPaginationReached && pagingItems.itemCount > 0) {
                                                item {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(16.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "🎉 That's all folks!",
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            ViewMode.GRID -> {
                                // GRID VIEW (2 columns)
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        count = pagingItems.itemCount,
                                        key = pagingItems.itemKey { it.id }
                                    ) { index ->
                                        val character = pagingItems[index]

                                        if (character != null) {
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
                                                isCompact = true,  // Compact mode for grid
                                            )
                                        }
                                    }

                                    // Loading more
                                    when (pagingItems.loadState.append) {
                                        is LoadState.Loading -> {
                                            item {
                                                LoadingItem()
                                            }
                                        }

                                        is LoadState.Error -> {
                                            item {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "Error loading more",
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.padding(bottom = 8.dp)
                                                    )
                                                    Button(onClick = { pagingItems.retry() }) {
                                                        Text("Retry")
                                                    }
                                                }
                                            }
                                        }

                                        is LoadState.NotLoading -> {
                                            if (pagingItems.loadState.append.endOfPaginationReached && pagingItems.itemCount > 0) {
                                                item {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(16.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "🎉 That's all folks!",
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }  // End PullToRefreshBox
                            }  // End Column
                        }
                    }
                }
            }
        }
    }
}
