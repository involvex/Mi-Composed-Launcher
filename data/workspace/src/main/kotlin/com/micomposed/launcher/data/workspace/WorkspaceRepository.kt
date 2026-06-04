package com.micomposed.launcher.data.workspace

import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.BackupFolderApp
import com.micomposed.launcher.core.model.BackupItem
import com.micomposed.launcher.core.model.BackupPage
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.FolderContents
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.core.model.LayoutImportStats
import com.micomposed.launcher.core.model.WorkspaceBackupV1
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.core.model.WorkspacePage
import com.micomposed.launcher.data.workspace.import.LauncherLayoutImporter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.micomposed.launcher.data.workspace.local.FolderAppEntity
import com.micomposed.launcher.data.workspace.local.PageEntity
import com.micomposed.launcher.data.workspace.local.WorkspaceDao
import com.micomposed.launcher.data.workspace.local.WorkspaceItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class WorkspaceSnapshot(
    val pages: List<WorkspacePage>,
    val dock: List<DockSlot>,
)

@Singleton
class WorkspaceRepository
    @Inject
    constructor(
        private val dao: WorkspaceDao,
    ) {
        private val json = Json { ignoreUnknownKeys = true }
        fun observeWorkspace(): Flow<WorkspaceSnapshot> =
            combine(
                dao.observePages(),
                dao.observeHomeItems(),
                dao.observeDockItems(),
            ) { pages, homeItems, dockItems ->
                val pageIndices =
                    if (pages.isEmpty()) {
                        listOf(0)
                    } else {
                        pages.map { it.pageIndex }.sorted()
                    }
                val mappedPages =
                    pageIndices.map { index ->
                        WorkspacePage(
                            index = index,
                            items =
                                homeItems
                                    .filter { it.pageIndex == index }
                                    .mapNotNull { it.toWorkspaceItem() },
                        )
                    }
                val dock =
                    List(5) { slotIndex ->
                        val entity = dockItems.find { it.dockIndex == slotIndex }
                        DockSlot(
                            index = slotIndex,
                            appKey =
                                entity?.let {
                                    AppKey(
                                        packageName = it.packageName!!,
                                        activityClassName = it.activityClassName!!,
                                    )
                                },
                            itemId = entity?.id,
                        )
                    }
                WorkspaceSnapshot(pages = mappedPages, dock = dock)
            }

        suspend fun ensureDefaultWorkspace(apps: List<LauncherAppInfo>) {
            if (dao.pageCount() > 0) return
            dao.insertPage(PageEntity(0))
            apps.take(12).forEachIndexed { index, app ->
                val row = index / 4
                val col = index % 4
                dao.insertItem(
                    WorkspaceItemEntity(
                        pageIndex = 0,
                        cellX = col,
                        cellY = row,
                        itemType = TYPE_APP,
                        packageName = app.key.packageName,
                        activityClassName = app.key.activityClassName,
                    ),
                )
            }
            apps.take(4).forEachIndexed { index, app ->
                dao.insertItem(
                    WorkspaceItemEntity(
                        pageIndex = 0,
                        cellX = index,
                        cellY = 0,
                        itemType = TYPE_APP,
                        packageName = app.key.packageName,
                        activityClassName = app.key.activityClassName,
                        isDock = true,
                        dockIndex = index,
                    ),
                )
            }
        }

        suspend fun addPage() {
            val count = dao.pageCount()
            dao.insertPage(PageEntity(count))
        }

        suspend fun removePage(pageIndex: Int): Boolean {
            if (dao.pageCount() <= 1) return false
            dao.removePage(pageIndex)
            return true
        }

        suspend fun moveItem(
            itemId: Long,
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
        ) {
            dao.moveItem(itemId, pageIndex, cellX, cellY)
        }

        suspend fun moveItemToCell(
            itemId: Long,
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
        ) {
            val moving = dao.getItemById(itemId) ?: return
            val occupant = dao.getItemAtCell(pageIndex, cellX, cellY)
            if (occupant == null || occupant.id == itemId) {
                dao.moveItem(itemId, pageIndex, cellX, cellY)
                return
            }
            dao.moveItem(occupant.id, moving.pageIndex, moving.cellX, moving.cellY)
            dao.moveItem(itemId, pageIndex, cellX, cellY)
        }

        suspend fun dropItemAtCell(
            draggedItemId: Long,
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
        ): Boolean {
            val dragged = dao.getItemById(draggedItemId) ?: return false
            if (dragged.isDock) return false
            val occupant = dao.getItemAtCell(pageIndex, cellX, cellY)
            if (occupant == null || occupant.id == draggedItemId) {
                moveItemToCell(draggedItemId, pageIndex, cellX, cellY)
                return true
            }
            return mergeItemsByDrop(draggedItemId, occupant.id, pageIndex)
        }

        suspend fun mergeItemsByDrop(
            draggedItemId: Long,
            targetItemId: Long,
            pageIndex: Int,
        ): Boolean {
            val dragged = dao.getItemById(draggedItemId) ?: return false
            val target = dao.getItemById(targetItemId) ?: return false
            if (dragged.id == target.id || dragged.isDock || target.isDock) return false
            if (dragged.pageIndex != pageIndex || target.pageIndex != pageIndex) return false

            return when {
                dragged.itemType == TYPE_APP && target.itemType == TYPE_APP -> {
                    val first = AppKey(target.packageName!!, target.activityClassName!!)
                    val second = AppKey(dragged.packageName!!, dragged.activityClassName!!)
                    dao.deleteItem(dragged.id)
                    dao.deleteItem(target.id)
                    createFolder(pageIndex, target.cellX, target.cellY, "Folder", listOf(first, second))
                    true
                }
                dragged.itemType == TYPE_APP && target.itemType == TYPE_FOLDER -> {
                    val folderId = target.folderId ?: target.id
                    val nextOrder = dao.folderAppCount(folderId)
                    dao.insertFolderApp(
                        FolderAppEntity(
                            folderId = folderId,
                            packageName = dragged.packageName!!,
                            activityClassName = dragged.activityClassName!!,
                            sortOrder = nextOrder,
                        ),
                    )
                    dao.deleteItem(dragged.id)
                    true
                }
                dragged.itemType == TYPE_FOLDER && target.itemType == TYPE_FOLDER -> {
                    val sourceId = dragged.folderId ?: dragged.id
                    val targetId = target.folderId ?: target.id
                    val sourceApps = dao.getFolderApps(sourceId)
                    var nextOrder = dao.folderAppCount(targetId)
                    sourceApps.forEach { app ->
                        dao.insertFolderApp(
                            FolderAppEntity(
                                folderId = targetId,
                                packageName = app.packageName,
                                activityClassName = app.activityClassName,
                                sortOrder = nextOrder++,
                            ),
                        )
                    }
                    dao.deleteItem(dragged.id)
                    true
                }
                else -> false
            }
        }

        suspend fun findEmptyCell(
            pageIndex: Int,
            columns: Int,
            rows: Int,
        ): Pair<Int, Int>? {
            val occupied =
                dao.getHomeItemsForPage(pageIndex).map { it.cellX to it.cellY }.toSet()
            for (y in 0 until rows) {
                for (x in 0 until columns) {
                    if (x to y !in occupied) return x to y
                }
            }
            return null
        }

        suspend fun exportBackupJson(): String {
            val backup =
                WorkspaceBackupV1(
                    pages = dao.getAllPages().map { BackupPage(it.pageIndex) },
                    items =
                        dao.getAllItems().map { entity ->
                            BackupItem(
                                pageIndex = entity.pageIndex,
                                cellX = entity.cellX,
                                cellY = entity.cellY,
                                spanX = entity.spanX,
                                spanY = entity.spanY,
                                itemType = entity.itemType,
                                packageName = entity.packageName,
                                activityClassName = entity.activityClassName,
                                folderId = entity.folderId,
                                folderTitle = entity.folderTitle,
                                appWidgetId = entity.appWidgetId,
                                widgetProviderPackage = entity.widgetProviderPackage,
                                widgetProviderClass = entity.widgetProviderClass,
                                isDock = entity.isDock,
                                dockIndex = entity.dockIndex,
                            )
                        },
                    folderApps =
                        dao.getAllFolderApps().map {
                            BackupFolderApp(
                                folderId = it.folderId,
                                packageName = it.packageName,
                                activityClassName = it.activityClassName,
                                sortOrder = it.sortOrder,
                            )
                        },
                )
            return json.encodeToString(backup)
        }

        suspend fun importBackupJson(text: String): Result<Unit> =
            runCatching {
                applyBackup(json.decodeFromString(text))
            }

        suspend fun importLayoutFromJson(text: String): Result<LayoutImportStats> =
            runCatching {
                val (backup, stats) = LauncherLayoutImporter.fromJson(text)
                applyBackup(backup)
                stats
            }

        suspend fun importLayoutFromXml(xml: String): Result<LayoutImportStats> =
            runCatching {
                val (backup, stats) = LauncherLayoutImporter.fromXml(xml)
                applyBackup(backup)
                stats
            }

        suspend fun importLayoutFromDatabaseFile(dbPath: String): Result<LayoutImportStats> =
            runCatching {
                val (backup, stats) = LauncherLayoutImporter.fromDatabaseFile(dbPath)
                applyBackup(backup)
                stats
            }

        suspend fun importLayoutFromAutoDetectedText(text: String): Result<LayoutImportStats> =
            runCatching {
                val (backup, stats) = LauncherLayoutImporter.detectAndImportText(text)
                applyBackup(backup)
                stats
            }

        private suspend fun applyBackup(backup: WorkspaceBackupV1) {
            val pages = backup.pages.map { PageEntity(it.pageIndex) }
            val items =
                backup.items.map { item ->
                    WorkspaceItemEntity(
                        pageIndex = item.pageIndex,
                        cellX = item.cellX,
                        cellY = item.cellY,
                        spanX = item.spanX,
                        spanY = item.spanY,
                        itemType = item.itemType,
                        packageName = item.packageName,
                        activityClassName = item.activityClassName,
                        folderId = item.folderId,
                        folderTitle = item.folderTitle,
                        appWidgetId = item.appWidgetId,
                        widgetProviderPackage = item.widgetProviderPackage,
                        widgetProviderClass = item.widgetProviderClass,
                        isDock = item.isDock,
                        dockIndex = item.dockIndex,
                    )
                }
            val folderApps =
                backup.folderApps.map {
                    FolderAppEntity(
                        folderId = it.folderId,
                        packageName = it.packageName,
                        activityClassName = it.activityClassName,
                        sortOrder = it.sortOrder,
                    )
                }
            dao.replaceWorkspace(pages, items, folderApps)
        }

        suspend fun pinToDock(
            appKey: AppKey,
            slotIndex: Int,
        ) {
            dao.insertItem(
                WorkspaceItemEntity(
                    pageIndex = 0,
                    cellX = 0,
                    cellY = 0,
                    itemType = TYPE_APP,
                    packageName = appKey.packageName,
                    activityClassName = appKey.activityClassName,
                    isDock = true,
                    dockIndex = slotIndex,
                ),
            )
        }

        suspend fun createFolder(
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
            title: String,
            apps: List<AppKey>,
        ): Long {
            val folderItemId =
                dao.insertItem(
                    WorkspaceItemEntity(
                        pageIndex = pageIndex,
                        cellX = cellX,
                        cellY = cellY,
                        itemType = TYPE_FOLDER,
                        folderId = 0,
                        folderTitle = title,
                    ),
                )
            val folderId = folderItemId
            dao.updateFolderId(folderItemId, folderId)
            dao.moveItem(folderItemId, pageIndex, cellX, cellY)
            apps.forEachIndexed { index, key ->
                dao.insertFolderApp(
                    FolderAppEntity(
                        folderId = folderId,
                        packageName = key.packageName,
                        activityClassName = key.activityClassName,
                        sortOrder = index,
                    ),
                )
            }
            return folderId
        }

        fun observeFolder(folderId: Long): Flow<FolderContents> =
            combine(
                dao.observeFolderApps(folderId),
                observeWorkspace(),
            ) { apps, workspace ->
                val title =
                    workspace.pages
                        .flatMap { it.items }
                        .filterIsInstance<WorkspaceItem.FolderItem>()
                        .firstOrNull { it.folderId == folderId || it.id == folderId }
                        ?.title ?: "Folder"
                FolderContents(
                    folderId = folderId,
                    title = title,
                    apps = apps.map { AppKey(it.packageName, it.activityClassName) },
                )
            }

        suspend fun moveDockItem(
            itemId: Long,
            targetSlotIndex: Int,
        ) {
            val item = dao.getItemById(itemId) ?: return
            if (!item.isDock) return
            val slot = targetSlotIndex.coerceIn(0, 4)
            val occupant = dao.getDockItemAtSlot(slot)
            if (occupant == null || occupant.id == itemId) {
                dao.updateDockIndex(itemId, slot)
                return
            }
            val fromSlot = item.dockIndex ?: return
            dao.updateDockIndex(occupant.id, fromSlot)
            dao.updateDockIndex(itemId, slot)
        }

        suspend fun addWidgetItem(
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
            spanX: Int,
            spanY: Int,
            appWidgetId: Int,
            providerPackage: String,
            providerClass: String,
        ) {
            dao.insertItem(
                WorkspaceItemEntity(
                    pageIndex = pageIndex,
                    cellX = cellX,
                    cellY = cellY,
                    spanX = spanX,
                    spanY = spanY,
                    itemType = TYPE_WIDGET,
                    appWidgetId = appWidgetId,
                    widgetProviderPackage = providerPackage,
                    widgetProviderClass = providerClass,
                ),
            )
        }

        suspend fun removeItem(itemId: Long) {
            dao.deleteItem(itemId)
        }

        private fun WorkspaceItemEntity.toWorkspaceItem(): WorkspaceItem? =
            when (itemType) {
                TYPE_APP ->
                    WorkspaceItem.AppItem(
                        id = id,
                        pageIndex = pageIndex,
                        cellX = cellX,
                        cellY = cellY,
                        spanX = spanX,
                        spanY = spanY,
                        appKey = AppKey(packageName!!, activityClassName!!),
                    )
                TYPE_FOLDER ->
                    WorkspaceItem.FolderItem(
                        id = id,
                        pageIndex = pageIndex,
                        cellX = cellX,
                        cellY = cellY,
                        folderId = folderId ?: id,
                        title = folderTitle ?: "Folder",
                    )
                TYPE_WIDGET ->
                    WorkspaceItem.WidgetItem(
                        id = id,
                        pageIndex = pageIndex,
                        cellX = cellX,
                        cellY = cellY,
                        spanX = spanX,
                        spanY = spanY,
                        appWidgetId = appWidgetId!!,
                        providerPackage = widgetProviderPackage!!,
                        providerClass = widgetProviderClass!!,
                    )
                else -> null
            }

        companion object {
            const val TYPE_APP = "app"
            const val TYPE_FOLDER = "folder"
            const val TYPE_WIDGET = "widget"
        }
    }
