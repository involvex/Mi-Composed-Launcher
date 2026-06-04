package com.micomposed.launcher.feature.home.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape

data class DockAppUi(
    val slot: DockSlot,
    val label: String,
    val drawable: Drawable?,
)

@Composable
fun DockBar(
    apps: List<DockAppUi>,
    gridSpec: GridSpec,
    iconShape: IconShape,
    dockAlpha: Float,
    isEditMode: Boolean,
    onAppClick: (DockSlot) -> Unit,
    onAppLongClick: (DockSlot) -> Unit,
    onMoveDockItem: (Long, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragHighlightSlot by remember { mutableIntStateOf(-1) }
    var draggingItemId by remember { mutableStateOf<Long?>(null) }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black.copy(alpha = dockAlpha))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        apps.forEachIndexed { index, dockApp ->
            val slotIndex = dockApp.slot.index
            val itemId = dockApp.slot.itemId
            val isDropTarget = isEditMode && dragHighlightSlot == slotIndex
            val isDragging = itemId != null && draggingItemId == itemId
            Box(
                modifier =
                    Modifier
                        .size((gridSpec.iconSizeDp + 16).dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (isDropTarget) {
                                Modifier.background(Color.White.copy(alpha = 0.12f))
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (isEditMode && itemId != null && dockApp.slot.appKey != null) {
                                Modifier.pointerInput(itemId) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingItemId = itemId
                                            dragHighlightSlot = slotIndex
                                        },
                                        onDrag = { change, _ ->
                                            val slotWidth = size.width.toFloat() / apps.size.coerceAtLeast(1)
                                            val localX = change.position.x.coerceIn(0f, size.width.toFloat())
                                            dragHighlightSlot =
                                                (localX / slotWidth).toInt().coerceIn(0, apps.lastIndex)
                                        },
                                        onDragEnd = {
                                            val targetSlot = dragHighlightSlot
                                            val dragged = draggingItemId
                                            draggingItemId = null
                                            dragHighlightSlot = -1
                                            if (dragged != null && targetSlot >= 0) {
                                                onMoveDockItem(dragged, targetSlot)
                                            }
                                        },
                                        onDragCancel = {
                                            draggingItemId = null
                                            dragHighlightSlot = -1
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            },
                        )
                        .alpha(if (isDragging) 0.35f else 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (dockApp.slot.appKey != null && dockApp.drawable != null) {
                    AppIcon(
                        label = dockApp.label,
                        iconDrawable = dockApp.drawable,
                        iconSizeDp = gridSpec.iconSizeDp,
                        iconShape = iconShape,
                        showLabel = false,
                        isEditMode = isEditMode,
                        onClick = { onAppClick(dockApp.slot) },
                        onLongClick = { onAppLongClick(dockApp.slot) },
                        wiggleInEditMode = isEditMode,
                    )
                }
            }
        }
    }
}
