package com.micomposed.launcher.data.workspace.import

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherFavoritesDbImporterTest {
    @Test
    fun buildBackup_mapsDesktopHotseatAndFolder() {
        val rows =
            listOf(
                LauncherFavoritesDbImporter.FavoriteRow(
                    id = 10,
                    title = "Tools",
                    intent = null,
                    container = -100,
                    screen = 0,
                    cellX = 2,
                    cellY = 3,
                    spanX = 1,
                    spanY = 1,
                    itemType = 2,
                    rank = 0,
                ),
                LauncherFavoritesDbImporter.FavoriteRow(
                    id = 1,
                    title = "Phone",
                    intent =
                        "#Intent;action=android.intent.action.MAIN;component=com.android.dialer/.MainActivity;end",
                    container = -100,
                    screen = 1,
                    cellX = 0,
                    cellY = 0,
                    spanX = 1,
                    spanY = 1,
                    itemType = 0,
                    rank = 0,
                ),
                LauncherFavoritesDbImporter.FavoriteRow(
                    id = 2,
                    title = "Messages",
                    intent =
                        "#Intent;component=com.google.android.apps.messaging/.ui.ConversationListActivity;end",
                    container = 10,
                    screen = 0,
                    cellX = 0,
                    cellY = 0,
                    spanX = 1,
                    spanY = 1,
                    itemType = 0,
                    rank = 1,
                ),
                LauncherFavoritesDbImporter.FavoriteRow(
                    id = 3,
                    title = "Chrome",
                    intent = "#Intent;component=com.android.chrome/com.google.android.apps.chrome.Main;end",
                    container = -101,
                    screen = 0,
                    cellX = 2,
                    cellY = 0,
                    spanX = 1,
                    spanY = 1,
                    itemType = 0,
                    rank = 0,
                ),
            )

        val (backup, stats) = LauncherFavoritesDbImporter.buildBackup(rows)

        assertEquals(2, stats.pageCount)
        assertEquals(2, stats.appCount)
        assertEquals(1, stats.folderCount)
        assertEquals(1, stats.dockCount)
        assertTrue(backup.items.any { it.itemType == "folder" && it.folderId == 10L })
        assertTrue(backup.folderApps.any { it.folderId == 10L && it.packageName.contains("messaging") })
        assertTrue(backup.items.any { it.isDock && it.dockIndex == 2 })
    }
}
