package com.micomposed.launcher

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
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
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.data.icons.IconResolver
import com.micomposed.launcher.data.theme.ThemeEngine
import com.micomposed.launcher.domain.launcher.LauncherViewModel
import com.micomposed.launcher.feature.drawer.AppDrawerSheet
import com.micomposed.launcher.feature.folder.FolderSheet
import com.micomposed.launcher.feature.home.HomeScreen
import com.micomposed.launcher.feature.onboarding.OnboardingScreen
import com.micomposed.launcher.feature.settings.AppearanceSettingsScreen
import com.micomposed.launcher.util.DefaultLauncherHelper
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
                        onCheckDefaultLauncher = {
                            DefaultLauncherHelper.isDefaultLauncher(this).also {
                                viewModel.setDefaultLauncherStatus(it)
                            }
                        },
                        onCompleteOnboarding = { viewModel.completeOnboarding() },
                        onLaunchApp = viewModel::launchApp,
                        onSwipeUp = { viewModel.setDrawerOpen(true) },
                        onDrawerDismiss = { viewModel.setDrawerOpen(false) },
                        onSearchQuery = viewModel::setSearchQuery,
                        onPageChanged = viewModel::setCurrentPage,
                        onEnterEditMode = { viewModel.setEditMode(true) },
                        onOpenFolder = { viewModel.openFolder(it) },
                        onCloseFolder = viewModel::closeFolder,
                        onOpenSettings = { viewModel.setSettingsOpen(true) },
                        onCloseSettings = { viewModel.setSettingsOpen(false) },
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
                        onImportTheme = { importThemeFromAssets() },
                        onAddWidget = { addWidgetToHome(viewModel) },
                        onExitEditMode = { viewModel.setEditMode(false) },
                        onAddPage = { viewModel.addWorkspacePage() },
                        getDrawerSections = { viewModel.getDrawerSections(it) },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        DefaultLauncherHelper.isDefaultLauncher(this)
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
            -> widgetHostManager.onBindResult(resultCode, data)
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
            viewModel.addWidgetToWorkspace(
                pageIndex = 0,
                cellX = 0,
                cellY = 2,
                spanX = info.minWidth,
                spanY = info.minHeight,
                appWidgetId = widgetId,
                providerPackage = info.provider.packageName,
                providerClass = info.provider.className,
            )
        }
    }
}

@Composable
private fun LauncherRoot(
    state: com.micomposed.launcher.core.model.LauncherUiState,
    dockAlpha: Float,
    iconResolver: IconResolver,
    onSetDefaultLauncher: () -> Unit,
    onCheckDefaultLauncher: () -> Boolean,
    onCompleteOnboarding: () -> Unit,
    onLaunchApp: (AppKey) -> Unit,
    onSwipeUp: () -> Unit,
    onDrawerDismiss: () -> Unit,
    onSearchQuery: (String) -> Unit,
    onPageChanged: (Int) -> Unit,
    onEnterEditMode: () -> Unit,
    onOpenFolder: (Long) -> Unit,
    onCloseFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconSizeChange: (Int) -> Unit,
    onIconShapeChange: (com.micomposed.launcher.core.model.IconShape) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onIconPackSelected: (String?) -> Unit,
    onImportTheme: () -> Unit,
    onAddWidget: () -> Unit,
    onExitEditMode: () -> Unit,
    onAddPage: () -> Unit,
    getDrawerSections: (List<com.micomposed.launcher.core.model.LauncherAppInfo>) -> Map<Char, List<com.micomposed.launcher.core.model.LauncherAppInfo>>,
) {
    val iconCache = remember { mutableStateMapOf<String, Drawable?>() }

    LaunchedEffect(state.allApps, state.preferences.activeIconPackPackage) {
        state.allApps.forEach { app ->
            if (!iconCache.containsKey(app.key.componentKey)) {
                iconCache[app.key.componentKey] = iconResolver.resolveIcon(app.key)
            }
        }
    }

    LaunchedEffect(Unit) {
        onCheckDefaultLauncher()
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
                OnboardingScreen(
                    onSetDefaultLauncher = onSetDefaultLauncher,
                    onContinue = onCompleteOnboarding,
                    isDefaultLauncher = state.isDefaultLauncher,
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
                    onImportThemeJson = onImportTheme,
                    onExportThemeJson = {},
                    onAddHomePage = onAddPage,
                )
            else ->
                HomeScreen(
                    state = state,
                    dockAlpha = dockAlpha,
                    resolveIcon = { iconResolver.resolveIcon(it) },
                    iconCache = iconCache,
                    onAppClick = onLaunchApp,
                    onAppLongClick = { item ->
                        when (item) {
                            is WorkspaceItem.FolderItem -> onOpenFolder(item.folderId)
                            else -> onEnterEditMode()
                        }
                    },
                    onDockClick = onLaunchApp,
                    onSwipeUp = onSwipeUp,
                    onPageChanged = onPageChanged,
                    onEnterEditMode = onEnterEditMode,
                )
        }

        if (!state.showOnboarding && !state.isSettingsOpen) {
            FloatingActionButton(
                onClick = onOpenSettings,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 16.dp),
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
            if (state.isEditMode) {
                FloatingActionButton(
                    onClick = onExitEditMode,
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 120.dp, end = 16.dp),
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Done editing")
                }
                FloatingActionButton(
                    onClick = onAddPage,
                    modifier =
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 120.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add home page")
                }
                FloatingActionButton(
                    onClick = onAddWidget,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 120.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add widget")
                }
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
