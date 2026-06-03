package com.micomposed.launcher.feature.home.components

import android.appwidget.AppWidgetHostView
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.feature.home.widget.LauncherWidgetHostView

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WorkspaceCellGrid(
    items: List<WorkspaceItem>,
    gridSpec: GridSpec,
    iconShape: IconShape,
    iconCache: Map<String, Drawable?>,
    appTitles: Map<String, String>,
    isEditMode: Boolean,
    selectedItemId: Long?,
    widgetViewFactory: (Int) -> AppWidgetHostView?,
    onAppClick: (AppKey) -> Unit,
    onFolderClick: (Long) -> Unit,
    onToggleEditMode: () -> Unit,
    onSelectItem: (Long) -> Unit,
    onMoveToCell: (Int, Int) -> Unit,
    onDragItemToCell: (Long, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = gridSpec.columns
    val rows = gridSpec.rows
    val density = LocalDensity.current
    val cellWidthDp = (gridSpec.iconSizeDp + gridSpec.horizontalSpacingDp).dp
    val cellHeightDp = (gridSpec.iconSizeDp + 24 + gridSpec.verticalSpacingDp).dp
    val cellWidthPx = with(density) { cellWidthDp.toPx() }
    val cellHeightPx = with(density) { cellHeightDp.toPx() }
    val itemByCell = items.associateBy { it.cellY * columns + it.cellX }
    var gridMetrics by remember { mutableStateOf<GridLayoutMetrics?>(null) }
    var dragHighlightCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Column(
        modifier =
            modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .onGloballyPositioned { coordinates ->
                    val topLeft = coordinates.positionInRoot()
                    val size = coordinates.size
                    gridMetrics =
                        GridLayoutMetrics(
                            bounds =
                                Rect(
                                    topLeft.x,
                                    topLeft.y,
                                    topLeft.x + size.width,
                                    topLeft.y + size.height,
                                ),
                            cellWidthPx = cellWidthPx,
                            cellHeightPx = cellHeightPx,
                            columns = columns,
                            rows = rows,
                        )
                },
    ) {
        for (row in 0 until rows) {
            Row {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    val item = itemByCell[index]
                    val isSelected = item != null && item.id == selectedItemId
                    val isDropTarget =
                        dragHighlightCell?.first == col && dragHighlightCell?.second == row
                    Box(
                        modifier =
                            Modifier
                                .width(cellWidthDp)
                                .height(cellHeightDp)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isEditMode && (isSelected || isDropTarget)) {
                                        Modifier.border(
                                            2.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(12.dp),
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .then(
                                    if (isEditMode && isDropTarget) {
                                        Modifier.background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .pointerInput(item?.id, isEditMode, selectedItemId) {
                                    when {
                                        isEditMode && item != null -> {
                                            detectDragGestures(
                                                onDragStart = {
                                                    onSelectItem(item.id)
                                                },
                                                onDrag = { change, _ ->
                                                    val metrics = gridMetrics ?: return@detectDragGestures
                                                    val rootPosition =
                                                        Offset(
                                                            metrics.bounds.left + col * metrics.cellWidthPx + change.position.x,
                                                            metrics.bounds.top + row * metrics.cellHeightPx + change.position.y,
                                                        )
                                                    dragHighlightCell = metrics.cellAt(rootPosition)
                                                },
                                                onDragEnd = {
                                                    val target = dragHighlightCell
                                                    dragHighlightCell = null
                                                    if (target != null) {
                                                        onDragItemToCell(
                                                            item.id,
                                                            target.first,
                                                            target.second,
                                                        )
                                                    }
                                                },
                                                onDragCancel = {
                                                    dragHighlightCell = null
                                                },
                                            )
                                        }
                                        isEditMode && item == null -> {
                                            detectTapGestures(
                                                onTap = {
                                                    if (selectedItemId != null) {
                                                        onMoveToCell(col, row)
                                                    }
                                                },
                                                onLongPress = { onToggleEditMode() },
                                            )
                                        }
                                        !isEditMode -> {
                                            detectTapGestures(
                                                onLongPress = { onToggleEditMode() },
                                                onTap = {
                                                    when (item) {
                                                        is WorkspaceItem.AppItem ->
                                                            onAppClick(item.appKey)
                                                        is WorkspaceItem.FolderItem ->
                                                            onFolderClick(item.folderId)
                                                        else -> Unit
                                                    }
                                                },
                                            )
                                        }
                                    }
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        when (item) {
                            is WorkspaceItem.AppItem -> {
                                val label =
                                    appTitles[item.appKey.componentKey]
                                        ?: item.appKey.packageName
                                AppIcon(
                                    label = label,
                                    iconDrawable = iconCache[item.appKey.componentKey],
                                    iconSizeDp = gridSpec.iconSizeDp,
                                    iconShape = iconShape,
                                    showLabel = gridSpec.showLabels,
                                    isEditMode = isEditMode,
                                    onClick = {
                                        if (isEditMode) {
                                            onSelectItem(item.id)
                                        } else {
                                            onAppClick(item.appKey)
                                        }
                                    },
                                    onLongClick = onToggleEditMode,
                                    wiggleInEditMode = isEditMode,
                                    modifier =
                                        if (isEditMode) {
                                            Modifier
                                        } else {
                                            Modifier
                                        },
                                )
                            }
                            is WorkspaceItem.FolderItem -> {
                                FolderCellIcon(
                                    title = item.title,
                                    iconSizeDp = gridSpec.iconSizeDp,
                                    isEditMode = isEditMode,
                                    wiggleInEditMode = isEditMode,
                                    onClick = {
                                        if (isEditMode) {
                                            onSelectItem(item.id)
                                        } else {
                                            onFolderClick(item.folderId)
                                        }
                                    },
                                    onLongClick = onToggleEditMode,
                                )
                            }
                            is WorkspaceItem.WidgetItem -> {
                                val hostView = widgetViewFactory(item.appWidgetId)
                                if (hostView != null) {
                                    LauncherWidgetHostView(
                                        hostView = hostView,
                                        modifier =
                                            Modifier
                                                .width((cellWidthDp.value * item.spanX).dp)
                                                .height((cellHeightDp.value * item.spanY).dp),
                                    )
                                } else {
                                    Text(
                                        text = "Widget",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                            null -> Unit
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderCellIcon(
    title: String,
    iconSizeDp: Int,
    isEditMode: Boolean,
    wiggleInEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f))
                .padding(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(iconSizeDp.dp)
                    .height(iconSizeDp.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (!isEditMode) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}
