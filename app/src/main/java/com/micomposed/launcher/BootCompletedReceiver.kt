package com.micomposed.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Ensures workspace restore path runs after reboot (Room persists automatically). */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            // Workspace is persisted in Room; no action required beyond process start.
        }
    }
}
