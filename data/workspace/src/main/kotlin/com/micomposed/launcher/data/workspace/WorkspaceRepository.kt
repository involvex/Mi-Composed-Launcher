package com.micomposed.launcher.data.workspace

import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.FolderContents
import com.micomposed.launcher.core.model.LauncherAppInfo
import com.micomposed.launcher.core.model.WorkspaceItem
import com.micomposed.launcher.core.model.WorkspacePage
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

        suspend fun moveItem(
            itemId: Long,
            pageIndex: Int,
            cellX: Int,
            cellY: Int,
        ) {
            dao.moveItem(itemId, pageIndex, cellX, cellY)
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
            dao.observeFolderApps(folderId).map { apps ->
                FolderContents(
                    folderId = folderId,
                    title = "Folder",
                    apps =
                        apps.map {
                            AppKey(it.packageName, it.activityClassName)
                        },
                )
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
