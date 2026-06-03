package com.micomposed.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.data.icons.IconResolver
import com.micomposed.launcher.data.theme.ThemeEngine
import com.micomposed.launcher.domain.launcher.LauncherViewModel
import com.micomposed.launcher.feature.drawer.AppDrawerSheet
import com.micomposed.launcher.feature.folder.FolderSheet
import com.micomposed.launcher.feature.home.HomeScreen
import com.micomposed.launcher.feature.home.components.WallpaperBackground
import com.micomposed.launcher.feature.onboarding.LauncherSetupScreen
import com.micomposed.launcher.feature.settings.AppearanceSettingsScreen
import com.micomposed.launcher.core.model.LayoutImportResult
import com.micomposed.launcher.util.DefaultLauncherHelper
import com.micomposed.launcher.util.ExternalLauncherLayoutReader
import com.micomposed.launcher.util.LauncherDbArchiveExtractor
import com.micomposed.launcher.util.UriReadPermission
import com.micomposed.launcher.widget.WidgetHostManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var iconResolver: IconResolver
    @Inject lateinit var themeEngine: ThemeEngine
    @Inject lateinit var widgetHostManager: WidgetHostManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        widgetHostManager.attachActivity(this)
        setContent {
            val viewModel: LauncherViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = isSystemInDarkTheme()
            val importedTheme by themeEngine.activeTheme.collectAsStateWithLifecycle()
            val themeWallpaperFile by themeEngine.themeWallpaperFile.collectAsStateWithLifecycle()
            val useDynamicColor by themeEngine.useDynamicColor.collectAsStateWithLifecycle()
            val colorScheme =
                themeEngine.resolveColorScheme(
                    darkTheme = darkTheme,
                    importedTheme = importedTheme,
                    useDynamic = useDynamicColor,
                )
            val dockAlpha = importedTheme?.dockAlpha ?: 0.85f

            MaterialTheme(colorScheme = colorScheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LauncherRoot(
                        state = state,
                        dockAlpha = dockAlpha,
                        themeWallpaperFile = themeWallpaperFile,
                        iconResolver = iconResolver,
                        viewModel = viewModel,
                        onSetDefaultLauncher = { DefaultLauncherHelper.requestDefaultLauncher(this) },
                        onOpenHomeSettings = { DefaultLauncherHelper.openHomeSettings(this) },
                        onRefreshDefaultLauncherStatus = {
                            viewModel.setDefaultLauncherStatus(
                                DefaultLauncherHelper.isDefaultLauncher(this),
                            )
                        },
                        onCompleteOnboarding = { viewModel.completeOnboarding() },
                        onLaunchApp = viewModel::launchApp,
                        onSwipeUp = { viewModel.setDrawerOpen(true) },
                        onSwipeDown = { viewModel.setSettingsOpen(true) },
                        onDoubleTap = { viewModel.toggleEditMode() },
                        onDrawerDismiss = { viewModel.setDrawerOpen(false) },
                        onSearchQuery = viewModel::setSearchQuery,
                        onPageChanged = viewModel::setCurrentPage,
                        onToggleEditMode = { viewModel.toggleEditMode() },
                        onFolderClick = viewModel::openFolder,
                        onCloseFolder = viewModel::closeFolder,
                        onOpenSettings = { viewModel.setSettingsOpen(true) },
                        onCloseSettings = { viewModel.setSettingsOpen(false) },
                        onShowSetupWizard = {
                            viewModel.setSettingsOpen(false)
                            viewModel.showSetupWizardAgain()
                        },
                        onGridColumnsChange = { cols ->
                            val g = state.preferences.gridSpec
                            viewModel.updateGridSpec(g.copy(columns = cols))
                        },
                        onIconSizeChange = { size ->
                            val g = state.preferences.gridSpec
                            viewModel.updateGridSpec(g.copy(iconSizeDp = size))
                        },
                        onIconShapeChange = viewModel::setIconShape,
                        onDynamicColorChange = viewModel::setDynamicColor,
                        onIconPackSelected = viewModel::setIconPack,
                        widgetHostManager = widgetHostManager,
                        onAddWidget = { addWidgetToHome(viewModel) },
                        onExitEditMode = { viewModel.setEditMode(false) },
                        onAddPage = { viewModel.addWorkspacePage() },
                        onSelectItem = viewModel::selectWorkspaceItem,
                        onDropAtCell = viewModel::dropItemAtCell,
                        onRemoveSelected = viewModel::removeSelectedItem,
                        selectedItemId = viewModel.selectedItemId,
                        onImportThemeFile = { uri -> importThemeFromUri(viewModel, uri) },
                        onImportThemeZip = { uri -> importThemeZipFromUri(viewModel, uri) },
                        onPickWallpaper = { uri -> applyWallpaperUri(viewModel, uri) },
                        onClearWallpaper = { viewModel.setWallpaperUri(null) },
                        onExportTheme = { exportThemeToClipboard() },
                        onExportWorkspace = { exportWorkspaceToClipboard(viewModel) },
                        onImportWorkspace = { uri -> importWorkspaceFromUri(viewModel, uri) },
                        onImportPocoLauncher = { importFromPocoLauncher(viewModel) },
                        onImportLauncherDatabase = { uri -> importLauncherDatabaseFromUri(viewModel, uri) },
                        getDrawerSections = { viewModel.getDrawerSections(it) },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Status refresh for setup wizard is handled in LauncherSetupScreen via lifecycle.
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            WidgetHostManager.REQUEST_BIND_APPWIDGET,
            WidgetHostManager.REQUEST_PICK_APPWIDGET,
            -> widgetHostManager.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onDestroy() {
        widgetHostManager.detachActivity()
        super.onDestroy()
    }

    private fun importThemeFromAssets() {
        runCatching {
            assets.open("themes/default_dark.json").use { stream ->
                themeEngine.importThemeFromJson(stream)
            }
        }
    }

    private fun addWidgetToHome(viewModel: LauncherViewModel) {
        widgetHostManager.pickWidget(this) { widgetId, info ->
            viewModel.addWidgetAtNextFreeCell(
                appWidgetId = widgetId,
                providerPackage = info.provider.packageName,
                providerClass = info.provider.className,
            )
        }
    }

    private fun importThemeFromUri(
        viewModel: LauncherViewModel,
        uri: Uri,
    ) {
        runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                themeEngine.importThemeFromJson(stream)
            }
        }.onSuccess {
            Toast.makeText(this, "Theme imported", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(this, "Theme import failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importThemeZipFromUri(
        viewModel: LauncherViewModel,
        uri: Uri,
    ) {
        runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                viewModel.importThemeZip(stream) { ok ->
                    Toast.makeText(
                        this,
                        if (ok) "Theme pack imported" else "Theme pack import failed",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }.onFailure {
            Toast.makeText(this, "Could not read theme zip", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyWallpaperUri(
        viewModel: LauncherViewModel,
        uri: Uri?,
    ) {
        if (uri == null) return
        UriReadPermission.persist(this, uri)
        viewModel.setWallpaperUri(uri)
        Toast.makeText(this, "Wallpaper updated", Toast.LENGTH_SHORT).show()
    }

    private fun exportThemeToClipboard() {
        val json = themeEngine.exportActiveThemeJson()
        if (json == null) {
            Toast.makeText(this, "Import a theme first", Toast.LENGTH_SHORT).show()
            return
        }
        copyToClipboard("mi-composed-theme.json", json)
        Toast.makeText(this, "Theme JSON copied", Toast.LENGTH_SHORT).show()
    }

    private fun exportWorkspaceToClipboard(viewModel: LauncherViewModel) {
        viewModel.exportWorkspaceJson { json ->
            copyToClipboard("mi-composed-workspace.json", json)
            Toast.makeText(this, "Workspace backup copied", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importWorkspaceFromUri(
        viewModel: LauncherViewModel,
        uri: Uri,
    ) {
        runCatching {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: return
            viewModel.importLayoutFromAutoDetectedFile(text) { result ->
                showLayoutImportToast(result)
            }
        }.onFailure {
            Toast.makeText(this, "Could not read file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importFromPocoLauncher(viewModel: LauncherViewModel) {
        when (val export = ExternalLauncherLayoutReader.exportLayout(this, packageName)) {
            is ExternalLauncherLayoutReader.ExportResult.Success ->
                viewModel.importLayoutFromXml(export.xml) { result ->
                    showLayoutImportToast(result)
                }
            is ExternalLauncherLayoutReader.ExportResult.Failure -> {
                val message =
                    when (export.reason) {
                        ExternalLauncherLayoutReader.ExportResult.Failure.Reason.NEEDS_POCO_AS_DEFAULT -> {
                            val current = export.defaultHomePackage ?: "another app"
                            "Default home is $current, not POCO/MIUI. Open Home app settings, choose POCO Launcher, import again, then switch back."
                        }
                        ExternalLauncherLayoutReader.ExportResult.Failure.Reason.NO_MIUI_LAUNCHER_INSTALLED ->
                            "POCO/MIUI launcher is not installed. Use Import launcher database (.db) instead."
                        ExternalLauncherLayoutReader.ExportResult.Failure.Reason.EXPORT_NOT_AVAILABLE ->
                            "POCO/MIUI did not expose layout XML (often blocked for third-party apps). " +
                                "Use Import launcher database from MIUI backup or a copied launcher.db."
                    }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun importLauncherDatabaseFromUri(
        viewModel: LauncherViewModel,
        uri: Uri,
    ) {
        val dbPath =
            LauncherDbArchiveExtractor.resolveDatabasePath(this, uri)
                ?: run {
                    Toast.makeText(
                        this,
                        "No launcher.db found in file",
                        Toast.LENGTH_LONG,
                    ).show()
                    return
                }
        viewModel.importLayoutFromDatabaseFile(dbPath) { result ->
            showLayoutImportToast(result)
        }
    }

    private fun showLayoutImportToast(result: LayoutImportResult) {
        Toast.makeText(
            this,
            result.message,
            if (result.success) Toast.LENGTH_LONG else Toast.LENGTH_SHORT,
        ).show()
    }

    private fun copyToClipboard(
        label: String,
        text: String,
    ) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

@Composable
private fun LauncherRoot(
    state: com.micomposed.launcher.core.model.LauncherUiState,
    dockAlpha: Float,
    themeWallpaperFile: java.io.File?,
    iconResolver: IconResolver,
    viewModel: LauncherViewModel,
    widgetHostManager: WidgetHostManager,
    selectedItemId: Long?,
    onSetDefaultLauncher: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRefreshDefaultLauncherStatus: () -> Unit,
    onCompleteOnboarding: () -> Unit,
    onLaunchApp: (AppKey) -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onDoubleTap: () -> Unit,
    onDrawerDismiss: () -> Unit,
    onSearchQuery: (String) -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleEditMode: () -> Unit,
    onFolderClick: (Long) -> Unit,
    onCloseFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onShowSetupWizard: () -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconSizeChange: (Int) -> Unit,
    onIconShapeChange: (com.micomposed.launcher.core.model.IconShape) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onIconPackSelected: (String?) -> Unit,
    onImportThemeFile: (Uri) -> Unit,
    onImportThemeZip: (Uri) -> Unit,
    onPickWallpaper: (Uri?) -> Unit,
    onClearWallpaper: () -> Unit,
    onExportTheme: () -> Unit,
    onExportWorkspace: () -> Unit,
    onImportWorkspace: (Uri) -> Unit,
    onImportPocoLauncher: () -> Unit,
    onImportLauncherDatabase: (Uri) -> Unit,
    onAddWidget: () -> Unit,
    onExitEditMode: () -> Unit,
    onAddPage: () -> Unit,
    onSelectItem: (Long) -> Unit,
    onDropAtCell: (Long, Int, Int) -> Unit,
    onRemoveSelected: () -> Unit,
    getDrawerSections: (List<com.micomposed.launcher.core.model.LauncherAppInfo>) -> Map<Char, List<com.micomposed.launcher.core.model.LauncherAppInfo>>,
) {
    val themeJsonPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportThemeFile(uri)
        }
    val themeZipPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportThemeZip(uri)
        }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val iconCache = remember { mutableStateMapOf<String, Drawable?>() }
    val pickIconImage =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            UriReadPermission.persist(context, uri)
            val key = viewModel.findSelectedAppKey() ?: return@rememberLauncherForActivityResult
            viewModel.setIconOverrideForSelected(uri) { ok ->
                if (ok) {
                    iconCache.remove(key.componentKey)
                    scope.launch {
                        iconCache[key.componentKey] = iconResolver.resolveIcon(key)
                    }
                }
            }
        }
    val pickWallpaperModern =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            onPickWallpaper(uri)
        }
    val pickWallpaperLegacy =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            onPickWallpaper(uri)
        }
    val canCustomizeSelectedIcon =
        remember(selectedItemId, state.pages) {
            viewModel.findSelectedAppKey() != null
        }
    val workspaceFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportWorkspace(uri)
        }
    val launcherDbFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportLauncherDatabase(uri)
        }

    LaunchedEffect(state.allApps, state.preferences.activeIconPackPackage) {
        state.allApps.forEach { app ->
            if (!iconCache.containsKey(app.key.componentKey)) {
                iconCache[app.key.componentKey] = iconResolver.resolveIcon(app.key)
            }
        }
    }

    LaunchedEffect(Unit) {
        onRefreshDefaultLauncherStatus()
    }

    WallpaperBackground(
        wallpaperUri = state.preferences.wallpaperUri,
        themeWallpaperFile = themeWallpaperFile,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            state.showOnboarding ->
                LauncherSetupScreen(
                    isDefaultLauncher = state.isDefaultLauncher,
                    onSetDefaultLauncher = onSetDefaultLauncher,
                    onOpenHomeSettings = onOpenHomeSettings,
                    onRefreshDefaultStatus = onRefreshDefaultLauncherStatus,
                    onComplete = onCompleteOnboarding,
                )
            state.isSettingsOpen ->
                AppearanceSettingsScreen(
                    preferences = state.preferences,
                    iconPacks = iconResolver.discoverIconPacks(),
                    onBack = onCloseSettings,
                    onGridColumnsChange = onGridColumnsChange,
                    onIconSizeChange = onIconSizeChange,
                    onIconShapeChange = onIconShapeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onIconPackSelected = onIconPackSelected,
                    onImportThemeJson = {
                        themeJsonPicker.launch(arrayOf("application/json", "text/*"))
                    },
                    onImportThemeZip = {
                        themeZipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                    },
                    onPickWallpaper = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pickWallpaperModern.launch(
                                PickVisualMediaRequest(PickVisualMedia.ImageOnly),
                            )
                        } else {
                            pickWallpaperLegacy.launch(arrayOf("image/*"))
                        }
                    },
                    onClearWallpaper = onClearWallpaper,
                    onExportThemeJson = onExportTheme,
                    onExportWorkspace = onExportWorkspace,
                    onImportWorkspace = { workspaceFilePicker.launch(arrayOf("application/json", "text/*")) },
                    onImportPocoLauncher = onImportPocoLauncher,
                    onImportLauncherDatabase = {
                        launcherDbFilePicker.launch(
                            arrayOf(
                                "application/octet-stream",
                                "application/zip",
                                "application/x-sqlite3",
                                "*/*",
                            ),
                        )
                    },
                    onAddHomePage = onAddPage,
                    onShowSetupWizard = onShowSetupWizard,
                )
            else ->
                HomeScreen(
                    state = state,
                    dockAlpha = dockAlpha,
                    iconCache = iconCache,
                    selectedItemId = selectedItemId,
                    widgetViewFactory = { id -> widgetHostManager.createWidgetView(id) },
                    onAppClick = onLaunchApp,
                    onFolderClick = onFolderClick,
                    onDockClick = onLaunchApp,
                    onSwipeUp = onSwipeUp,
                    onSwipeDown = onSwipeDown,
                    onDoubleTap = onDoubleTap,
                    onPageChanged = onPageChanged,
                    onToggleEditMode = onToggleEditMode,
                    onOpenSettings = onOpenSettings,
                    onSelectItem = onSelectItem,
                    onDropAtCell = onDropAtCell,
                    onExitEditMode = onExitEditMode,
                    onAddWidget = onAddWidget,
                    onRemoveSelected = onRemoveSelected,
                    onCustomizeSelectedIcon = {
                        pickIconImage.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    },
                    canCustomizeSelectedIcon = canCustomizeSelectedIcon,
                )
        }

        if (!state.showOnboarding && !state.isSettingsOpen && !state.isEditMode) {
            FloatingActionButton(
                onClick = onOpenSettings,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 16.dp),
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }

        AppDrawerSheet(
            visible = state.isDrawerOpen,
            apps = state.drawerApps,
            sections = getDrawerSections(state.drawerApps),
            searchQuery = state.searchQuery,
            iconCache = iconCache,
            onSearchQueryChange = onSearchQuery,
            onAppClick = onLaunchApp,
            onDismiss = onDrawerDismiss,
        )

        FolderSheet(
            folder = state.activeFolder,
            gridSpec = state.preferences.gridSpec,
            iconShape = state.preferences.iconShape,
            iconCache = iconCache,
            allAppTitles = state.allApps.associate { it.key.componentKey to it.title },
            onAppClick = onLaunchApp,
            onDismiss = onCloseFolder,
        )
    }
}
