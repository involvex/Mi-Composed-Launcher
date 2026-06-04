package com.micomposed.launcher.feature.home.components

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

data class WidgetPickerEntry(
    val info: AppWidgetProviderInfo,
    val appLabel: String,
    val widgetLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetPickerBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onWidgetSelected: (AppWidgetProviderInfo) -> Unit,
    onUseSystemPicker: () -> Unit,
) {
    if (!visible) return
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allEntries =
        remember {
            val manager = AppWidgetManager.getInstance(context)
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val providers = manager.installedProviders
            providers
                .map { info ->
                    val appLabel =
                        runCatching {
                            pm.getApplicationLabel(
                                pm.getApplicationInfo(info.provider.packageName, 0),
                            ).toString()
                        }.getOrDefault(info.provider.packageName)
                    val widgetLabel = info.loadLabel(pm)?.toString() ?: appLabel
                    WidgetPickerEntry(info = info, appLabel = appLabel, widgetLabel = widgetLabel)
                }.sortedWith(compareBy({ it.appLabel }, { it.widgetLabel }))
        }
    var query by remember { mutableStateOf("") }
    val filtered =
        remember(allEntries, query) {
            val q = query.trim().lowercase()
            if (q.isEmpty()) {
                allEntries
            } else {
                allEntries.filter {
                    it.appLabel.lowercase().contains(q) ||
                        it.widgetLabel.lowercase().contains(q)
                }
            }
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = "Add widgets",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search widgets") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
            )
            if (filtered.isEmpty()) {
                Text(
                    "No widgets match your search.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = onUseSystemPicker, modifier = Modifier.padding(16.dp)) {
                    Text("Use system widget picker")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.info.provider.flattenToString() }) { entry ->
                        WidgetPickerCard(
                            entry = entry,
                            onAdd = { onWidgetSelected(entry.info) },
                        )
                    }
                }
                Button(
                    onClick = onUseSystemPicker,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("More widgets (system picker)")
                }
            }
        }
    }
}

@Composable
private fun WidgetPickerCard(
    entry: WidgetPickerEntry,
    onAdd: () -> Unit,
) {
    val context = LocalContext.current
    val previewDrawable: Drawable? = null
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val drawable =
                previewDrawable
                    ?: runCatching {
                        context.packageManager.getApplicationIcon(entry.info.provider.packageName)
                    }.getOrNull()
            if (drawable != null) {
                Image(
                    bitmap = drawable.toBitmap(128, 128).asImageBitmap(),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {}
            }
            Text(
                text = entry.widgetLabel,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = "${entry.appLabel} · Widget",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onAdd,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(36.dp),
            ) {
                Text("Add")
            }
        }
    }
}
