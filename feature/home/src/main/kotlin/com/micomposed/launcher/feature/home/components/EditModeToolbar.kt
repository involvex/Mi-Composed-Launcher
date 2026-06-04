package com.micomposed.launcher.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditModeToolbar(
    hasSelection: Boolean,
    canCustomizeIcon: Boolean,
    canClearIconOverride: Boolean,
    onOpenSettings: () -> Unit,
    onDone: () -> Unit,
    onAddWidget: () -> Unit,
    onRemove: () -> Unit,
    onCustomizeIcon: () -> Unit,
    onClearIconOverride: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = 4.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = onOpenSettings,
                    label = { Text("Settings") },
                    leadingIcon = {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    },
                )
                if (hasSelection) {
                    if (canCustomizeIcon) {
                        AssistChip(
                            onClick = onCustomizeIcon,
                            label = { Text("Icon") },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            },
                        )
                        if (canClearIconOverride) {
                            AssistChip(
                                onClick = onClearIconOverride,
                                label = { Text("Reset") },
                            )
                        }
                    }
                    AssistChip(
                        onClick = onRemove,
                        label = { Text("Remove") },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = onAddWidget,
                    label = { Text("Widget") },
                    leadingIcon = {
                        Icon(Icons.Default.Add, contentDescription = null)
                    },
                )
                FilterChip(
                    selected = true,
                    onClick = onDone,
                    label = { Text("Done") },
                    leadingIcon = {
                        Icon(Icons.Default.Check, contentDescription = null)
                    },
                )
            }
        }
    }
}
