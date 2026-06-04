package com.micomposed.launcher.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.GestureMap
import com.micomposed.launcher.core.model.LauncherPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemNavigationSettingsScreen(
    preferences: LauncherPreferences,
    systemUsesGestures: Boolean?,
    onBack: () -> Unit,
    onOpenSystemNavigation: () -> Unit,
    onGestureMapChange: (GestureMap) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("System navigation") },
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
                "Gestures and navigation buttons are controlled by Android. Tap a card to open your phone’s system settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NavigationModeCard(
                    title = "Gestures",
                    selected = systemUsesGestures == true,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSystemNavigation,
                )
                NavigationModeCard(
                    title = "Buttons",
                    selected = systemUsesGestures == false,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSystemNavigation,
                )
            }
            SettingsSection(title = "Launcher gestures") {
                LauncherGesturePicker(
                    title = "Swipe up",
                    selected = preferences.gestureMap.swipeUp,
                    options = listOf(GestureAction.AppDrawer, GestureAction.None),
                    onSelected = { action ->
                        onGestureMapChange(preferences.gestureMap.copy(swipeUp = action))
                    },
                )
                LauncherGesturePicker(
                    title = "Swipe down",
                    selected = preferences.gestureMap.swipeDown,
                    options =
                        listOf(
                            GestureAction.OpenSettings,
                            GestureAction.AppDrawer,
                            GestureAction.NotificationShade,
                            GestureAction.None,
                        ),
                    onSelected = { action ->
                        onGestureMapChange(preferences.gestureMap.copy(swipeDown = action))
                    },
                )
                LauncherGesturePicker(
                    title = "Double tap",
                    selected = preferences.gestureMap.doubleTap,
                    options =
                        listOf(
                            GestureAction.None,
                            GestureAction.LockHomeLayout,
                            GestureAction.OpenSettings,
                        ),
                    onSelected = { action ->
                        onGestureMapChange(preferences.gestureMap.copy(doubleTap = action))
                    },
                )
            }
        }
    }
}

@Composable
private fun NavigationModeCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val border =
        if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    Surface(
        modifier =
            modifier
                .height(120.dp)
                .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = border,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {}
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun LauncherGesturePicker(
    title: String,
    selected: GestureAction,
    options: List<GestureAction>,
    onSelected: (GestureAction) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            options.forEach { action ->
                Surface(
                    onClick = { onSelected(action) },
                    shape = RoundedCornerShape(20.dp),
                    color =
                        if (action == selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                ) {
                    Text(
                        text = action.name.replace('_', ' '),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
