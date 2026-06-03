package com.micomposed.launcher.feature.home

import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.LauncherUiState
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.feature.home.components.AppGrid
import com.micomposed.launcher.feature.home.components.DockAppUi
import com.micomposed.launcher.feature.home.components.DockBar
import com.micomposed.launcher.feature.home.components.GridCellUi

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    dockAlpha: Float,
    resolveIcon: suspend (AppKey) -> Drawable?,
    iconCache: Map<String, Drawable?>,
    onAppClick: (AppKey) -> Unit,
    onAppLongClick: (WorkspaceItem) -> Unit,
    onDockClick: (AppKey) -> Unit,
    onSwipeUp: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onEnterEditMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = state.pages.ifEmpty { listOf(com.micomposed.launcher.core.model.WorkspacePage(0, emptyList())) }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (totalDrag < -80f) onSwipeUp()
                            totalDrag = 0f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                        },
                    )
                },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { pageIndex ->
                val page = pages[pageIndex]
                val cells =
                    page.items.mapNotNull { item ->
                        when (item) {
                            is WorkspaceItem.AppItem -> {
                                val app = state.allApps.find { it.key == item.appKey }
                                GridCellUi(
                                    item = item,
                                    label = app?.title ?: item.appKey.packageName,
                                    drawable = iconCache[item.appKey.componentKey],
                                )
                            }
                            is WorkspaceItem.FolderItem ->
                                GridCellUi(
                                    item = item,
                                    label = item.title,
                                    drawable = null,
                                )
                            is WorkspaceItem.WidgetItem ->
                                GridCellUi(
                                    item = item,
                                    label = "Widget",
                                    drawable = null,
                                )
                        }
                    }
                if (cells.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Long-press to customize",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                } else {
                    AppGrid(
                        cells = cells,
                        gridSpec = state.preferences.gridSpec,
                        iconShape = state.preferences.iconShape,
                        isEditMode = state.isEditMode,
                        onAppClick = { item ->
                            when (item) {
                                is WorkspaceItem.AppItem -> onAppClick(item.appKey)
                                is WorkspaceItem.FolderItem -> onAppLongClick(item)
                                else -> Unit
                            }
                        },
                        onAppLongClick = {
                            if (!state.isEditMode) onEnterEditMode()
                            onAppLongClick(it)
                        },
                    )
                }
            }

            val dockApps =
                state.dock.map { slot ->
                    val key = slot.appKey
                    DockAppUi(
                        slot = slot,
                        label =
                            key?.let { k ->
                                state.allApps.find { it.key == k }?.title ?: k.packageName
                            } ?: "",
                        drawable = key?.let { iconCache[it.componentKey] },
                    )
                }
            DockBar(
                apps = dockApps,
                gridSpec = state.preferences.gridSpec,
                iconShape = state.preferences.iconShape,
                dockAlpha = dockAlpha,
                isEditMode = state.isEditMode,
                onAppClick = { slot -> slot.appKey?.let(onDockClick) },
                onAppLongClick = { onEnterEditMode() },
            )
        }

        if (pages.size > 1) {
            Text(
                text = "${pagerState.currentPage + 1} / ${pages.size}",
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
