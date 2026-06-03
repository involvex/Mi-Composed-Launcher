package com.micomposed.launcher.feature.home.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File

@Composable
fun WallpaperBackground(
    wallpaperUri: String?,
    themeWallpaperFile: File?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    Box(modifier = modifier.fillMaxSize()) {
        when {
            !wallpaperUri.isNullOrBlank() -> {
                AsyncImage(
                    model =
                        ImageRequest.Builder(context)
                            .data(Uri.parse(wallpaperUri))
                            .crossfade(true)
                            .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.35f)),
                )
            }
            themeWallpaperFile != null && themeWallpaperFile.isFile -> {
                AsyncImage(
                    model =
                        ImageRequest.Builder(context)
                            .data(themeWallpaperFile)
                            .crossfade(true)
                            .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.35f)),
                )
            }
            else -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                            MaterialTheme.colorScheme.background,
                                        ),
                                ),
                            ),
                )
            }
        }
        content()
    }
}
