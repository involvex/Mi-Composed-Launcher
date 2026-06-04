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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutImportSettingsScreen(
    pocoXmlExportAvailable: Boolean,
    onBack: () -> Unit,
    onImportLauncherBackup: () -> Unit,
    onImportPocoLauncher: () -> Unit,
    onExportWorkspace: () -> Unit,
    onImportWorkspace: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Layout & backup") },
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
            SettingsSection(title = "Import from POCO / MIUI") {
                Text(
                    "Recommended: MIUI local backup contains your home layout inside a .bak file (not a standalone .db).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Button(
                    onClick = onImportLauncherBackup,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Import launcher backup (.bak / .db / .zip)")
                }
                Text(
                    "Path: Internal storage/MIUI/backup/AllBackup/Systemlauncher(com.miui.home).bak",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
                Button(
                    onClick = onImportPocoLauncher,
                    enabled = pocoXmlExportAvailable,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Try XML export from POCO")
                }
                Text(
                    if (pocoXmlExportAvailable) {
                        "Only when POCO/MIUI exposes a layout export provider on your device."
                    } else {
                        "Not available on this device (no export provider). Use the .bak import above."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
            SettingsSection(title = "Mi-Composed layout") {
                Button(
                    onClick = onExportWorkspace,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Export layout to clipboard")
                }
                Button(
                    onClick = onImportWorkspace,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text("Import layout JSON")
                }
            }
        }
    }
}
