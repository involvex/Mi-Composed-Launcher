package com.micomposed.launcher.domain.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.micomposed.launcher.core.datastore.LauncherPreferencesStore
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.FolderContents
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.GestureMap
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.core.model.LayoutImportResult
import com.micomposed.launcher.core.model.LayoutImportStats
import com.micomposed.launcher.core.model.LauncherUiState
import com.micomposed.launcher.data.apps.PackageRepository
import com.micomposed.launcher.data.icons.IconResolver
import com.micomposed.launcher.data.theme.ThemeEngine
import android.net.Uri
import com.micomposed.launcher.data.workspace.WorkspaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LauncherViewModel
    @Inject
    constructor(
        private val packageRepository: PackageRepository,
        private val workspaceRepository: WorkspaceRepository,
        private val preferencesStore: LauncherPreferencesStore,
        private val iconResolver: IconResolver,
        private val themeEngine: ThemeEngine,
    ) : ViewModel() {
        private val manualState = MutableStateFlow(ManualUiFlags())
        private var searchDebounceJob: Job? = null

        val uiState =
            combine(
                packageRepository.apps,
                workspaceRepository.observeWorkspace(),
                preferencesStore.preferences,
                preferencesStore.onboardingComplete,
                manualState,
            ) { apps, workspace, prefs, onboardingDone, manual ->
                val query = manual.debouncedSearchQuery.trim().lowercase()
                val drawerApps =
                    if (query.isEmpty()) {
                        apps
                    } else {
                        apps.filter {
                            it.title.lowercase().contains(query) ||
                                it.key.packageName.lowercase().contains(query)
                        }
                    }
                LauncherUiState(
                    pages = workspace.pages,
                    dock = workspace.dock,
                    allApps = apps,
                    drawerApps = drawerApps,
                    preferences = prefs,
                    isEditMode = manual.isEditMode,
                    isDrawerOpen = manual.isDrawerOpen,
                    isSettingsOpen = manual.isSettingsOpen,
                    activeFolder = manual.activeFolder,
                    currentPageIndex = manual.currentPageIndex,
                    searchQuery = manual.searchQuery,
                    isLoading = apps.isEmpty(),
                    isDefaultLauncher = manual.isDefaultLauncher,
                    showOnboarding = !onboardingDone || manual.forceOnboarding,
                )
            }.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                LauncherUiState(isLoading = true),
            )

        val selectedItemId: Long?
            get() = manualState.value.selectedItemId

        init {
            viewModelScope.launch {
                packageRepository.refresh()
                val apps = packageRepository.apps.value
                workspaceRepository.ensureDefaultWorkspace(apps)
            }
        }

        fun refreshApps() {
            viewModelScope.launch { packageRepository.refresh() }
        }

        fun launchApp(key: AppKey) {
            packageRepository.launchApp(key)
            setDrawerOpen(false)
        }

        fun setDrawerOpen(open: Boolean) {
            manualState.update { it.copy(isDrawerOpen = open) }
        }

        fun setSettingsOpen(open: Boolean) {
            manualState.update { it.copy(isSettingsOpen = open) }
        }

        fun setEditMode(enabled: Boolean) {
            manualState.update {
                it.copy(isEditMode = enabled, selectedItemId = if (enabled) it.selectedItemId else null)
            }
        }

        fun toggleEditMode() {
            manualState.update { flags ->
                if (flags.isEditMode) {
                    flags.copy(isEditMode = false, selectedItemId = null)
                } else if (!uiState.value.preferences.lockHomeLayout) {
                    flags.copy(isEditMode = true)
                } else {
                    flags
                }
            }
        }

        fun enterEditModeForced() {
            setEditMode(true)
        }

        fun handleDoubleTap() {
            val prefs = uiState.value.preferences
            when (prefs.gestureMap.doubleTap) {
                GestureAction.LockHomeLayout ->
                    viewModelScope.launch {
                        preferencesStore.setLockHomeLayout(!prefs.lockHomeLayout)
                    }
                GestureAction.OpenSettings -> setSettingsOpen(true)
                GestureAction.None -> Unit
                else -> toggleEditMode()
            }
        }

        fun setGestureMap(gestureMap: GestureMap) {
            viewModelScope.launch { preferencesStore.setGestureMap(gestureMap) }
        }

        fun setSwipeDownAction(action: GestureAction) {
            val map = uiState.value.preferences.gestureMap.copy(swipeDown = action)
            setGestureMap(map)
        }

        fun setLockHomeLayout(locked: Boolean) {
            viewModelScope.launch { preferencesStore.setLockHomeLayout(locked) }
        }

        fun setFillUninstalledCells(enabled: Boolean) {
            viewModelScope.launch { preferencesStore.setFillUninstalledCells(enabled) }
        }

        fun removeWorkspacePage(
            pageIndex: Int,
            onResult: (Boolean) -> Unit,
        ) {
            viewModelScope.launch {
                val ok = workspaceRepository.removePage(pageIndex)
                if (ok) {
                    val pageCount = workspaceRepository.observeWorkspace().first().pages.size
                    val maxIndex = (pageCount - 1).coerceAtLeast(0)
                    manualState.update { flags ->
                        val newIndex =
                            when {
                                flags.currentPageIndex > pageIndex -> flags.currentPageIndex - 1
                                flags.currentPageIndex == pageIndex ->
                                    pageIndex.coerceAtMost(maxIndex)
                                else -> flags.currentPageIndex
                            }.coerceIn(0, maxIndex)
                        flags.copy(currentPageIndex = newIndex, isEditMode = false, selectedItemId = null)
                    }
                }
                onResult(ok)
            }
        }

        fun setCurrentPage(index: Int) {
            manualState.update { it.copy(currentPageIndex = index) }
        }

        fun setSearchQuery(query: String) {
            manualState.update { it.copy(searchQuery = query) }
            searchDebounceJob?.cancel()
            searchDebounceJob =
                viewModelScope.launch {
                    delay(300)
                    manualState.update { it.copy(debouncedSearchQuery = query) }
                }
        }

        fun selectWorkspaceItem(itemId: Long) {
            manualState.update { it.copy(selectedItemId = itemId) }
        }

        fun moveDockItem(
            itemId: Long,
            targetSlotIndex: Int,
        ) {
            if (uiState.value.preferences.lockHomeLayout) return
            viewModelScope.launch {
                workspaceRepository.moveDockItem(itemId, targetSlotIndex)
            }
        }

        fun removeSelectedItem() {
            val itemId = manualState.value.selectedItemId ?: return
            viewModelScope.launch {
                workspaceRepository.removeItem(itemId)
                manualState.update { it.copy(selectedItemId = null) }
            }
        }

        fun openFolder(folderId: Long) {
            viewModelScope.launch {
                val folder = workspaceRepository.observeFolder(folderId).first()
                manualState.update { it.copy(activeFolder = folder) }
            }
        }

        fun closeFolder() {
            manualState.update { it.copy(activeFolder = null) }
        }

        fun setDefaultLauncherStatus(isDefault: Boolean) {
            manualState.update { it.copy(isDefaultLauncher = isDefault) }
        }

        fun completeOnboarding() {
            viewModelScope.launch { preferencesStore.setOnboardingComplete() }
            manualState.update { it.copy(forceOnboarding = false) }
        }

        fun showSetupWizardAgain() {
            viewModelScope.launch {
                preferencesStore.clearOnboardingComplete()
            }
            manualState.update { it.copy(forceOnboarding = true) }
        }

        fun updateGridSpec(gridSpec: GridSpec) {
            viewModelScope.launch { preferencesStore.updateGridSpec(gridSpec) }
        }

        fun setIconShape(shape: IconShape) {
            viewModelScope.launch { preferencesStore.setIconShape(shape) }
        }

        fun setDynamicColor(enabled: Boolean) {
            viewModelScope.launch {
                preferencesStore.setDynamicColor(enabled)
                themeEngine.setDynamicColor(enabled)
            }
        }

        fun setIconPack(packageName: String?) {
            viewModelScope.launch {
                preferencesStore.setIconPackPackage(packageName)
                iconResolver.setActiveIconPack(packageName)
            }
        }

        fun addWorkspacePage() {
            viewModelScope.launch { workspaceRepository.addPage() }
        }

        fun moveWorkspaceItem(
            itemId: Long,
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
        ) {
            viewModelScope.launch {
                workspaceRepository.moveItemToCell(itemId, pageIndex, cellX, cellY)
            }
        }

        fun dropItemAtCell(
            itemId: Long,
            cellX: Int,
            cellY: Int,
        ) {
            if (uiState.value.preferences.lockHomeLayout) return
            val pageIndex = manualState.value.currentPageIndex
            viewModelScope.launch {
                workspaceRepository.dropItemAtCell(itemId, pageIndex, cellX, cellY)
                manualState.update { it.copy(selectedItemId = null) }
            }
        }

        fun findSelectedAppKey(): AppKey? {
            val itemId = manualState.value.selectedItemId ?: return null
            val pages = uiState.value.pages
            for (page in pages) {
                for (item in page.items) {
                    if (item.id == itemId && item is com.micomposed.launcher.core.model.WorkspaceItem.AppItem) {
                        return item.appKey
                    }
                }
            }
            return null
        }

        fun setIconOverrideForSelected(
            uri: Uri,
            onDone: (Boolean) -> Unit,
        ) {
            val key = findSelectedAppKey()
            if (key == null) {
                onDone(false)
                return
            }
            viewModelScope.launch {
                iconResolver.setOverride(key, uri)
                onDone(true)
            }
        }

        suspend fun selectedAppHasIconOverride(): Boolean {
            val key = findSelectedAppKey() ?: return false
            return iconResolver.hasOverride(key)
        }

        fun clearIconOverrideForSelected(onDone: (Boolean) -> Unit) {
            val key = findSelectedAppKey()
            if (key == null) {
                onDone(false)
                return
            }
            viewModelScope.launch {
                iconResolver.clearOverride(key)
                onDone(true)
            }
        }

        fun setWallpaperUri(uri: Uri?) {
            viewModelScope.launch {
                preferencesStore.setWallpaperUri(uri?.toString())
            }
        }

        fun importThemeZip(
            input: java.io.InputStream,
            onResult: (Boolean) -> Unit,
        ) {
            viewModelScope.launch {
                val result = themeEngine.importThemeFromZip(input)
                if (result.isSuccess) {
                    preferencesStore.setActiveThemeId(result.getOrNull()?.id)
                }
                onResult(result.isSuccess)
            }
        }

        fun addWidgetToWorkspace(
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
            spanX: Int,
            spanY: Int,
            appWidgetId: Int,
            providerPackage: String,
            providerClass: String,
        ) {
            viewModelScope.launch {
                workspaceRepository.addWidgetItem(
                    pageIndex,
                    cellX,
                    cellY,
                    spanX,
                    spanY,
                    appWidgetId,
                    providerPackage,
                    providerClass,
                )
            }
        }

        fun addWidgetAtNextFreeCell(
            appWidgetId: Int,
            providerPackage: String,
            providerClass: String,
            spanX: Int = 2,
            spanY: Int = 2,
        ) {
            viewModelScope.launch {
                val pageIndex = manualState.value.currentPageIndex
                val grid = uiState.value.preferences.gridSpec
                val cell =
                    workspaceRepository.findEmptyCell(
                        pageIndex,
                        grid.columns,
                        grid.rows,
                    ) ?: return@launch
                workspaceRepository.addWidgetItem(
                    pageIndex,
                    cell.first,
                    cell.second,
                    spanX,
                    spanY,
                    appWidgetId,
                    providerPackage,
                    providerClass,
                )
            }
        }

        fun exportWorkspaceJson(onResult: (String) -> Unit) {
            viewModelScope.launch {
                onResult(workspaceRepository.exportBackupJson())
            }
        }

        fun importWorkspaceJson(
            json: String,
            onResult: (Boolean) -> Unit,
        ) {
            viewModelScope.launch {
                onResult(workspaceRepository.importLayoutFromJson(json).isSuccess)
            }
        }

        fun importLayoutFromDatabaseFile(
            dbPath: String,
            onResult: (LayoutImportResult) -> Unit,
        ) {
            viewModelScope.launch {
                onResult(
                    workspaceRepository.importLayoutFromDatabaseFile(dbPath).toLayoutImportResult(),
                )
            }
        }

        fun importLayoutFromXml(
            xml: String,
            onResult: (LayoutImportResult) -> Unit,
        ) {
            viewModelScope.launch {
                onResult(workspaceRepository.importLayoutFromXml(xml).toLayoutImportResult())
            }
        }

        fun importLayoutFromAutoDetectedFile(
            text: String,
            onResult: (LayoutImportResult) -> Unit,
        ) {
            viewModelScope.launch {
                onResult(
                    workspaceRepository.importLayoutFromAutoDetectedText(text).toLayoutImportResult(),
                )
            }
        }

        private fun Result<LayoutImportStats>.toLayoutImportResult(): LayoutImportResult =
            fold(
                onSuccess = { stats ->
                    LayoutImportResult(
                        success = true,
                        message = formatImportMessage(stats),
                        stats = stats,
                    )
                },
                onFailure = { error ->
                    LayoutImportResult(
                        success = false,
                        message = error.message ?: "Import failed",
                    )
                },
            )

        private fun formatImportMessage(stats: LayoutImportStats): String {
            val parts =
                buildList {
                    add("${stats.appCount} apps")
                    if (stats.folderCount > 0) add("${stats.folderCount} folders")
                    if (stats.dockCount > 0) add("${stats.dockCount} dock icons")
                    add("${stats.pageCount} pages")
                }
            val skipped =
                buildList {
                    if (stats.skippedWidgets > 0) add("${stats.skippedWidgets} widgets skipped")
                    if (stats.skippedItems > 0) add("${stats.skippedItems} items skipped")
                }
            return "Imported ${parts.joinToString(", ")}." +
                if (skipped.isEmpty()) "" else " ${skipped.joinToString(", ")}."
        }

        fun exportThemeJson(onResult: (String?) -> Unit) {
            onResult(themeEngine.exportActiveThemeJson())
        }

        fun importThemeJson(text: String): Boolean = themeEngine.importThemeFromJsonString(text).isSuccess

        fun getDrawerSections(apps: List<LauncherAppInfo>): Map<Char, List<LauncherAppInfo>> =
            apps.groupBy { app ->
                val first = app.title.firstOrNull()?.uppercaseChar() ?: '#'
                if (first in 'A'..'Z') first else '#'
            }

        private data class ManualUiFlags(
            val isEditMode: Boolean = false,
            val isDrawerOpen: Boolean = false,
            val isSettingsOpen: Boolean = false,
            val activeFolder: FolderContents? = null,
            val currentPageIndex: Int = 0,
            val searchQuery: String = "",
            val debouncedSearchQuery: String = "",
            val selectedItemId: Long? = null,
            val isDefaultLauncher: Boolean = false,
            val forceOnboarding: Boolean = false,
        )
    }
