package com.micomposed.launcher.feature.drawer

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.feature.search.LauncherSearchBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerSheet(
    visible: Boolean,
    apps: List<LauncherAppInfo>,
    sections: Map<Char, List<LauncherAppInfo>>,
    searchQuery: String,
    iconCache: Map<String, Drawable?>,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppKey) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
    ) {
        AppDrawerContent(
            sections = sections,
            searchQuery = searchQuery,
            iconCache = iconCache,
            onSearchQueryChange = onSearchQueryChange,
            onAppClick = onAppClick,
        )
    }
}

@Composable
fun AppDrawerContent(
    sections: Map<Char, List<LauncherAppInfo>>,
    searchQuery: String,
    iconCache: Map<String, Drawable?>,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
    ) {
        Text(
            text = "Apps",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        LauncherSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        Text(
            text = "No ads · No feed · Your apps only",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 8.dp),
        )
        LazyColumn {
            val sortedKeys = sections.keys.sorted()
            sortedKeys.forEach { letter ->
                item(key = "header_$letter") {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                val sectionApps = sections[letter] ?: emptyList()
                items(sectionApps, key = { it.key.componentKey }) { app ->
                    DrawerAppRow(
                        app = app,
                        drawable = iconCache[app.key.componentKey],
                        onClick = { onAppClick(app.key) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerSheetPreview() {
    val sampleApps =
        listOf(
            LauncherAppInfo(AppKey("com.android.settings", ".Settings"), "Settings", true),
            LauncherAppInfo(
                AppKey("com.android.chrome", "com.google.android.apps.chrome.Main"),
                "Chrome",
                false,
            ),
            LauncherAppInfo(
                AppKey("com.google.android.calendar", "com.android.calendar.AllInOneActivity"),
                "Calendar",
                false,
            ),
            LauncherAppInfo(AppKey("com.micomposed.launcher", ".MainActivity"), "Mi Launcher", false),
        )
    val sections = sampleApps.groupBy { it.title.first().uppercaseChar() }

    MaterialTheme {
        AppDrawerSheet(
            visible = true,
            apps = sampleApps,
            sections = sections,
            searchQuery = "",
            iconCache = emptyMap(),
            onSearchQueryChange = {},
            onAppClick = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerContentPreview() {
    val sampleApps =
        listOf(
            LauncherAppInfo(AppKey("com.android.settings", ".Settings"), "Settings", true),
            LauncherAppInfo(
                AppKey("com.android.chrome", "com.google.android.apps.chrome.Main"),
                "Chrome",
                false,
            ),
            LauncherAppInfo(
                AppKey("com.google.android.calendar", "com.android.calendar.AllInOneActivity"),
                "Calendar",
                false,
            ),
            LauncherAppInfo(AppKey("com.micomposed.launcher", ".MainActivity"), "Mi Launcher", false),
        )
    val sections = sampleApps.groupBy { it.title.first().uppercaseChar() }

    MaterialTheme {
        AppDrawerContent(
            sections = sections,
            searchQuery = "",
            iconCache = emptyMap(),
            onSearchQueryChange = {},
            onAppClick = {},
        )
    }
}
