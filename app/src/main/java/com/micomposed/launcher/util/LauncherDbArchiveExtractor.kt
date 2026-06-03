package com.micomposed.launcher.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.zip.ZipInputStream

object LauncherDbArchiveExtractor {
    fun resolveDatabasePath(
        context: Context,
        uri: Uri,
    ): String? {
        val name = queryDisplayName(context, uri)?.lowercase() ?: ""
        val cacheDir = File(context.cacheDir, "layout-import").apply { mkdirs() }
        return when {
            name.endsWith(".db") -> copyToCache(context, uri, File(cacheDir, "launcher-import.db"))?.absolutePath
            name.endsWith(".zip") || name.endsWith(".bak") ->
                extractLauncherDbFromZip(context, uri, cacheDir)?.absolutePath
            else -> {
                val copied = copyToCache(context, uri, File(cacheDir, "launcher-import.bin"))
                when {
                    copied != null && isSqliteFile(copied) -> copied.absolutePath
                    else -> extractLauncherDbFromZip(context, uri, cacheDir)?.absolutePath
                }
            }
        }
    }

    private fun copyToCache(
        context: Context,
        uri: Uri,
        dest: File,
    ): File? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.takeIf { it.exists() && it.length() > 0 }
        }.getOrNull()

    private fun extractLauncherDbFromZip(
        context: Context,
        uri: Uri,
        cacheDir: File,
    ): File? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { raw ->
                ZipInputStream(raw).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory && entry.name.endsWith(".db", ignoreCase = true)) {
                            val outFile = File(cacheDir, "launcher-import.db")
                            outFile.outputStream().use { zip.copyTo(it) }
                            return@runCatching outFile.takeIf { it.length() > 0 }
                        }
                        entry = zip.nextEntry
                    }
                }
            }
            null
        }.getOrNull()

    private fun isSqliteFile(file: File): Boolean =
        file.inputStream().use { stream ->
            val header = ByteArray(16)
            val read = stream.read(header)
            read >= 15 && String(header, 0, 15) == "SQLite format 3"
        }

    private fun queryDisplayName(
        context: Context,
        uri: Uri,
    ): String? =
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }
}
