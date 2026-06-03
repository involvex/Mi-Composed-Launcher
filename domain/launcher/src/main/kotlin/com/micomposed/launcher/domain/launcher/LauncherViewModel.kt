package com.micomposed.launcher.domain.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.micomposed.launcher.core.datastore.LauncherPreferencesStore
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.core.model.LauncherPreferences
import com.micomposed.launcher.core.model.LauncherUiState
import com.micomposed.launcher.data.apps.PackageRepository
import com.micomposed.launcher.data.icons.IconResolver
import com.micomposed.launcher.data.theme.ThemeEngine
import com.micomposed.launcher.data.workspace.WorkspaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

        val uiState =
            combine(
                packageRepository.apps,
                workspaceRepository.observeWorkspace(),
                preferencesStore.preferences,
                preferencesStore.onboardingComplete,
                manualState,
            ) { apps, workspace, prefs, onboardingDone, manual ->
                val query = manual.searchQuery.trim().lowercase()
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
            manualState.update { it.copy(isEditMode = enabled) }
        }

        fun setCurrentPage(index: Int) {
            manualState.update { it.copy(currentPageIndex = index) }
        }

        fun setSearchQuery(query: String) {
            manualState.update { it.copy(searchQuery = query) }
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
                workspaceRepository.moveItem(itemId, pageIndex, cellX, cellY)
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

        fun getDrawerSections(apps: List<LauncherAppInfo>): Map<Char, List<LauncherAppInfo>> =
            apps.groupBy { app ->
                val first = app.title.firstOrNull()?.uppercaseChar() ?: '#'
                if (first in 'A'..'Z') first else '#'
            }

        private data class ManualUiFlags(
            val isEditMode: Boolean = false,
            val isDrawerOpen: Boolean = false,
            val isSettingsOpen: Boolean = false,
            val activeFolder: com.micomposed.launcher.core.model.FolderContents? = null,
            val currentPageIndex: Int = 0,
            val searchQuery: String = "",
            val isDefaultLauncher: Boolean = false,
            val forceOnboarding: Boolean = false,
        )
    }
