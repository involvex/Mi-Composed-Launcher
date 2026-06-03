package com.micomposed.launcher.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.UserManager
import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.LauncherAppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PackageRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val packageManager: PackageManager = context.packageManager
        private val _apps = MutableStateFlow<List<LauncherAppInfo>>(emptyList())
        val apps: StateFlow<List<LauncherAppInfo>> = _apps.asStateFlow()

        suspend fun refresh() =
            withContext(Dispatchers.IO) {
                val launcherIntent =
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val activities =
                    packageManager.queryIntentActivities(
                        launcherIntent,
                        PackageManager.MATCH_DEFAULT_ONLY,
                    )
                val launcherApps =
                    activities
                        .mapNotNull { resolveInfo ->
                            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                            val appInfo = activityInfo.applicationInfo ?: return@mapNotNull null
                            val title =
                                resolveInfo.loadLabel(packageManager)?.toString()
                                    ?: activityInfo.packageName
                            LauncherAppInfo(
                                key =
                                    AppKey(
                                        packageName = activityInfo.packageName,
                                        activityClassName = activityInfo.name,
                                    ),
                                title = title,
                                isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                            )
                        }.distinctBy { it.key.componentKey }
                        .sortedBy { it.title.lowercase() }
                _apps.value = launcherApps
            }

        fun launchApp(key: AppKey) {
            val intent =
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(key.packageName, key.activityClassName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
        }

        fun getAppByKey(key: AppKey): LauncherAppInfo? =
            _apps.value.find { it.key.componentKey == key.componentKey }
    }
