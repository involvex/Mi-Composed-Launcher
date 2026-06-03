package com.micomposed.launcher.feature.home.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.WorkspaceItem

data class GridCellUi(
    val item: WorkspaceItem,
    val label: String,
    val drawable: Drawable?,
)

@Composable
fun AppGrid(
    cells: List<GridCellUi>,
    gridSpec: GridSpec,
    iconShape: IconShape,
    isEditMode: Boolean,
    onAppClick: (WorkspaceItem) -> Unit,
    onAppLongClick: (WorkspaceItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(gridSpec.columns),
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        items(cells, key = { it.item.id }) { cell ->
            AppIcon(
                label = cell.label,
                iconDrawable = cell.drawable,
                iconSizeDp = gridSpec.iconSizeDp,
                iconShape = iconShape,
                showLabel = gridSpec.showLabels,
                isEditMode = isEditMode,
                onClick = { onAppClick(cell.item) },
                onLongClick = { onAppLongClick(cell.item) },
            )
        }
    }
}
