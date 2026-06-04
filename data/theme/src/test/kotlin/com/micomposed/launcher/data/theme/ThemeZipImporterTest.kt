package com.micomposed.launcher.data.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ThemeZipImporterTest {
    @Test
    fun importZip_extractsThemeAndWallpaper() {
        val zipBytes =
            ByteArrayOutputStream().use { baos ->
                ZipOutputStream(baos).use { zip ->
                    zip.putNextEntry(ZipEntry("theme.json"))
                    zip.write(
                        """
                        {
                          "id": "test_theme",
                          "name": "Test",
                          "primary": 4278190335,
                          "onPrimary": 4294967295,
                          "secondary": 4278255615,
                          "onSecondary": 4278190080,
                          "background": 4278190080,
                          "onBackground": 4294967295,
                          "surface": 4278190080,
                          "onSurface": 4294967295
                        }
                        """.trimIndent().toByteArray(),
                    )
                    zip.closeEntry()
                    zip.putNextEntry(ZipEntry("wallpaper.png"))
                    zip.write(byteArrayOf(0x89.toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte()))
                    zip.closeEntry()
                }
                baos.toByteArray()
            }
        val root = File.createTempFile("themes", null)
        root.delete()
        root.mkdirs()
        try {
            val bundle =
                ThemeZipImporter.importZip(zipBytes.inputStream(), root)
            assertEquals("test_theme", bundle.theme.id)
            assertNotNull(bundle.wallpaperFile)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun importZip_rejectsPathTraversal() {
        val zipBytes =
            ByteArrayOutputStream().use { baos ->
                ZipOutputStream(baos).use { zip ->
                    zip.putNextEntry(ZipEntry("../evil.json"))
                    zip.write("{}".toByteArray())
                    zip.closeEntry()
                }
                baos.toByteArray()
            }
        val root = File.createTempFile("themes", null)
        root.delete()
        root.mkdirs()
        try {
            ThemeZipImporter.importZip(zipBytes.inputStream(), root)
        } finally {
            root.deleteRecursively()
        }
    }
}
