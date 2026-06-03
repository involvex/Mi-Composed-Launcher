package com.micomposed.launcher.data.workspace

import com.micomposed.launcher.core.model.BackupItem
import com.micomposed.launcher.core.model.BackupPage
import com.micomposed.launcher.core.model.WorkspaceBackupV1
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceBackupJsonTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun encodesAndDecodesBackup() {
        val backup =
            WorkspaceBackupV1(
                pages = listOf(BackupPage(0)),
                items =
                    listOf(
                        BackupItem(
                            pageIndex = 0,
                            cellX = 0,
                            cellY = 0,
                            itemType = "app",
                            packageName = "com.test",
                            activityClassName = ".Main",
                        ),
                    ),
            )
        val text = json.encodeToString(backup)
        val decoded = json.decodeFromString<WorkspaceBackupV1>(text)
        assertTrue(decoded.items.isNotEmpty())
    }
}
