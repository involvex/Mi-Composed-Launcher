package com.micomposed.launcher.core.model

import kotlinx.serialization.Serializable

/** Unique key for a launchable app on the device. */
@Serializable
data class AppKey(
    val packageName: String,
    val activityClassName: String,
    val userSerialNumber: Long = 0L,
) {
    val componentKey: String
        get() = "$packageName/$activityClassName#$userSerialNumber"
}

@Serializable
data class GridSpec(
    val columns: Int = 4,
    val rows: Int = 6,
    val iconSizeDp: Int = 56,
    val horizontalSpacingDp: Int = 8,
    val verticalSpacingDp: Int = 8,
    val showLabels: Boolean = true,
    val labelMaxLines: Int = 1,
)

enum class IconShape {
    Circle,
    RoundedSquare,
    Squircle,
}

enum class DockBehavior {
    Persistent,
    AutoHide,
}

enum class ScrollEffect {
    None,
    Parallax,
    Fade,
}

enum class GestureAction {
    None,
    AppDrawer,
    OpenSettings,
    NotificationShade,
    LockScreen,
    LockHomeLayout,
}

@Serializable
data class GestureMap(
    val swipeUp: GestureAction = GestureAction.AppDrawer,
    val swipeDown: GestureAction = GestureAction.OpenSettings,
    val doubleTap: GestureAction = GestureAction.None,
)

@Serializable
data class LauncherPreferences(
    val gridSpec: GridSpec = GridSpec(),
    val iconShape: IconShape = IconShape.Squircle,
    val dockBehavior: DockBehavior = DockBehavior.Persistent,
    val scrollEffect: ScrollEffect = ScrollEffect.Parallax,
    val gestureMap: GestureMap = GestureMap(),
    val lockHomeLayout: Boolean = false,
    val fillUninstalledCells: Boolean = false,
    val useDynamicColor: Boolean = true,
    val activeThemeId: String? = null,
    val activeIconPackPackage: String? = null,
    val drawerSearchQuery: String = "",
    val wallpaperUri: String? = null,
)

data class LauncherAppInfo(
    val key: AppKey,
    val title: String,
    val isSystemApp: Boolean,
)

sealed class WorkspaceItemId {
    data class App(val key: AppKey) : WorkspaceItemId()
    data class Folder(val folderId: Long) : WorkspaceItemId()
    data class Widget(val appWidgetId: Int) : WorkspaceItemId()
}

sealed class WorkspaceItem {
    abstract val id: Long
    abstract val pageIndex: Int
    abstract val cellX: Int
    abstract val cellY: Int
    abstract val spanX: Int
    abstract val spanY: Int

    data class AppItem(
        override val id: Long,
        override val pageIndex: Int,
        override val cellX: Int,
        override val cellY: Int,
        override val spanX: Int = 1,
        override val spanY: Int = 1,
        val appKey: AppKey,
    ) : WorkspaceItem()

    data class FolderItem(
        override val id: Long,
        override val pageIndex: Int,
        override val cellX: Int,
        override val cellY: Int,
        override val spanX: Int = 1,
        override val spanY: Int = 1,
        val folderId: Long,
        val title: String,
    ) : WorkspaceItem()

    data class WidgetItem(
        override val id: Long,
        override val pageIndex: Int,
        override val cellX: Int,
        override val cellY: Int,
        override val spanX: Int,
        override val spanY: Int,
        val appWidgetId: Int,
        val providerPackage: String,
        val providerClass: String,
    ) : WorkspaceItem()
}

data class WorkspacePage(
    val index: Int,
    val items: List<WorkspaceItem>,
)

data class DockSlot(
    val index: Int,
    val appKey: AppKey?,
    val itemId: Long? = null,
)

data class FolderContents(
    val folderId: Long,
    val title: String,
    val apps: List<AppKey>,
)

data class LauncherUiState(
    val pages: List<WorkspacePage> = emptyList(),
    val dock: List<DockSlot> = List(5) { DockSlot(it, null) },
    val allApps: List<LauncherAppInfo> = emptyList(),
    val drawerApps: List<LauncherAppInfo> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val isEditMode: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val activeFolder: FolderContents? = null,
    val currentPageIndex: Int = 0,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isDefaultLauncher: Boolean = false,
    val showOnboarding: Boolean = false,
)
