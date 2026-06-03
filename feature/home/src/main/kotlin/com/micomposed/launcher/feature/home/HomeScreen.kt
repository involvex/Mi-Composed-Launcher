package com.micomposed.launcher.feature.home

import android.appwidget.AppWidgetHostView
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.tooling.preview.Preview
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.core.model.LauncherUiState
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.core.model.WorkspacePage
import com.micomposed.launcher.feature.home.components.DockAppUi
import com.micomposed.launcher.feature.home.components.DockBar
import com.micomposed.launcher.feature.home.components.EditModeToolbar
import com.micomposed.launcher.feature.home.components.PageIndicatorDots
import com.micomposed.launcher.feature.home.components.WorkspaceCellGrid
import com.micomposed.launcher.feature.home.gesture.homeScreenGestures

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    dockAlpha: Float,
    iconCache: Map<String, Drawable?>,
    selectedItemId: Long?,
    widgetViewFactory: (Int) -> AppWidgetHostView?,
    onAppClick: (AppKey) -> Unit,
    onFolderClick: (Long) -> Unit,
    onDockClick: (AppKey) -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onDoubleTap: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleEditMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectItem: (Long) -> Unit,
    onDropAtCell: (Long, Int, Int) -> Unit,
    onExitEditMode: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveSelected: () -> Unit,
    onCustomizeSelectedIcon: () -> Unit,
    canCustomizeSelectedIcon: Boolean,
    modifier: Modifier = Modifier,
) {
    val pages = state.pages.ifEmpty { listOf(WorkspacePage(0, emptyList())) }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val appTitles = state.allApps.associate { it.key.componentKey to it.title }
    val gestureMap = state.preferences.gestureMap

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .homeScreenGestures(
                    enabled = !state.isEditMode && !state.isDrawerOpen,
                    gestureMap = gestureMap,
                    onSwipeUp = onSwipeUp,
                    onSwipeDown = onSwipeDown,
                    onDoubleTap = onDoubleTap,
                ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.isEditMode) {
                EditModeToolbar(
                    hasSelection = selectedItemId != null,
                    canCustomizeIcon = canCustomizeSelectedIcon,
                    onOpenSettings = onOpenSettings,
                    onDone = onExitEditMode,
                    onAddWidget = onAddWidget,
                    onRemove = onRemoveSelected,
                    onCustomizeIcon = onCustomizeSelectedIcon,
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = !state.isEditMode,
            ) { pageIndex ->
                val page = pages[pageIndex]
                val showEmptyHint = page.items.isEmpty() && !state.isEditMode
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(
                                if (showEmptyHint) {
                                    Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = { onToggleEditMode() })
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                ) {
                    if (showEmptyHint) {
                        Text(
                            text = "Long-press empty space to customize",
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                    WorkspaceCellGrid(
                        items = page.items,
                        gridSpec = state.preferences.gridSpec,
                        iconShape = state.preferences.iconShape,
                        iconCache = iconCache,
                        appTitles = appTitles,
                        isEditMode = state.isEditMode,
                        selectedItemId = selectedItemId,
                        widgetViewFactory = widgetViewFactory,
                        onAppClick = onAppClick,
                        onFolderClick = onFolderClick,
                        onToggleEditMode = onToggleEditMode,
                        onSelectItem = onSelectItem,
                        onDropAtCell = onDropAtCell,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (pages.size > 1) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PageIndicatorDots(
                        pageCount = pages.size,
                        currentPage = pagerState.currentPage,
                        activeColor = MaterialTheme.colorScheme.primary,
                        inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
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
                onAppLongClick = { onToggleEditMode() },
            )
        }

        if (state.isEditMode) {
            Text(
                text =
                    if (selectedItemId != null) {
                        "Drag to move · drop on another app to create a folder"
                    } else {
                        "Long-press empty space to exit · drag icons to rearrange"
                    },
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 88.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val sampleAppKey = AppKey("com.example", "MainActivity")
    val sampleAppInfo = LauncherAppInfo(sampleAppKey, "Example App", false)
    val sampleWorkspaceItem = WorkspaceItem.AppItem(
        id = 1L,
        pageIndex = 0,
        cellX = 0,
        cellY = 0,
        spanX = 1,
        spanY = 1,
        appKey = sampleAppKey,
    )
    val samplePage = WorkspacePage(0, listOf(sampleWorkspaceItem))
    val sampleState =
        LauncherUiState(
            pages = listOf(samplePage),
            allApps = listOf(sampleAppInfo),
            dock = List(5) { i -> DockSlot(i, if (i == 0) sampleAppKey else null) },
            isLoading = false,
        )

    MaterialTheme {
        HomeScreen(
            state = sampleState,
            dockAlpha = 0.85f,
            iconCache = emptyMap(),
            selectedItemId = null,
            widgetViewFactory = { null },
            onAppClick = {},
            onFolderClick = {},
            onDockClick = {},
            onSwipeUp = {},
            onSwipeDown = {},
            onDoubleTap = {},
            onPageChanged = {},
            onToggleEditMode = {},
            onOpenSettings = {},
            onSelectItem = {},
            onDropAtCell = { _, _, _ -> },
            onExitEditMode = {},
            onAddWidget = {},
            onRemoveSelected = {},
            onCustomizeSelectedIcon = {},
            canCustomizeSelectedIcon = false,
        )
    }
}
