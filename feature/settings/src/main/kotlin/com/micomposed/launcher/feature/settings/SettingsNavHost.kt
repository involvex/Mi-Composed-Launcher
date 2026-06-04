package com.micomposed.launcher.feature.settings

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.GestureMap
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.LauncherPreferences
import com.micomposed.launcher.data.icons.IconPackInfo

data class SettingsHostCallbacks(
    val onCloseSettings: () -> Unit,
    val onShowSetupWizard: () -> Unit,
    val onGridColumnsChange: (Int) -> Unit,
    val onGridRowsChange: (Int) -> Unit,
    val onIconSizeChange: (Int) -> Unit,
    val onShowLabelsChange: (Boolean) -> Unit,
    val onLockHomeLayoutChange: (Boolean) -> Unit,
    val onFillUninstalledCellsChange: (Boolean) -> Unit,
    val onSwipeDownActionChange: (GestureAction) -> Unit,
    val onGestureMapChange: (GestureMap) -> Unit,
    val onIconShapeChange: (IconShape) -> Unit,
    val onDynamicColorChange: (Boolean) -> Unit,
    val onIconPackSelected: (String?) -> Unit,
    val onImportThemeJson: () -> Unit,
    val onImportThemeZip: () -> Unit,
    val onPickWallpaper: () -> Unit,
    val onClearWallpaper: () -> Unit,
    val onExportThemeJson: () -> Unit,
    val onExportWorkspace: () -> Unit,
    val onImportWorkspace: () -> Unit,
    val onImportPocoLauncher: () -> Unit,
    val onImportLauncherDatabase: () -> Unit,
    val onAddHomePage: () -> Unit,
    val onOpenSystemNavigation: () -> Unit,
)

@Composable
fun SettingsNavHost(
    preferences: LauncherPreferences,
    iconPacks: List<IconPackInfo>,
    pocoXmlExportAvailable: Boolean,
    systemUsesGestures: Boolean?,
    callbacks: SettingsHostCallbacks,
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = SettingsRoutes.ROOT,
    ) {
        composable(SettingsRoutes.ROOT) {
            LauncherSettingsRootScreen(
                onBack = callbacks.onCloseSettings,
                onNavigateHomeScreen = { navController.navigate(SettingsRoutes.HOME_SCREEN) },
                onNavigateSystemNavigation = { navController.navigate(SettingsRoutes.SYSTEM_NAVIGATION) },
                onNavigateAppearance = { navController.navigate(SettingsRoutes.APPEARANCE) },
                onNavigateLayoutImport = { navController.navigate(SettingsRoutes.LAYOUT_IMPORT) },
                onShowSetupWizard = callbacks.onShowSetupWizard,
            )
        }
        composable(SettingsRoutes.HOME_SCREEN) {
            HomeScreenSettingsScreen(
                preferences = preferences,
                onBack = { navController.popBackStack() },
                onGridColumnsChange = callbacks.onGridColumnsChange,
                onGridRowsChange = callbacks.onGridRowsChange,
                onShowLabelsChange = callbacks.onShowLabelsChange,
                onLockHomeLayoutChange = callbacks.onLockHomeLayoutChange,
                onFillUninstalledCellsChange = callbacks.onFillUninstalledCellsChange,
                onSwipeDownActionChange = callbacks.onSwipeDownActionChange,
                onAddHomePage = callbacks.onAddHomePage,
            )
        }
        composable(SettingsRoutes.SYSTEM_NAVIGATION) {
            SystemNavigationSettingsScreen(
                preferences = preferences,
                systemUsesGestures = systemUsesGestures,
                onBack = { navController.popBackStack() },
                onOpenSystemNavigation = callbacks.onOpenSystemNavigation,
                onGestureMapChange = callbacks.onGestureMapChange,
            )
        }
        composable(SettingsRoutes.APPEARANCE) {
            AppearanceSettingsScreen(
                preferences = preferences,
                iconPacks = iconPacks,
                onBack = { navController.popBackStack() },
                onGridColumnsChange = callbacks.onGridColumnsChange,
                onIconSizeChange = callbacks.onIconSizeChange,
                onIconShapeChange = callbacks.onIconShapeChange,
                onDynamicColorChange = callbacks.onDynamicColorChange,
                onIconPackSelected = callbacks.onIconPackSelected,
                onImportThemeJson = callbacks.onImportThemeJson,
                onImportThemeZip = callbacks.onImportThemeZip,
                onPickWallpaper = callbacks.onPickWallpaper,
                onClearWallpaper = callbacks.onClearWallpaper,
                onExportThemeJson = callbacks.onExportThemeJson,
            )
        }
        composable(SettingsRoutes.LAYOUT_IMPORT) {
            LayoutImportSettingsScreen(
                pocoXmlExportAvailable = pocoXmlExportAvailable,
                onBack = { navController.popBackStack() },
                onImportLauncherBackup = callbacks.onImportLauncherDatabase,
                onImportPocoLauncher = callbacks.onImportPocoLauncher,
                onExportWorkspace = callbacks.onExportWorkspace,
                onImportWorkspace = callbacks.onImportWorkspace,
            )
        }
    }
}
