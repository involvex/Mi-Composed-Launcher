package com.micomposed.launcher.data.theme

import com.micomposed.launcher.core.model.ThemePackV1
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

object ThemeZipImporter {
    private val json = Json { ignoreUnknownKeys = true }

    data class ImportedThemeBundle(
        val theme: ThemePackV1,
        val themeDirectory: File,
        val wallpaperFile: File?,
    )

    fun importZip(
        input: InputStream,
        themesRoot: File,
    ): ImportedThemeBundle {
        val stagingDir = File(themesRoot, "import_staging_${System.currentTimeMillis()}")
        stagingDir.mkdirs()
        try {
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val outFile = File(stagingDir, entry.name)
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { zip.copyTo(it) }
                    }
                    entry = zip.nextEntry
                }
            }
            val themeJsonFile = findThemeJson(stagingDir)
                ?: throw IllegalArgumentException("theme.json not found in zip")
            val theme = json.decodeFromString<ThemePackV1>(themeJsonFile.readText())
            val finalDir = File(themesRoot, theme.id)
            if (finalDir.exists()) {
                finalDir.deleteRecursively()
            }
            stagingDir.renameTo(finalDir)
            val wallpaper =
                listOf("wallpaper.png", "wallpaper.jpg", "wallpaper.webp")
                    .map { File(finalDir, it) }
                    .firstOrNull { it.isFile }
            return ImportedThemeBundle(
                theme = theme,
                themeDirectory = finalDir,
                wallpaperFile = wallpaper,
            )
        } catch (e: Exception) {
            stagingDir.deleteRecursively()
            throw e
        }
    }

    private fun findThemeJson(dir: File): File? {
        val direct = File(dir, "theme.json")
        if (direct.isFile) return direct
        return dir.walkTopDown().firstOrNull { it.isFile && it.name.equals("theme.json", ignoreCase = true) }
    }
}
