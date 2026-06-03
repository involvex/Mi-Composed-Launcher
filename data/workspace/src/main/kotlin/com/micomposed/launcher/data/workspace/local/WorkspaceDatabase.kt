package com.micomposed.launcher.data.workspace.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PageEntity::class, WorkspaceItemEntity::class, FolderAppEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class WorkspaceDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
}
