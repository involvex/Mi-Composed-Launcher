package com.micomposed.launcher.data.workspace.import

import com.micomposed.launcher.core.model.BackupItem
import com.micomposed.launcher.core.model.BackupPage
import com.micomposed.launcher.core.model.LayoutImportStats
import com.micomposed.launcher.core.model.WorkspaceBackupV1
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/**
 * Parses Launcher3 / MIUI workspace layout XML (export_layout_as_xml).
 */
object LauncherLayoutXmlImporter {
    private const val ITEM_TYPE_APP = "app"
    fun importFromXml(xml: String): Pair<WorkspaceBackupV1, LayoutImportStats> {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(xml.reader())

        val items = mutableListOf<BackupItem>()
        var skipped = 0
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name.lowercase()) {
                    "favorite", "shortcut" -> {
                        val attrs = readAttributes(parser)
                        val component =
                            LauncherIntentParser.parseComponent(attrs["intent"])
                                ?: componentFromParts(attrs["packageName"], attrs["className"])
                        if (component == null) {
                            skipped++
                        } else {
                            val (packageName, className) = component
                            val screen = attrs["screen"]?.toIntOrNull() ?: 0
                            val cellX = attrs["x"]?.toIntOrNull() ?: attrs["cellX"]?.toIntOrNull() ?: 0
                            val cellY = attrs["y"]?.toIntOrNull() ?: attrs["cellY"]?.toIntOrNull() ?: 0
                            val container = attrs["container"]?.toLongOrNull() ?: -100L
                            val isDock = container == -101L
                            items +=
                                BackupItem(
                                    pageIndex = screen.coerceAtLeast(0),
                                    cellX = cellX,
                                    cellY = cellY,
                                    itemType = ITEM_TYPE_APP,
                                    packageName = packageName,
                                    activityClassName = className,
                                    isDock = isDock,
                                    dockIndex = if (isDock) cellX.coerceIn(0, 4) else null,
                                )
                        }
                    }
                }
            }
            event = parser.next()
        }

        val pageIndices = items.filter { !it.isDock }.map { it.pageIndex }.distinct().sorted()
        val pages =
            if (pageIndices.isEmpty()) {
                listOf(BackupPage(0))
            } else {
                pageIndices.map { BackupPage(it) }
            }
        val stats =
            LayoutImportStats(
                pageCount = pages.size,
                appCount = items.count { !it.isDock },
                folderCount = 0,
                dockCount = items.count { it.isDock },
                skippedWidgets = 0,
                skippedItems = skipped,
            )
        return WorkspaceBackupV1(pages = pages, items = items) to stats
    }

    private fun componentFromParts(
        packageName: String?,
        className: String?,
    ): Pair<String, String>? {
        if (packageName.isNullOrBlank() || className.isNullOrBlank()) return null
        val resolvedClass =
            if (className.startsWith(".")) {
                packageName + className
            } else {
                className
            }
        return packageName to resolvedClass
    }

    private fun readAttributes(parser: XmlPullParser): Map<String, String> {
        val result = mutableMapOf<String, String>()
        for (i in 0 until parser.attributeCount) {
            val rawName = parser.getAttributeName(i)
            val name = rawName.substringAfterLast(':').lowercase()
            result[name] = parser.getAttributeValue(i)
        }
        return result
    }
}
