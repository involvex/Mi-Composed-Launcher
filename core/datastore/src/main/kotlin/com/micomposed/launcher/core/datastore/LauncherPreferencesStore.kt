package com.micomposed.launcher.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.micomposed.launcher.core.model.DockBehavior
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.GestureMap
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.LauncherPreferences
import com.micomposed.launcher.core.model.ScrollEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "launcher_preferences",
)

class LauncherPreferencesStore(
    private val context: Context,
) {
    val preferences: Flow<LauncherPreferences> =
        context.launcherDataStore.data.map { prefs ->
            LauncherPreferences(
                gridSpec =
                    GridSpec(
                        columns = prefs[KEY_GRID_COLUMNS] ?: 4,
                        rows = prefs[KEY_GRID_ROWS] ?: 6,
                        iconSizeDp = prefs[KEY_ICON_SIZE] ?: 56,
                        horizontalSpacingDp = prefs[KEY_H_SPACING] ?: 8,
                        verticalSpacingDp = prefs[KEY_V_SPACING] ?: 8,
                        showLabels = prefs[KEY_SHOW_LABELS] ?: true,
                    ),
                iconShape = IconShape.entries.getOrElse(prefs[KEY_ICON_SHAPE] ?: 2) { IconShape.Squircle },
                dockBehavior = DockBehavior.entries.getOrElse(prefs[KEY_DOCK_BEHAVIOR] ?: 0) { DockBehavior.Persistent },
                scrollEffect = ScrollEffect.entries.getOrElse(prefs[KEY_SCROLL_EFFECT] ?: 1) { ScrollEffect.Parallax },
                gestureMap =
                    GestureMap(
                        swipeUp = gestureFromOrdinal(prefs[KEY_GESTURE_SWIPE_UP] ?: 1),
                        swipeDown =
                            gestureFromOrdinal(
                                prefs[KEY_GESTURE_SWIPE_DOWN]
                                    ?: GestureAction.OpenSettings.ordinal,
                            ),
                        doubleTap = gestureFromOrdinal(prefs[KEY_GESTURE_DOUBLE_TAP] ?: 0),
                    ),
                useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: true,
                activeThemeId = prefs[KEY_ACTIVE_THEME],
                activeIconPackPackage = prefs[KEY_ICON_PACK],
                wallpaperUri = prefs[KEY_WALLPAPER_URI],
                lockHomeLayout = prefs[KEY_LOCK_HOME_LAYOUT] ?: false,
                fillUninstalledCells = prefs[KEY_FILL_UNINSTALLED_CELLS] ?: false,
            )
        }

    suspend fun updateGridSpec(gridSpec: GridSpec) {
        context.launcherDataStore.edit { prefs ->
            prefs[KEY_GRID_COLUMNS] = gridSpec.columns
            prefs[KEY_GRID_ROWS] = gridSpec.rows
            prefs[KEY_ICON_SIZE] = gridSpec.iconSizeDp
            prefs[KEY_H_SPACING] = gridSpec.horizontalSpacingDp
            prefs[KEY_V_SPACING] = gridSpec.verticalSpacingDp
            prefs[KEY_SHOW_LABELS] = gridSpec.showLabels
        }
    }

    suspend fun setIconShape(shape: IconShape) {
        context.launcherDataStore.edit { it[KEY_ICON_SHAPE] = shape.ordinal }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.launcherDataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setActiveThemeId(themeId: String?) {
        context.launcherDataStore.edit {
            if (themeId == null) it.remove(KEY_ACTIVE_THEME) else it[KEY_ACTIVE_THEME] = themeId
        }
    }

    suspend fun setIconPackPackage(packageName: String?) {
        context.launcherDataStore.edit {
            if (packageName == null) it.remove(KEY_ICON_PACK) else it[KEY_ICON_PACK] = packageName
        }
    }

    suspend fun setWallpaperUri(uri: String?) {
        context.launcherDataStore.edit {
            if (uri == null) it.remove(KEY_WALLPAPER_URI) else it[KEY_WALLPAPER_URI] = uri
        }
    }

    suspend fun setOnboardingComplete() {
        context.launcherDataStore.edit { it[KEY_ONBOARDING_DONE] = true }
    }

    suspend fun clearOnboardingComplete() {
        context.launcherDataStore.edit { it.remove(KEY_ONBOARDING_DONE) }
    }

    suspend fun setGestureMap(gestureMap: GestureMap) {
        context.launcherDataStore.edit { prefs ->
            prefs[KEY_GESTURE_SWIPE_UP] = gestureMap.swipeUp.ordinal
            prefs[KEY_GESTURE_SWIPE_DOWN] = gestureMap.swipeDown.ordinal
            prefs[KEY_GESTURE_DOUBLE_TAP] = gestureMap.doubleTap.ordinal
        }
    }

    suspend fun setLockHomeLayout(locked: Boolean) {
        context.launcherDataStore.edit { it[KEY_LOCK_HOME_LAYOUT] = locked }
    }

    suspend fun setFillUninstalledCells(enabled: Boolean) {
        context.launcherDataStore.edit { it[KEY_FILL_UNINSTALLED_CELLS] = enabled }
    }

    val onboardingComplete: Flow<Boolean> =
        context.launcherDataStore.data.map { it[KEY_ONBOARDING_DONE] ?: false }

    private fun gestureFromOrdinal(ordinal: Int): GestureAction =
        GestureAction.entries.getOrElse(ordinal) { GestureAction.None }

    companion object {
        private val KEY_GRID_COLUMNS = intPreferencesKey("grid_columns")
        private val KEY_GRID_ROWS = intPreferencesKey("grid_rows")
        private val KEY_ICON_SIZE = intPreferencesKey("icon_size")
        private val KEY_H_SPACING = intPreferencesKey("h_spacing")
        private val KEY_V_SPACING = intPreferencesKey("v_spacing")
        private val KEY_SHOW_LABELS = booleanPreferencesKey("show_labels")
        private val KEY_ICON_SHAPE = intPreferencesKey("icon_shape")
        private val KEY_DOCK_BEHAVIOR = intPreferencesKey("dock_behavior")
        private val KEY_SCROLL_EFFECT = intPreferencesKey("scroll_effect")
        private val KEY_GESTURE_SWIPE_UP = intPreferencesKey("gesture_swipe_up")
        private val KEY_GESTURE_SWIPE_DOWN = intPreferencesKey("gesture_swipe_down")
        private val KEY_GESTURE_DOUBLE_TAP = intPreferencesKey("gesture_double_tap")
        private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        private val KEY_ACTIVE_THEME = stringPreferencesKey("active_theme")
        private val KEY_ICON_PACK = stringPreferencesKey("icon_pack")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
        private val KEY_LOCK_HOME_LAYOUT = booleanPreferencesKey("lock_home_layout")
        private val KEY_FILL_UNINSTALLED_CELLS = booleanPreferencesKey("fill_uninstalled_cells")
    }
}
