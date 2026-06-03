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
