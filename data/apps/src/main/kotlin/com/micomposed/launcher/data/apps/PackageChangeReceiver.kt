package com.micomposed.launcher.data.apps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PackageChangeNotifier
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val packageRepository: PackageRepository,
        @com.micomposed.launcher.data.apps.di.ApplicationScope private val scope: CoroutineScope,
    ) {
        private val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    ctx: Context?,
                    intent: Intent?,
                ) {
                    scope.launch { packageRepository.refresh() }
                }
            }

        fun register() {
            val filter =
                IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addDataScheme("package")
                }
            context.registerReceiver(receiver, filter)
        }

        fun unregister() {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
