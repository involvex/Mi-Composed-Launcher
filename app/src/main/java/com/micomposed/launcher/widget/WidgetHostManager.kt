package com.micomposed.launcher.widget

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetHostManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val host = AppWidgetHost(context, HOST_ID)
        private var bindActivity: ComponentActivity? = null
        private var pendingBindId: Int? = null
        private var onBindComplete: ((Int, AppWidgetProviderInfo) -> Unit)? = null

        fun attachActivity(activity: ComponentActivity) {
            bindActivity = activity
            host.startListening()
        }

        fun detachActivity() {
            host.stopListening()
            bindActivity = null
        }

        fun createWidgetView(appWidgetId: Int): AppWidgetHostView? {
            val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId) ?: return null
            return host.createView(context, appWidgetId, info)
        }

        fun allocateWidgetId(): Int = host.allocateAppWidgetId()

        fun deleteWidgetId(appWidgetId: Int) {
            host.deleteAppWidgetId(appWidgetId)
        }

        fun requestBindWidget(
            activity: ComponentActivity,
            appWidgetId: Int,
            info: AppWidgetProviderInfo,
            onComplete: (Int, AppWidgetProviderInfo) -> Unit,
        ) {
            val manager = AppWidgetManager.getInstance(context)
            if (manager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)) {
                onComplete(appWidgetId, info)
                return
            }
            pendingBindId = appWidgetId
            onBindComplete = onComplete
            val intent =
                Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                }
            @Suppress("DEPRECATION")
            activity.startActivityForResult(intent, REQUEST_BIND_APPWIDGET)
        }

        fun onBindResult(
            resultCode: Int,
            data: Intent?,
        ) {
            val widgetId = pendingBindId ?: return
            val callback = onBindComplete
            pendingBindId = null
            onBindComplete = null
            if (resultCode == Activity.RESULT_OK) {
                val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId)
                if (info != null && callback != null) {
                    callback(widgetId, info)
                }
            } else {
                deleteWidgetId(widgetId)
            }
        }

        fun pickWidget(activity: ComponentActivity, onPicked: (Int, AppWidgetProviderInfo) -> Unit) {
            val appWidgetId = allocateWidgetId()
            val pickIntent =
                Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                }
            activity.startActivityForResult(pickIntent, REQUEST_PICK_APPWIDGET)
            pendingBindId = appWidgetId
            onBindComplete = onPicked
        }

        companion object {
            const val HOST_ID = 1024
            const val REQUEST_BIND_APPWIDGET = 1001
            const val REQUEST_PICK_APPWIDGET = 1002
        }
    }
