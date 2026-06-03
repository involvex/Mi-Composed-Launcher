package com.micomposed.launcher.feature.home.widget

import android.appwidget.AppWidgetHostView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun LauncherWidgetHostView(
    hostView: AppWidgetHostView?,
    modifier: Modifier = Modifier,
) {
    if (hostView != null) {
        AndroidView(
            factory = { hostView },
            modifier = modifier,
        )
    }
}
