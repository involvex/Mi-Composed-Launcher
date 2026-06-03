package com.micomposed.launcher.data.workspace.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workspace_pages")
data class PageEntity(
    @PrimaryKey val pageIndex: Int,
)

@Entity(
    tableName = "workspace_items",
    indices = [Index("pageIndex"), Index("folderId")],
)
data class WorkspaceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

@Entity(
    tableName = "folder_apps",
    indices = [Index("folderId")],
    primaryKeys = ["folderId", "packageName", "activityClassName"],
)
data class FolderAppEntity(
    val folderId: Long,
    val packageName: String,
    val activityClassName: String,
    val sortOrder: Int,
)
