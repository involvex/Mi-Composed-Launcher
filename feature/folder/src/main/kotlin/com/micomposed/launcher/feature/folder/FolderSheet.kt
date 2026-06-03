package com.micomposed.launcher.feature.folder

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.FolderContents
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.feature.home.components.AppIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderSheet(
    folder: FolderContents?,
    gridSpec: GridSpec,
    iconShape: IconShape,
    iconCache: Map<String, Drawable?>,
    allAppTitles: Map<String, String>,
    onAppClick: (AppKey) -> Unit,
    onDismiss: () -> Unit,
) {
    val contents = folder ?: return
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Text(
            text = contents.title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(contents.apps, key = { it.componentKey }) { key ->
                AppIcon(
                    label = allAppTitles[key.componentKey] ?: key.packageName,
                    iconDrawable = iconCache[key.componentKey],
                    iconSizeDp = gridSpec.iconSizeDp,
                    iconShape = iconShape,
                    showLabel = gridSpec.showLabels,
                    isEditMode = false,
                    onClick = { onAppClick(key) },
                    onLongClick = {},
                )
            }
        }
    }
}
