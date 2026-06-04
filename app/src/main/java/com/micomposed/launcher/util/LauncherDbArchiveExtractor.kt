package com.micomposed.launcher.util

import android.content.Context
import android.net.Uri
import com.micomposed.launcher.data.workspace.import.LauncherDatabaseFileResolver
import java.io.File

object LauncherDbArchiveExtractor {
    data class ResolveOutcome(
        val databasePath: String?,
        val failureHint: String?,
    )

    fun resolveDatabasePath(
        context: Context,
        uri: Uri,
    ): String? = resolve(context, uri).databasePath

    fun resolve(
        context: Context,
        uri: Uri,
    ): ResolveOutcome {
        val cacheDir = File(context.cacheDir, "layout-import").apply { mkdirs() }
        val displayName = queryDisplayName(context, uri) ?: "import.bin"
        val sourceFile = File(cacheDir, "source-$displayName")
        val copied =
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    sourceFile.outputStream().use { output -> input.copyTo(output) }
                }
                sourceFile.takeIf { it.exists() && it.length() > 0 }
            }.getOrNull()
        if (copied == null) {
            return ResolveOutcome(null, "Could not read the selected file.")
        }
        val result = LauncherDatabaseFileResolver.resolveFromFile(copied, File(cacheDir, "work"))
        return ResolveOutcome(
            databasePath = result.databaseFile?.absolutePath,
            failureHint = result.failureHint,
        )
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
