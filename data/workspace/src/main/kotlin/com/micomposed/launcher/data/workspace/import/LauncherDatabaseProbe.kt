package com.micomposed.launcher.data.workspace.import

import android.database.sqlite.SQLiteDatabase
import java.io.File

internal object LauncherDatabaseProbe {
    private val SQLITE_MAGIC =
        byteArrayOf(
            0x53,
            0x51,
            0x4c,
            0x69,
            0x74,
            0x65,
            0x20,
            0x66,
            0x6f,
            0x72,
            0x6d,
            0x61,
            0x74,
            0x20,
            0x33,
            0x00,
        )

    fun isLauncherFavoritesDatabase(file: File): Boolean {
        if (!file.isFile || file.length() < 512L) return false
        if (!file.inputStream().use { it.readNBytes(SQLITE_MAGIC.size).contentEquals(SQLITE_MAGIC) }) {
            return false
        }
        return runCatching {
            SQLiteDatabase.openDatabase(
                file.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY,
            ).use { db ->
                db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='favorites'",
                    null,
                ).use { it.moveToFirst() }
            }
        }.getOrDefault(false)
    }

    fun writeCandidate(
        content: ByteArray,
        workDir: File,
        id: String,
    ): File? {
        if (content.size < 512 || !content.startsWithSqliteMagic()) return null
        workDir.mkdirs()
        val out = File(workDir, "candidate-$id.db")
        out.writeBytes(content)
        return if (isLauncherFavoritesDatabase(out)) {
            out
        } else {
            out.delete()
            null
        }
    }

    private fun ByteArray.startsWithSqliteMagic(): Boolean =
        size >= SQLITE_MAGIC.size &&
            copyOfRange(0, SQLITE_MAGIC.size).contentEquals(SQLITE_MAGIC)
}
