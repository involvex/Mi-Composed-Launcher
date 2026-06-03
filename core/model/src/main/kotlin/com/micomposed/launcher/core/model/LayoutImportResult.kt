package com.micomposed.launcher.core.model

data class LayoutImportStats(
    val pageCount: Int,
    val appCount: Int,
    val folderCount: Int,
    val dockCount: Int,
    val skippedWidgets: Int,
    val skippedItems: Int,
)

data class LayoutImportResult(
    val success: Boolean,
    val message: String,
    val stats: LayoutImportStats? = null,
)
