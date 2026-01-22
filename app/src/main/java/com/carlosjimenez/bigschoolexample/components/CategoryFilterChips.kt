package com.carlosjimenez.bigschoolexample.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimenez.bigschoolexample.ui.theme.BigSchoolExampleTheme

data class CategoryFilter(
    val id: String,
    val label: String,
)

@Composable
fun CategoryFilterChips(
    categories: List<CategoryFilter>,
    selectedCategoryId: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories) { category ->
            FilterChip(
                selected = category.id == selectedCategoryId,
                onClick = { onCategorySelected(category.id) },
                label = {
                    Text(text = category.label)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CategoryFilterChipsPreview() {
    val categories = listOf(
        CategoryFilter("all", "All"),
        CategoryFilter("family", "Family"),
        CategoryFilter("neighbors", "Neighbors"),
        CategoryFilter("school", "School"),
    )

    BigSchoolExampleTheme {
        CategoryFilterChips(
            categories = categories,
            selectedCategoryId = "all",
            onCategorySelected = {},
        )
    }
}
