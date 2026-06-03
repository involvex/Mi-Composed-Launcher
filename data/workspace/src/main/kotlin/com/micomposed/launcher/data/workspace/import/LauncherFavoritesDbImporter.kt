package com.micomposed.launcher.data.workspace.import

import android.database.sqlite.SQLiteDatabase
import com.micomposed.launcher.core.model.BackupFolderApp
import com.micomposed.launcher.core.model.BackupItem
import com.micomposed.launcher.core.model.BackupPage
import com.micomposed.launcher.core.model.LayoutImportStats
import com.micomposed.launcher.core.model.WorkspaceBackupV1

/**
 * Reads AOSP/MIUI/POCO/Nova-style `favorites` tables from launcher SQLite databases.
 */
object LauncherFavoritesDbImporter {
    private const val BACKUP_TYPE_APP = "app"
    private const val BACKUP_TYPE_FOLDER = "folder"
    private const val CONTAINER_DESKTOP = -100L
    private const val CONTAINER_HOTSEAT = -101L
    private const val ITEM_TYPE_APPLICATION = 0
    private const val ITEM_TYPE_SHORTCUT = 1
    private const val ITEM_TYPE_FOLDER = 2
    private const val ITEM_TYPE_APPWIDGET = 4
    private const val ITEM_TYPE_DEEP_SHORTCUT = 6

    data class FavoriteRow(
        val id: Long,
        val title: String?,
        val intent: String?,
        val container: Long,
        val screen: Int,
        val cellX: Int,
        val cellY: Int,
        val spanX: Int,
        val spanY: Int,
        val itemType: Int,
        val rank: Int,
    )

    fun importFromDatabaseFile(dbPath: String): Pair<WorkspaceBackupV1, LayoutImportStats> {
        val db =
            SQLiteDatabase.openDatabase(
                dbPath,
                null,
                SQLiteDatabase.OPEN_READONLY,
            )
        try {
            val rows = readFavorites(db)
            return buildBackup(rows)
        } finally {
            db.close()
        }
    }

    fun buildBackup(rows: List<FavoriteRow>): Pair<WorkspaceBackupV1, LayoutImportStats> {
        val folderIds = rows.filter { it.itemType == ITEM_TYPE_FOLDER }.map { it.id }.toSet()
        val items = mutableListOf<BackupItem>()
        val folderApps = mutableListOf<BackupFolderApp>()
        var skippedWidgets = 0
        var skippedItems = 0

        rows.forEach { row ->
            when (row.itemType) {
                ITEM_TYPE_FOLDER -> {
                    if (row.container == CONTAINER_DESKTOP || row.container == CONTAINER_HOTSEAT) {
                        items +=
                            BackupItem(
                                pageIndex = row.screen.coerceAtLeast(0),
                                cellX = row.cellX,
                                cellY = row.cellY,
                                itemType = BACKUP_TYPE_FOLDER,
                                folderId = row.id,
                                folderTitle = row.title?.takeIf { it.isNotBlank() } ?: "Folder",
                            )
                    } else {
                        skippedItems++
                    }
                }
                ITEM_TYPE_APPLICATION, ITEM_TYPE_SHORTCUT, ITEM_TYPE_DEEP_SHORTCUT -> {
                    val component = LauncherIntentParser.parseComponent(row.intent)
                    if (component == null) {
                        skippedItems++
                        return@forEach
                    }
                    val (packageName, className) = component
                    when {
                        row.container == CONTAINER_HOTSEAT -> {
                            items +=
                                BackupItem(
                                    pageIndex = 0,
                                    cellX = row.cellX,
                                    cellY = 0,
                                    itemType = BACKUP_TYPE_APP,
                                    packageName = packageName,
                                    activityClassName = className,
                                    isDock = true,
                                    dockIndex = row.cellX.coerceIn(0, 4),
                                )
                        }
                        row.container == CONTAINER_DESKTOP -> {
                            items +=
                                BackupItem(
                                    pageIndex = row.screen.coerceAtLeast(0),
                                    cellX = row.cellX,
                                    cellY = row.cellY,
                                    spanX = row.spanX.coerceAtLeast(1),
                                    spanY = row.spanY.coerceAtLeast(1),
                                    itemType = BACKUP_TYPE_APP,
                                    packageName = packageName,
                                    activityClassName = className,
                                )
                        }
                        row.container in folderIds -> {
                            folderApps +=
                                BackupFolderApp(
                                    folderId = row.container,
                                    packageName = packageName,
                                    activityClassName = className,
                                    sortOrder = row.rank,
                                )
                        }
                        else -> skippedItems++
                    }
                }
                ITEM_TYPE_APPWIDGET -> {
                    skippedWidgets++
                }
                else -> skippedItems++
            }
        }

        val pageIndices =
            items
                .filter { !it.isDock }
                .map { it.pageIndex }
                .distinct()
                .sorted()
        val pages =
            if (pageIndices.isEmpty()) {
                listOf(BackupPage(0))
            } else {
                pageIndices.map { BackupPage(it) }
            }

        val stats =
            LayoutImportStats(
                pageCount = pages.size,
                appCount =
                    items.count { it.itemType == BACKUP_TYPE_APP && !it.isDock } +
                        folderApps.size,
                folderCount = items.count { it.itemType == BACKUP_TYPE_FOLDER },
                dockCount = items.count { it.isDock },
                skippedWidgets = skippedWidgets,
                skippedItems = skippedItems,
            )
        return WorkspaceBackupV1(pages = pages, items = items, folderApps = folderApps) to stats
    }

