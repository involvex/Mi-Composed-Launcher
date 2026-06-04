package com.micomposed.launcher.feature.home

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.micomposed.launcher.feature.home.components.WidgetPickerBottomSheet
import com.micomposed.launcher.feature.home.components.WorkspaceActionsSheet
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
    onMoveDockItem: (Long, Int) -> Unit,
    onAddPage: () -> Unit = {},
    onRemovePage: (Int) -> Unit = {},
    onSetDefaultLauncher: () -> Unit = {},
    onEnterEditModeForced: () -> Unit = onToggleEditMode,
    onWidgetProviderPicked: (AppWidgetProviderInfo) -> Unit = {},
    canClearIconOverride: Boolean = false,
    onClearIconOverride: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showWorkspaceActions by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }
    var confirmRemovePage by remember { mutableStateOf<Int?>(null) }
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
                    canClearIconOverride = canClearIconOverride,
                    onOpenSettings = onOpenSettings,
                    onDone = onExitEditMode,
                    onAddWidget = { showWidgetPicker = true },
                    onRemove = onRemoveSelected,
                    onCustomizeIcon = onCustomizeSelectedIcon,
                    onClearIconOverride = onClearIconOverride,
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
                                        detectTapGestures(onLongPress = { showWorkspaceActions = true })
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                ) {
                    if (showEmptyHint) {
                        Text(
                            text = "Long-press empty space for options",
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
                        onEmptyLongPress = { showWorkspaceActions = true },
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
                onMoveDockItem = onMoveDockItem,
            )
        }

        WorkspaceActionsSheet(
            visible = showWorkspaceActions,
            pageCount = pages.size,
            currentPageIndex = pagerState.currentPage,
            isDefaultLauncher = state.isDefaultLauncher,
            onDismiss = { showWorkspaceActions = false },
            onCustomize = {
                showWorkspaceActions = false
                onEnterEditModeForced()
            },
            onAddHomeScreen = {
                showWorkspaceActions = false
                onAddPage()
            },
            onRemoveHomeScreen = {
                showWorkspaceActions = false
                confirmRemovePage = pagerState.currentPage
            },
            onAddWidget = {
                showWorkspaceActions = false
                showWidgetPicker = true
            },
            onOpenSettings = {
                showWorkspaceActions = false
                onOpenSettings()
            },
            onSetDefaultLauncher = {
                showWorkspaceActions = false
                onSetDefaultLauncher()
            },
        )

        confirmRemovePage?.let { pageIndex ->
            AlertDialog(
                onDismissRequest = { confirmRemovePage = null },
                title = { Text("Remove home screen?") },
                text = { Text("Apps on page ${pageIndex + 1} will be removed from the workspace.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onRemovePage(pageIndex)
                            confirmRemovePage = null
                        },
                    ) {
                        Text("Remove")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmRemovePage = null }) {
                        Text("Cancel")
                    }
                },
            )
        }

        WidgetPickerBottomSheet(
            visible = showWidgetPicker,
            onDismiss = { showWidgetPicker = false },
            onWidgetSelected = { info ->
                showWidgetPicker = false
                onWidgetProviderPicked(info)
            },
            onUseSystemPicker = {
                showWidgetPicker = false
                onAddWidget()
            },
        )

        if (state.isEditMode) {
            Text(
                text =
                    if (selectedItemId != null) {
                        "Drag icons to move · drop on another app to folder · drag dock in edit mode"
                    } else {
                        "Long-press empty space for menu · drag icons to rearrange"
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
            onMoveDockItem = { _, _ -> },
        )
    }
}
