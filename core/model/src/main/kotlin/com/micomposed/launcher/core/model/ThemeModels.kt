package com.micomposed.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ThemePackV1(
    val id: String,
    val name: String,
    val version: Int = 1,
    val primary: Long,
    val onPrimary: Long,
    val secondary: Long,
    val onSecondary: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val dockAlpha: Float = 0.85f,
    val iconMask: String = "squircle",
    val fontScale: Float = 1f,
    val gridDefaults: GridSpec = GridSpec(),
)

@Serializable
data class IconOverride(
    val componentKey: String,
    val uri: String,
)
