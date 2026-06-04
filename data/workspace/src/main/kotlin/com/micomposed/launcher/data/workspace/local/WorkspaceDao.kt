package com.micomposed.launcher.data.workspace.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspace_pages ORDER BY pageIndex")
    fun observePages(): Flow<List<PageEntity>>

    @Query("SELECT * FROM workspace_items WHERE isDock = 0 ORDER BY pageIndex, cellY, cellX")
    fun observeHomeItems(): Flow<List<WorkspaceItemEntity>>

    @Query("SELECT * FROM workspace_items WHERE isDock = 1 ORDER BY dockIndex")
    fun observeDockItems(): Flow<List<WorkspaceItemEntity>>

    @Query("SELECT * FROM folder_apps WHERE folderId = :folderId ORDER BY sortOrder")
    fun observeFolderApps(folderId: Long): Flow<List<FolderAppEntity>>

    @Query("SELECT COUNT(*) FROM folder_apps WHERE folderId = :folderId")
    suspend fun folderAppCount(folderId: Long): Int

    @Query("SELECT * FROM folder_apps WHERE folderId = :folderId ORDER BY sortOrder")
    suspend fun getFolderApps(folderId: Long): List<FolderAppEntity>

    @Query(
        """
        SELECT * FROM workspace_items
        WHERE isDock = 1 AND dockIndex = :dockIndex
        LIMIT 1
        """,
    )
    suspend fun getDockItemAtSlot(dockIndex: Int): WorkspaceItemEntity?

    @Query("UPDATE workspace_items SET dockIndex = :dockIndex WHERE id = :id")
    suspend fun updateDockIndex(
        id: Long,
        dockIndex: Int,
    )

    @Query("UPDATE workspace_items SET folderId = :folderId WHERE id = :id")
    suspend fun updateFolderId(
        id: Long,
        folderId: Long,
    )

    @Query("SELECT * FROM workspace_items WHERE id = :folderItemId AND itemType = 'folder' LIMIT 1")
    suspend fun getFolderItem(folderItemId: Long): WorkspaceItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(page: PageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: WorkspaceItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderApp(app: FolderAppEntity)

    @Query("SELECT * FROM workspace_items WHERE id = :id")
    suspend fun getItemById(id: Long): WorkspaceItemEntity?

    @Query("DELETE FROM workspace_items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("DELETE FROM workspace_items")
    suspend fun clearAllItems()

    @Query("DELETE FROM workspace_pages")
    suspend fun clearPages()

    @Query("DELETE FROM workspace_pages WHERE pageIndex = :pageIndex")
    suspend fun deletePageByIndex(pageIndex: Int)

    @Query("DELETE FROM workspace_items WHERE pageIndex = :pageIndex AND isDock = 0")
    suspend fun deleteHomeItemsOnPage(pageIndex: Int)

    @Query(
        """
        SELECT folderId FROM workspace_items
        WHERE pageIndex = :pageIndex AND itemType = 'folder' AND folderId IS NOT NULL
        """,
    )
    suspend fun getFolderIdsOnPage(pageIndex: Int): List<Long?>

    @Query("DELETE FROM folder_apps WHERE folderId = :folderId")
    suspend fun deleteFolderAppsById(folderId: Long)

    @Query("UPDATE workspace_pages SET pageIndex = pageIndex - 1 WHERE pageIndex > :pageIndex")
    suspend fun decrementPageIndicesAfter(pageIndex: Int)

    @Query("UPDATE workspace_items SET pageIndex = pageIndex - 1 WHERE pageIndex > :pageIndex AND isDock = 0")
    suspend fun decrementItemPageIndicesAfter(pageIndex: Int)

    @Query("UPDATE workspace_items SET pageIndex = :pageIndex, cellX = :cellX, cellY = :cellY WHERE id = :id")
    suspend fun moveItem(
        id: Long,
        pageIndex: Int,
        cellX: Int,
        cellY: Int,
    )

    @Query("SELECT COUNT(*) FROM workspace_pages")
    suspend fun pageCount(): Int

    @Query("SELECT * FROM workspace_pages ORDER BY pageIndex")
    suspend fun getAllPages(): List<PageEntity>

    @Query("SELECT * FROM workspace_items ORDER BY pageIndex, cellY, cellX")
    suspend fun getAllItems(): List<WorkspaceItemEntity>

    @Query("SELECT * FROM folder_apps ORDER BY folderId, sortOrder")
    suspend fun getAllFolderApps(): List<FolderAppEntity>

    @Query("SELECT * FROM workspace_items WHERE pageIndex = :pageIndex AND isDock = 0")
    suspend fun getHomeItemsForPage(pageIndex: Int): List<WorkspaceItemEntity>

    @Query(
        """
        SELECT * FROM workspace_items
        WHERE pageIndex = :pageIndex AND isDock = 0
        AND cellX = :cellX AND cellY = :cellY
        LIMIT 1
        """,
    )
    suspend fun getItemAtCell(
        pageIndex: Int,
        cellX: Int,
        cellY: Int,
    ): WorkspaceItemEntity?

    @Transaction
    suspend fun removePage(pageIndex: Int) {
        getFolderIdsOnPage(pageIndex).filterNotNull().forEach { deleteFolderAppsById(it) }
        deleteHomeItemsOnPage(pageIndex)
        deletePageByIndex(pageIndex)
        decrementPageIndicesAfter(pageIndex)
        decrementItemPageIndicesAfter(pageIndex)
    }

    @Transaction
    suspend fun replaceWorkspace(
        pages: List<PageEntity>,
        items: List<WorkspaceItemEntity>,
        folderApps: List<FolderAppEntity>,
    ) {
        clearAllItems()
        clearPages()
        pages.forEach { insertPage(it) }
        items.forEach { insertItem(it) }
        folderApps.forEach { insertFolderApp(it) }
    }
}