    private fun readFavorites(db: SQLiteDatabase): List<FavoriteRow> {
        if (!tableExists(db, "favorites")) {
            throw IllegalArgumentException("No favorites table found in launcher database")
        }
        val columns = db.rawQuery("PRAGMA table_info(favorites)", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.getString(1))
                }
            }
        }.map { it.lowercase() }.toSet()

        fun col(name: String, fallback: String? = null): String =
            when {
                name.lowercase() in columns -> name
                fallback != null && fallback.lowercase() in columns -> fallback
                else -> name
            }

        val idCol = col("_id")
        val titleCol = if ("title" in columns) "title" else null
        val intentCol = col("intent")
        val containerCol = col("container")
        val screenCol = col("screen", "screenRank")
        val cellXCol = col("cellX", "cellx")
        val cellYCol = col("cellY", "celly")
        val spanXCol = if ("spanX" in columns || "spanx" in columns) col("spanX", "spanx") else null
        val spanYCol = if ("spanY" in columns || "spany" in columns) col("spanY", "spany") else null
        val itemTypeCol = col("itemType", "itemtype")
        val rankCol = if ("rank" in columns) "rank" else null

        val select =
            buildString {
                append("SELECT $idCol")
                append(if (titleCol != null) ", $titleCol" else ", NULL")
                append(", $intentCol, $containerCol, $screenCol, $cellXCol, $cellYCol")
                append(if (spanXCol != null) ", $spanXCol" else ", 1")
                append(if (spanYCol != null) ", $spanYCol" else ", 1")
                append(", $itemTypeCol")
                append(if (rankCol != null) ", $rankCol" else ", 0")
                append(" FROM favorites")
            }

        return db.rawQuery(select, null).use { cursor ->
            val rows = mutableListOf<FavoriteRow>()
            while (cursor.moveToNext()) {
                var index = 0
                val id = cursor.getLong(index++)
                val title = cursor.getString(index++)
                val intent = cursor.getString(index++)
                val container = cursor.getLong(index++)
                val screen = cursor.getInt(index++)
                val cellX = cursor.getInt(index++)
                val cellY = cursor.getInt(index++)
                val spanX = cursor.getInt(index++)
                val spanY = cursor.getInt(index++)
                val itemType = cursor.getInt(index++)
                val rank = cursor.getInt(index)
                rows +=
                    FavoriteRow(
                        id = id,
                        title = title,
                        intent = intent,
                        container = container,
                        screen = screen,
                        cellX = cellX,
                        cellY = cellY,
                        spanX = spanX,
                        spanY = spanY,
                        itemType = itemType,
                        rank = rank,
                    )
            }
            rows
        }
    }

    private fun tableExists(
        db: SQLiteDatabase,
        table: String,
    ): Boolean =
        db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(table),
        ).use { it.moveToFirst() }
}
