package com.micomposed.launcher.data.workspace.import

import org.junit.Assert.assertTrue
import org.junit.Test

class MiuiBackupPayloadExtractorTest {
    @Test
    fun stripMiuiHeader_findsAndroidBackupMarker() {
        val header =
            """
            MIUI BACKUP
            2
            com.miui.home
            0
            null
            ANDROID BACKUP
            2
            1
            none
            """.trimIndent()
        val payload = byteArrayOf(0x01, 0x02, 0x03)
        val bytes = (header + "\n").toByteArray(Charsets.UTF_8) + payload
        val stripped = MiuiBackupPayloadExtractor.stripMiuiHeader(bytes)
        assertTrue(stripped.contentEquals(payload))
        assertTrue(stripped.size == 3)
    }
}
