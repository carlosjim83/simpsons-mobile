package com.carlosjimenez.bigschoolexample.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.carlosjimenez.bigschoolexample.ui.ViewMode
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpsonsTopBar(
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    searchQuery: String = "",
    viewMode: ViewMode = ViewMode.LIST,
    onSearchQueryChange: (String) -> Unit = {},
    onMenuClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSearchClose: () -> Unit = {},
    onViewModeToggle: () -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = {
            if (isSearching) {
                // Search TextField
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Search characters...",
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.onPrimary,
                        focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            } else {
                Text(
                    text = "Simpsons Characters",
                    fontWeight = FontWeight.Normal,
                    fontSize = 20.sp,
                )
            }
        },
        navigationIcon = {
            if (!isSearching) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                    )
                }
            }
        },
        actions = {
            if (isSearching) {
                // Close search button
                IconButton(onClick = onSearchClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close search",
                    )
                }
            } else {
                // Normal actions
                IconButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                    )
                }
                IconButton(onClick = onViewModeToggle) {
                    Icon(
                        imageVector = if (viewMode == ViewMode.LIST) {
                            Icons.Default.GridView  // Grid icon (proper grid view icon)
                        } else {
                            Icons.Default.ViewList  // List icon (proper list view icon)
                        },
                        contentDescription = if (viewMode == ViewMode.LIST) {
                            "Switch to grid view"
                        } else {
                            "Switch to list view"
                        },
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Preview(showBackground = true)
@Composable
fun SimpsonsTopBarPreview() {
    BigSchoolExampleTheme {
        SimpsonsTopBar()
    }
}
