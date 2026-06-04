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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.IconShape
import com.micomposed.launcher.core.model.LauncherPreferences
import com.micomposed.launcher.data.icons.IconPackInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(
    preferences: LauncherPreferences,
    iconPacks: List<IconPackInfo>,
    onBack: () -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconSizeChange: (Int) -> Unit,
    onIconShapeChange: (IconShape) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onIconPackSelected: (String?) -> Unit,
    onImportThemeJson: () -> Unit,
    onImportThemeZip: () -> Unit = {},
    onPickWallpaper: () -> Unit = {},
    onClearWallpaper: () -> Unit = {},
    onExportThemeJson: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appearance") },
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
            Text(
                "Icons, colors, and themes — no ads or promotional rows.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )

            SettingsSection(title = "Icons") {
                Text(
                    "Icon size: ${preferences.gridSpec.iconSizeDp} dp",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Slider(
                    value = preferences.gridSpec.iconSizeDp.toFloat(),
                    onValueChange = { onIconSizeChange(it.toInt().coerceIn(48, 96)) },
                    valueRange = 48f..96f,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("Icon shape", style = MaterialTheme.typography.bodyLarge)
                    IconShape.entries.forEach { shape ->
                        Button(
                            onClick = { onIconShapeChange(shape) },
                            modifier = Modifier.padding(top = 4.dp),
                            enabled = preferences.iconShape != shape,
                        ) {
                            Text(shape.name)
                        }
                    }
                }
                SettingsSwitchRow(
                    title = "Dynamic color (Monet)",
                    checked = preferences.useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("Icon pack", style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = { onIconPackSelected(null) }, modifier = Modifier.padding(top = 4.dp)) {
                        Text("System default")
                    }
                    iconPacks.forEach { pack ->
                        Button(
                            onClick = { onIconPackSelected(pack.packageName) },
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Text(pack.label)
                        }
                    }
                }
            }

            SettingsSection(title = "Wallpaper") {
                Button(
                    onClick = onPickWallpaper,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Choose wallpaper")
                }
                Button(
                    onClick = onClearWallpaper,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Clear wallpaper")
                }
            }

            SettingsSection(title = "Themes") {
                Button(
                    onClick = onImportThemeJson,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Import theme.json")
                }
                Button(
                    onClick = onImportThemeZip,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Import theme pack (.zip)")
                }
                Button(
                    onClick = onExportThemeJson,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Export current theme")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppearanceSettingsScreenPreview() {
    MaterialTheme {
        AppearanceSettingsScreen(
            preferences = LauncherPreferences(),
            iconPacks = emptyList(),
            onBack = {},
            onGridColumnsChange = {},
            onIconSizeChange = {},
            onIconShapeChange = {},
            onDynamicColorChange = {},
            onIconPackSelected = {},
            onImportThemeJson = {},
            onExportThemeJson = {},
        )
    }
}
