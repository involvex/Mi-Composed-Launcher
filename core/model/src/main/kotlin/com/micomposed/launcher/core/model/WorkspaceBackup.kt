package com.micomposed.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
data class WorkspaceBackupV1(
    val version: Int = 1,
    val pages: List<BackupPage> = emptyList(),
    val items: List<BackupItem> = emptyList(),
    val folderApps: List<BackupFolderApp> = emptyList(),
)

@Serializable
data class BackupPage(
    val pageIndex: Int,
)

@Serializable
data class BackupItem(
    val pageIndex: Int,
    val cellX: Int,
    val cellY: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val itemType: String,
    val packageName: String? = null,
    val activityClassName: String? = null,
    val folderId: Long? = null,
    val folderTitle: String? = null,
    val appWidgetId: Int? = null,
    val widgetProviderPackage: String? = null,
    val widgetProviderClass: String? = null,
    val isDock: Boolean = false,
    val dockIndex: Int? = null,
)

@Serializable
data class BackupDockSlot(
    val index: Int,
    val packageName: String? = null,
    val activityClassName: String? = null,
)

@Serializable
data class BackupFolderApp(
    val folderId: Long,
    val packageName: String,
    val activityClassName: String,
    val sortOrder: Int,
)
