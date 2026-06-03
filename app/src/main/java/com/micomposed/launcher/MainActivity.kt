package com.micomposed.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Brush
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
import com.micomposed.launcher.feature.onboarding.LauncherSetupScreen
import com.micomposed.launcher.feature.settings.AppearanceSettingsScreen
import com.micomposed.launcher.core.model.LayoutImportResult
import com.micomposed.launcher.util.DefaultLauncherHelper
import com.micomposed.launcher.util.ExternalLauncherLayoutReader
import com.micomposed.launcher.util.LauncherDbArchiveExtractor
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
                        iconResolver = iconResolver,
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
                        onMoveItemToCell = viewModel::moveSelectedItemToCell,
                        onDragItemToCell = { itemId, col, row ->
                            viewModel.dragItemToCell(itemId, col, row)
                        },
                        onRemoveSelected = viewModel::removeSelectedItem,
                        selectedItemId = viewModel.selectedItemId,
                        onImportThemeFile = { uri -> importThemeFromUri(uri) },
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

    private fun importThemeFromUri(uri: Uri) {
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
        val xml = ExternalLauncherLayoutReader.exportLayoutXml(this)
        if (xml == null) {
            Toast.makeText(
                this,
                "Could not read POCO/MIUI layout. Set POCO as default home and try again, or import launcher.db.",
                Toast.LENGTH_LONG,
            ).show()
            return
        }
        viewModel.importLayoutFromXml(xml) { result ->
            showLayoutImportToast(result)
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
    iconResolver: IconResolver,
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
    onExportTheme: () -> Unit,
    onExportWorkspace: () -> Unit,
    onImportWorkspace: (Uri) -> Unit,
    onImportPocoLauncher: () -> Unit,
    onImportLauncherDatabase: (Uri) -> Unit,
    onAddWidget: () -> Unit,
    onExitEditMode: () -> Unit,
    onAddPage: () -> Unit,
    onSelectItem: (Long) -> Unit,
    onMoveItemToCell: (Int, Int) -> Unit,
    onDragItemToCell: (Long, Int, Int) -> Unit,
    onRemoveSelected: () -> Unit,
    getDrawerSections: (List<com.micomposed.launcher.core.model.LauncherAppInfo>) -> Map<Char, List<com.micomposed.launcher.core.model.LauncherAppInfo>>,
) {
    val themeFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportThemeFile(uri)
        }
    val workspaceFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportWorkspace(uri)
        }
    val launcherDbFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportLauncherDatabase(uri)
        }
    val iconCache = remember { mutableStateMapOf<String, Drawable?>() }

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

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.background,
                            ),
                    ),
                ),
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
                        themeFilePicker.launch(arrayOf("application/json", "text/*"))
                    },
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
                    onMoveItemToCell = onMoveItemToCell,
                    onDragItemToCell = onDragItemToCell,
                    onExitEditMode = onExitEditMode,
                    onAddWidget = onAddWidget,
                    onRemoveSelected = onRemoveSelected,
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
