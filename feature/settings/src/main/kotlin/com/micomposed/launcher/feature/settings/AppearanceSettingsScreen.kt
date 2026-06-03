package com.micomposed.launcher.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.micomposed.launcher.core.model.GridSpec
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
    onExportWorkspace: () -> Unit = {},
    onImportWorkspace: () -> Unit = {},
    onImportPocoLauncher: () -> Unit = {},
    onImportLauncherDatabase: () -> Unit = {},
    onAddHomePage: () -> Unit = {},
    onShowSetupWizard: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Appearance") })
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
            Text("Launcher", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onShowSetupWizard, modifier = Modifier.padding(bottom = 12.dp)) {
                Text("Run setup wizard again")
            }

            Text("Customization hub", style = MaterialTheme.typography.titleMedium)
            Text(
                "Grid, icons, labels, themes — no ads, no promotional rows.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Button(onClick = onAddHomePage, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("Add home screen page")
            }

            Text("Grid columns: ${preferences.gridSpec.columns}")
            Slider(
                value = preferences.gridSpec.columns.toFloat(),
                onValueChange = { onGridColumnsChange(it.toInt().coerceIn(2, 6)) },
                valueRange = 2f..6f,
                steps = 3,
            )

            Text("Icon size: ${preferences.gridSpec.iconSizeDp}dp")
            Slider(
                value = preferences.gridSpec.iconSizeDp.toFloat(),
                onValueChange = { onIconSizeChange(it.toInt().coerceIn(48, 96)) },
                valueRange = 48f..96f,
            )

            Text("Icon shape", modifier = Modifier.padding(top = 8.dp))
            IconShape.entries.forEach { shape ->
                Button(
                    onClick = { onIconShapeChange(shape) },
                    modifier = Modifier.padding(top = 4.dp),
                    enabled = preferences.iconShape != shape,
                ) {
                    Text(shape.name)
                }
            }

            Text("Dynamic color (Monet)", modifier = Modifier.padding(top = 16.dp))
            Switch(
                checked = preferences.useDynamicColor,
                onCheckedChange = onDynamicColorChange,
            )

            Text("Icon packs", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Button(onClick = { onIconPackSelected(null) }) {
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

            Text("Wallpaper", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Button(onClick = onPickWallpaper) {
                Text("Choose wallpaper (photo picker)")
            }
            Button(onClick = onClearWallpaper, modifier = Modifier.padding(top = 8.dp)) {
                Text("Clear wallpaper")
            }
            Text(
                "Uses the system photo picker on Android 13+ — no broad storage permission.",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Text("Theme import/export", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Button(onClick = onImportThemeJson) {
                Text("Import theme.json from file")
            }
            Button(onClick = onImportThemeZip, modifier = Modifier.padding(top = 8.dp)) {
                Text("Import theme pack (.zip)")
            }
            Text(
                "Zip should contain theme.json and optional wallpaper.png. " +
                    "Sample: assets/themes/default_dark.json",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = onExportThemeJson, modifier = Modifier.padding(top = 8.dp)) {
                Text("Export current theme")
            }

            Text("Home layout", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Text(
                "Import your POCO/MIUI home screen so you do not have to arrange apps again.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = onImportPocoLauncher) {
                Text("Import from POCO / MIUI launcher")
            }
            Text(
                "Works only when POCO/MIUI is the default home app (not Mi-Composed). Many devices block XML export; " +
                    "then use the database import below.",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Button(onClick = onImportLauncherDatabase) {
                Text("Import launcher database (.db / backup zip)")
            }
            Text(
                "Pick launcher.db from a MIUI local backup (MIUI/backup/AllBackup), a Lawnchair/Nova backup zip, " +
                    "or /data/data/.../databases/launcher.db copied with root.",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = onExportWorkspace) {
                Text("Export Mi-Composed layout to clipboard")
            }
            Button(onClick = onImportWorkspace, modifier = Modifier.padding(top = 8.dp)) {
                Text("Import Mi-Composed layout JSON")
            }

            Text(
                "What we do not do",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text("· No ads in drawer or home\n· No news/minus-one feed\n· No analytics in base build\n· No network unless you enable backup later")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppearanceSettingsScreenPreview() {
    MaterialTheme {
        AppearanceSettingsScreen(
            preferences = LauncherPreferences(),
            iconPacks = listOf(
                IconPackInfo("com.example.icons1", "Example Icon Pack 1"),
                IconPackInfo("com.example.icons2", "Example Icon Pack 2"),
            ),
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
