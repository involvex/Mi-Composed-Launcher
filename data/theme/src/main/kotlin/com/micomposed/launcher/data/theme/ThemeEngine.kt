package com.micomposed.launcher.data.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.micomposed.launcher.core.model.ThemePackV1
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.File
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeEngine
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val json = Json { ignoreUnknownKeys = true }
        private val themesRoot: File = File(context.filesDir, "themes").apply { mkdirs() }
        private val _activeTheme = MutableStateFlow<ThemePackV1?>(null)
        val activeTheme: StateFlow<ThemePackV1?> = _activeTheme.asStateFlow()
        private val _themeWallpaperFile = MutableStateFlow<File?>(null)
        val themeWallpaperFile: StateFlow<File?> = _themeWallpaperFile.asStateFlow()
        private val _useDynamicColor = MutableStateFlow(true)
        val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

        fun setDynamicColor(enabled: Boolean) {
            _useDynamicColor.value = enabled
        }

        fun importThemeFromJson(input: InputStream): Result<ThemePackV1> =
            runCatching {
                val text = input.bufferedReader().readText()
                val theme = json.decodeFromString<ThemePackV1>(text)
                _activeTheme.value = theme
                theme
            }

        fun importThemeFromJsonString(text: String): Result<ThemePackV1> =
            runCatching {
                val theme = json.decodeFromString<ThemePackV1>(text)
                _activeTheme.value = theme
                theme
            }

        fun importThemeFromZip(input: InputStream): Result<ThemePackV1> =
            runCatching {
                val bundle = ThemeZipImporter.importZip(input, themesRoot)
                _activeTheme.value = bundle.theme
                _themeWallpaperFile.value = bundle.wallpaperFile
                bundle.theme
            }

        fun clearImportedTheme() {
            _activeTheme.value = null
            _themeWallpaperFile.value = null
        }

        fun themeWallpaperFileForActiveTheme(): File? = _themeWallpaperFile.value

        fun exportActiveThemeJson(): String? {
            val theme = _activeTheme.value ?: return null
            return json.encodeToString(ThemePackV1.serializer(), theme)
        }

        @Composable
        fun resolveColorScheme(
            darkTheme: Boolean,
            importedTheme: ThemePackV1? = _activeTheme.value,
            useDynamic: Boolean = _useDynamicColor.value,
        ): ColorScheme {
            val theme = importedTheme
            val dynamic = useDynamic
            if (dynamic && theme == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                return resolveDynamicScheme(darkTheme)
            }
            if (theme != null) {
                return theme.toColorScheme(darkTheme)
            }
            return if (darkTheme) darkColorScheme() else lightColorScheme()
        }

        @RequiresApi(Build.VERSION_CODES.S)
        private fun resolveDynamicScheme(darkTheme: Boolean): ColorScheme =
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }

        private fun ThemePackV1.toColorScheme(darkTheme: Boolean): ColorScheme {
            val base =
                if (darkTheme) {
                    darkColorScheme()
                } else {
                    lightColorScheme()
                }
            return base.copy(
                primary = Color(primary),
                onPrimary = Color(onPrimary),
                secondary = Color(secondary),
                onSecondary = Color(onSecondary),
                background = Color(background),
                onBackground = Color(onBackground),
                surface = Color(surface),
                onSurface = Color(onSurface),
            )
        }

        companion object {
            val BUILT_IN_DARK =
                ThemePackV1(
                    id = "builtin_dark",
                    name = "Dark",
                    primary = 0xFFBB86FC,
                    onPrimary = 0xFF000000,
                    secondary = 0xFF03DAC6,
                    onSecondary = 0xFF000000,
                    background = 0xFF121212,
                    onBackground = 0xFFFFFFFF,
                    surface = 0xFF1E1E1E,
                    onSurface = 0xFFFFFFFF,
                    dockAlpha = 0.9f,
                )
            val BUILT_IN_LIGHT =
                ThemePackV1(
                    id = "builtin_light",
                    name = "Light",
                    primary = 0xFF6200EE,
                    onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF03DAC6,
                    onSecondary = 0xFF000000,
                    background = 0xFFFFFBFE,
                    onBackground = 0xFF1C1B1F,
                    surface = 0xFFFFFBFE,
                    onSurface = 0xFF1C1B1F,
                    dockAlpha = 0.85f,
                )
        }
    }
