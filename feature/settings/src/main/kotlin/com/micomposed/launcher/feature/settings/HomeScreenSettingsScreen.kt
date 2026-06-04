package com.micomposed.launcher.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.LauncherPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenSettingsScreen(
    preferences: LauncherPreferences,
    onBack: () -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onGridRowsChange: (Int) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onLockHomeLayoutChange: (Boolean) -> Unit,
    onFillUninstalledCellsChange: (Boolean) -> Unit,
    onSwipeDownActionChange: (GestureAction) -> Unit,
    onAddHomePage: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home screen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
        ) {
            SettingsSection(title = "Home screen layout") {
                Text(
                    "Grid: ${preferences.gridSpec.columns} × ${preferences.gridSpec.rows}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Text("Columns", modifier = Modifier.padding(horizontal = 16.dp))
                Slider(
                    value = preferences.gridSpec.columns.toFloat(),
                    onValueChange = { onGridColumnsChange(it.toInt().coerceIn(2, 6)) },
                    valueRange = 2f..6f,
                    steps = 3,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Text("Rows", modifier = Modifier.padding(horizontal = 16.dp))
                Slider(
                    value = preferences.gridSpec.rows.toFloat(),
                    onValueChange = { onGridRowsChange(it.toInt().coerceIn(4, 10)) },
                    valueRange = 4f..10f,
                    steps = 5,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                SettingsSwitchRow(
                    title = "Show icon labels",
                    checked = preferences.gridSpec.showLabels,
                    onCheckedChange = onShowLabelsChange,
                )
                SettingsSwitchRow(
                    title = "Lock home screen layout",
                    subtitle = "Prevents moving icons until unlocked",
                    checked = preferences.lockHomeLayout,
                    onCheckedChange = onLockHomeLayoutChange,
                )
                SettingsSwitchRow(
                    title = "Fill cells of uninstalled apps",
                    subtitle = "Coming soon — preference is saved for a future release",
                    checked = preferences.fillUninstalledCells,
                    onCheckedChange = onFillUninstalledCellsChange,
                )
            }
            SettingsSection(title = "Actions") {
                GestureActionPickerRow(
                    title = "Swipe down on home screen",
                    selected = preferences.gestureMap.swipeDown,
                    options =
                        listOf(
                            GestureAction.OpenSettings,
                            GestureAction.AppDrawer,
                            GestureAction.NotificationShade,
                            GestureAction.None,
                        ),
                    onSelected = onSwipeDownActionChange,
                )
                Button(
                    onClick = onAddHomePage,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text("Add home screen page")
                }
            }
        }
    }
}

@Composable
private fun GestureActionPickerRow(
    title: String,
    selected: GestureAction,
    options: List<GestureAction>,
    onSelected: (GestureAction) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        options.forEach { action ->
            Button(
                onClick = { onSelected(action) },
                modifier = Modifier.padding(top = 4.dp),
                enabled = selected != action,
            ) {
                Text(action.name.replace('_', ' '))
            }
        }
    }
}
