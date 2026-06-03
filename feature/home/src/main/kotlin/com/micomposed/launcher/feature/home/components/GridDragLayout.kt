package com.micomposed.launcher.feature.home.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

data class GridLayoutMetrics(
    val bounds: Rect,
    val cellWidthPx: Float,
    val cellHeightPx: Float,
    val columns: Int,
    val rows: Int,
) {
    fun cellAt(position: Offset): Pair<Int, Int>? {
        if (!bounds.contains(position)) return null
        val localX = position.x - bounds.left
        val localY = position.y - bounds.top
        val col = (localX / cellWidthPx).toInt().coerceIn(0, columns - 1)
        val row = (localY / cellHeightPx).toInt().coerceIn(0, rows - 1)
        return col to row
    }
}
