package com.micomposed.launcher.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun LauncherSettingsRootScreen(
    onBack: () -> Unit,
    onNavigateHomeScreen: () -> Unit,
    onNavigateSystemNavigation: () -> Unit,
    onNavigateAppearance: () -> Unit,
    onNavigateLayoutImport: () -> Unit,
    onShowSetupWizard: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
                "Mi-Composed Launcher",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            SettingsSection(title = "Home") {
                SettingsNavRow(
                    title = "Home screen",
                    subtitle = "Grid, labels, gestures, pages",
                    onClick = onNavigateHomeScreen,
                )
                SettingsNavRow(
                    title = "System navigation",
                    subtitle = "Gestures or buttons on your phone",
                    onClick = onNavigateSystemNavigation,
                )
            }
            SettingsSection(title = "Look & layout") {
                SettingsNavRow(
                    title = "Appearance",
                    subtitle = "Icons, themes, wallpaper",
                    onClick = onNavigateAppearance,
                )
                SettingsNavRow(
                    title = "Layout & backup",
                    subtitle = "Import from POCO/MIUI or export JSON",
                    onClick = onNavigateLayoutImport,
                )
            }
            SettingsSection(title = "Setup") {
                SettingsNavRow(
                    title = "Run setup wizard again",
                    subtitle = "Default launcher and onboarding",
                    onClick = onShowSetupWizard,
                )
            }
        }
    }
}
