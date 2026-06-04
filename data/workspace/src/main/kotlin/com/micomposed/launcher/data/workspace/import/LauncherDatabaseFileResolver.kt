package com.micomposed.launcher.data.workspace.import

import java.io.File

object LauncherDatabaseFileResolver {
    data class ResolveResult(
        val databaseFile: File?,
        val failureHint: String?,
    )

    private const val FAILURE_HINT =
        "No launcher layout database found. For MIUI/POCO use Settings → Backup → " +
            "System launcher, then pick Systemlauncher(com.miui.home).bak from " +
            "Internal storage/MIUI/backup/AllBackup/ (not a .db file)."

    fun resolveFromFile(
        source: File,
        workDir: File,
    ): ResolveResult {
        workDir.mkdirs()
        val name = source.name.lowercase()

        if (name.endsWith(".db")) {
            validateFile(source)?.let { return ResolveResult(it, null) }
        }

        val extracted =
            runCatching {
                MiuiBackupPayloadExtractor.extractLauncherDatabase(source.readBytes(), workDir)
            }.getOrNull()
        if (extracted != null) {
            return ResolveResult(extracted, null)
        }

        validateFile(source)?.let { return ResolveResult(it, null) }

        return ResolveResult(null, FAILURE_HINT)
    }

    private fun validateFile(file: File): File? =
        if (LauncherDatabaseProbe.isLauncherFavoritesDatabase(file)) file else null
}
