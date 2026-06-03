package com.micomposed.launcher.feature.home.gesture

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.GestureAction
import com.micomposed.launcher.core.model.GestureMap

fun Modifier.homeScreenGestures(
    enabled: Boolean,
    gestureMap: GestureMap,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onDoubleTap: () -> Unit,
): Modifier =
    composed {
        if (!enabled) return@composed this
        val density = LocalDensity.current
        val swipeThresholdPx = with(density) { 72.dp.toPx() }
        var lastTapMs by remember { mutableLongStateOf(0L) }
        val doubleTapWindowMs = 320L

        pointerInput(gestureMap, enabled) {
            detectTapGestures(
                onDoubleTap = {
                    if (gestureMap.doubleTap != GestureAction.None) {
                        onDoubleTap()
                    }
                },
                onTap = {
                    val now = System.currentTimeMillis()
                    if (gestureMap.doubleTap != GestureAction.None &&
                        now - lastTapMs < doubleTapWindowMs
                    ) {
                        onDoubleTap()
                    }
                    lastTapMs = now
                },
            )
        }.pointerInput(gestureMap, enabled) {
            var totalVertical = 0f
            detectVerticalDragGestures(
                onDragStart = { totalVertical = 0f },
                onVerticalDrag = { _, dragAmount ->
                    totalVertical += dragAmount
                },
                onDragEnd = {
                    when {
                        totalVertical <= -swipeThresholdPx &&
                            gestureMap.swipeUp == GestureAction.AppDrawer -> onSwipeUp()
                        totalVertical >= swipeThresholdPx -> {
                            when (gestureMap.swipeDown) {
                                GestureAction.AppDrawer -> onSwipeUp()
                                GestureAction.OpenSettings -> onSwipeDown()
                                else -> Unit
                            }
                        }
                    }
                    totalVertical = 0f
                },
                onDragCancel = { totalVertical = 0f },
            )
        }
    }
