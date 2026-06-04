package com.micomposed.launcher.data.workspace

import com.micomposed.launcher.data.workspace.import.LauncherFavoritesDbImporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceMergeTest {
    @Test
    fun buildBackup_supportsMultiplePages() {
        val rows =
            listOf(
                LauncherFavoritesDbImporter.FavoriteRow(
                    id = 1,
                    title = "A",
                    intent = "#Intent;component=com.a/.Main;end",
                    container = -100,
                    screen = 2,
                    cellX = 0,
                    cellY = 0,
                    spanX = 1,
                    spanY = 1,
                    itemType = 0,
                    rank = 0,
                ),
            )
        val (backup, stats) = LauncherFavoritesDbImporter.buildBackup(rows)
        assertEquals(1, stats.pageCount)
        assertTrue(backup.pages.any { it.pageIndex == 2 })
    }
}
