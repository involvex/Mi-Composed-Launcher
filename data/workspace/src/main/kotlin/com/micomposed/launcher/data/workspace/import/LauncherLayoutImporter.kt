package com.micomposed.launcher.data.workspace.import

import com.micomposed.launcher.core.model.LayoutImportStats
import com.micomposed.launcher.core.model.WorkspaceBackupV1
import kotlinx.serialization.json.Json

object LauncherLayoutImporter {
    private val json = Json { ignoreUnknownKeys = true }

    fun fromJson(text: String): Pair<WorkspaceBackupV1, LayoutImportStats> {
        val backup = json.decodeFromString<WorkspaceBackupV1>(text.trim())
        return backup to statsForBackup(backup)
    }

    fun fromDatabaseFile(dbPath: String): Pair<WorkspaceBackupV1, LayoutImportStats> =
        LauncherFavoritesDbImporter.importFromDatabaseFile(dbPath)

    fun fromXml(xml: String): Pair<WorkspaceBackupV1, LayoutImportStats> =
        LauncherLayoutXmlImporter.importFromXml(xml)

    fun detectAndImportText(text: String): Pair<WorkspaceBackupV1, LayoutImportStats> {
        val trimmed = text.trim()
        return when {
            trimmed.startsWith("{") || trimmed.startsWith("[") -> fromJson(trimmed)
            trimmed.startsWith("<") -> fromXml(trimmed)
            else -> throw IllegalArgumentException("Unrecognized layout file format")
        }
    }

    private fun statsForBackup(backup: WorkspaceBackupV1): LayoutImportStats =
        LayoutImportStats(
            pageCount = backup.pages.size.coerceAtLeast(1),
            appCount =
                backup.items.count { it.itemType == ITEM_TYPE_APP && !it.isDock } +
                    backup.folderApps.size,
            folderCount = backup.items.count { it.itemType == ITEM_TYPE_FOLDER },
            dockCount = backup.items.count { it.isDock },
            skippedWidgets = 0,
            skippedItems = 0,
        )

    private const val ITEM_TYPE_APP = "app"
    private const val ITEM_TYPE_FOLDER = "folder"
}
