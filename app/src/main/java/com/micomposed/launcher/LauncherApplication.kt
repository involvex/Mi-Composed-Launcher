package com.micomposed.launcher

import android.app.Application
import com.micomposed.launcher.data.apps.PackageChangeNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LauncherApplication : Application() {
    @Inject lateinit var packageChangeNotifier: PackageChangeNotifier

    override fun onCreate() {
        super.onCreate()
        if (::packageChangeNotifier.isInitialized) {
            packageChangeNotifier.register()
        }
    }
}
