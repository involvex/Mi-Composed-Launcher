package com.micomposed.launcher.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle

/**
 * Attempts to export home layout XML from an installed MIUI/POCO/AOSP launcher via its settings provider.
 *
 * Many Launcher3 builds only accept [ContentResolver.call] from the launcher's own UID; when that
 * applies, use [LauncherDbArchiveExtractor] / MIUI backup import instead.
 */
object ExternalLauncherLayoutReader {
    private const val METHOD_EXPORT_LAYOUT_XML = "EXPORT_LAYOUT_XML"
    private const val KEY_LAYOUT = "KEY_LAYOUT"
    private const val KEY_RESULT = "KEY_RESULT"

    private val knownMiuiLauncherPackages =
        listOf(
            "com.miui.home",
            "com.mi.android.globallauncher",
            "com.mi.android.launcher",
            "com.android.launcher3",
        )

    private val exportMethods =
        listOf(
            METHOD_EXPORT_LAYOUT_XML,
            "export_layout_as_xml",
            "export_layout_xml",
        )

    private val layoutBundleKeys =
        listOf(
            KEY_LAYOUT,
            "layout",
            "layout_xml",
            "android.intent.extra.TEXT",
        )

    sealed class ExportResult {
        data class Success(val xml: String, val sourcePackage: String) : ExportResult()

        data class Failure(val reason: Reason, val defaultHomePackage: String?) : ExportResult() {
            enum class Reason {
                /** Mi-Composed (or another non-MIUI app) is the default home launcher. */
                NEEDS_POCO_AS_DEFAULT,
                /** No MIUI/POCO launcher package is installed. */
                NO_MIUI_LAUNCHER_INSTALLED,
                /** Installed launcher does not expose a layout export provider (or blocks third-party apps). */
                EXPORT_NOT_AVAILABLE,
            }
        }
    }

    fun hasExportProvider(context: Context): Boolean {
        val pm = context.packageManager
        return knownMiuiLauncherPackages.any { packageInstalled(pm, it) } &&
            knownMiuiLauncherPackages.any { pkg ->
                packageInstalled(pm, pkg) &&
                    authoritiesForPackage(pkg).any { authority ->
                        providerResolvable(pm, authority)
                    }
            }
    }

    fun exportLayout(context: Context, ownPackage: String): ExportResult {
        val pm = context.packageManager
        val defaultHome = resolveDefaultHomePackage(pm)
        val installedMiui =
            knownMiuiLauncherPackages.filter { packageInstalled(pm, it) }

        if (installedMiui.isEmpty()) {
            return ExportResult.Failure(
                ExportResult.Failure.Reason.NO_MIUI_LAUNCHER_INSTALLED,
                defaultHome,
            )
        }

        if (defaultHome != null && defaultHome != ownPackage && defaultHome !in installedMiui) {
            return ExportResult.Failure(
                ExportResult.Failure.Reason.NEEDS_POCO_AS_DEFAULT,
                defaultHome,
            )
        }

        val packagesToTry =
            buildList {
                if (defaultHome != null && defaultHome in installedMiui) add(defaultHome)
                addAll(installedMiui.filter { it !in this })
            }

        for (packageName in packagesToTry) {
            for (authority in authoritiesForPackage(packageName)) {
                if (!providerResolvable(pm, authority)) continue
                for (method in exportMethods) {
                    val xml = callExport(context, authority, method) ?: continue
                    if (xml.contains("<") && xml.length > 32) {
                        return ExportResult.Success(xml, packageName)
                    }
                }
            }
        }

        return ExportResult.Failure(
            ExportResult.Failure.Reason.EXPORT_NOT_AVAILABLE,
            defaultHome,
        )
    }

    /** @deprecated Use [exportLayout] for actionable errors. */
    fun exportLayoutXml(context: Context): String? =
        when (val result = exportLayout(context, context.packageName)) {
            is ExportResult.Success -> result.xml
            is ExportResult.Failure -> null
        }

    private fun resolveDefaultHomePackage(pm: PackageManager): String? {
        val intent =
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
    }

    private fun packageInstalled(pm: PackageManager, packageName: String): Boolean =
        runCatching {
            pm.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)

    private fun authoritiesForPackage(packageName: String): List<String> =
        listOf(
            "$packageName.settings",
            "$packageName.launcher.settings",
        )

    private fun providerResolvable(
        pm: PackageManager,
        authority: String,
    ): Boolean =
        pm.resolveContentProvider(authority, PackageManager.GET_META_DATA) != null

    private fun callExport(
        context: Context,
        authority: String,
        method: String,
    ): String? =
        runCatching {
            val uri = Uri.parse("content://$authority")
            val bundle =
                context.contentResolver.call(uri, method, null, null)
                    ?: return@runCatching null
            if (bundle.getString(KEY_RESULT) == "failure") return@runCatching null
            layoutBundleKeys.firstNotNullOfOrNull { key ->
                bundle.getString(key)?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
}
