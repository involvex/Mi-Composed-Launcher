package com.micomposed.launcher.util

import android.content.Context
import android.net.Uri
import android.os.Bundle

/**
 * Attempts to export home layout XML from an installed MIUI/POCO/AOSP launcher via its settings provider.
 * Works only when the source launcher exposes the export API (often requires it to be the default launcher).
 */
object ExternalLauncherLayoutReader {
    data class ExportAttempt(
        val authority: String,
        val method: String,
    )

    val pocoAndMiuiAuthorities =
        listOf(
            "com.miui.home.launcher.settings",
            "com.mi.android.globallauncher.launcher.settings",
            "com.mi.android.globallauncher.settings",
        )

    private val exportMethods =
        listOf(
            "export_layout_as_xml",
            "export_layout_xml",
            "EXPORT_LAYOUT_XML",
        )

    fun exportLayoutXml(context: Context): String? {
        for (authority in pocoAndMiuiAuthorities) {
            for (method in exportMethods) {
                val xml = callExport(context, authority, method) ?: continue
                if (xml.contains("<") && xml.length > 32) return xml
            }
        }
        return null
    }

    private fun callExport(
        context: Context,
        authority: String,
        method: String,
    ): String? =
        runCatching {
            val uri = Uri.parse("content://$authority")
            val bundle: Bundle? = context.contentResolver.call(uri, method, null, null)
            bundle?.getString("layout")
                ?: bundle?.getString("layout_xml")
                ?: bundle?.getCharSequence("android.intent.extra.TEXT")?.toString()
        }.getOrNull()
}
