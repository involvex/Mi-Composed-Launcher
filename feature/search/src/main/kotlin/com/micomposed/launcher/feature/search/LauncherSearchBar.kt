package com.micomposed.launcher.feature.search

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LauncherSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search apps") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search")
        },
        singleLine = true,
    )
}

@Preview(showBackground = true)
@Composable
private fun LauncherSearchBarPreview() {
    MaterialTheme {
        LauncherSearchBar(
            query = "",
            onQueryChange = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LauncherSearchBarWithQueryPreview() {
    MaterialTheme {
        LauncherSearchBar(
            query = "Chrome",
            onQueryChange = {},
        )
    }
}
