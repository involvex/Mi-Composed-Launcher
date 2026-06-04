package com.micomposed.launcher.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity

object SystemNavigationHelper {
    /** @see android.provider.Settings.ACTION_NAVIGATION_SETTINGS (API 28+, not always in public SDK stubs) */
    private const val ACTION_NAVIGATION_SETTINGS = "android.settings.NAVIGATION_SETTINGS"

    fun openSystemNavigationSettings(activity: ComponentActivity) {
        val intents =
            listOf(
                Intent(ACTION_NAVIGATION_SETTINGS),
                Intent().apply {
                    component =
                        ComponentName(
                            "com.android.settings",
                            "com.android.settings.SubSettings",
                        )
                    putExtra(":settings:show_fragment", "com.android.settings.gestures.SystemNavigationGestureSettings")
                },
                Intent().apply {
                    component =
                        ComponentName(
                            "com.android.settings",
                            "com.android.settings.Settings\$NavigationBarSettingsActivity",
                        )
                },
                Intent().apply {
                    component =
                        ComponentName(
                            "com.miui.securitycenter",
                            "com.miui.home.recents.settings.NavigationBarSettingsActivity",
                        )
                },
            )
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(activity.packageManager) != null) {
                runCatching { activity.startActivity(intent) }.onSuccess { return }
            }
        }
        runCatching {
            activity.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    fun isGestureNavigationLikely(context: Context): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
            val resourceId =
                context.resources.getIdentifier(
                    "config_navBarInteractionMode",
                    "integer",
                    "android",
                )
            if (resourceId == 0) return@runCatching null
            context.resources.getInteger(resourceId) == 2
        }.getOrNull()
    }
}
