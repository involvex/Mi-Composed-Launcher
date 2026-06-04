package com.micomposed.launcher.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceActionsSheet(
    visible: Boolean,
    pageCount: Int,
    currentPageIndex: Int,
    isDefaultLauncher: Boolean,
    onDismiss: () -> Unit,
    onCustomize: () -> Unit,
    onAddHomeScreen: () -> Unit,
    onRemoveHomeScreen: () -> Unit,
    onAddWidget: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(modifier = Modifier.padding(bottom = 32.dp)) {
            Text(
                "Home screen",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            WorkspaceActionRow("Customize home screen", onCustomize)
            WorkspaceActionRow("Add home screen", onAddHomeScreen)
            if (pageCount > 1) {
                WorkspaceActionRow(
                    "Remove this home screen (page ${currentPageIndex + 1})",
                    onRemoveHomeScreen,
                )
            }
            WorkspaceActionRow("Add widget", onAddWidget)
            WorkspaceActionRow("Settings", onOpenSettings)
            if (!isDefaultLauncher) {
                WorkspaceActionRow("Set as default launcher", onSetDefaultLauncher)
            }
        }
    }
}

@Composable
private fun WorkspaceActionRow(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 14.dp),
    )
}
