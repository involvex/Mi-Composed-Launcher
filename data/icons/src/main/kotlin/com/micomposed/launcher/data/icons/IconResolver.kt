package com.micomposed.launcher.data.icons

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.core.content.ContextCompat
import com.micomposed.launcher.core.model.AppKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconResolver
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val iconOverrideStore: IconOverrideStore,
        private val iconPackLoader: IconPackLoader,
    ) {
        private val _activePackPackage = MutableStateFlow<String?>(null)
        val activePackPackage: StateFlow<String?> = _activePackPackage.asStateFlow()

        fun setActiveIconPack(packageName: String?) {
            _activePackPackage.value = packageName
            iconPackLoader.loadPack(packageName)
        }

        suspend fun resolveIcon(key: AppKey): Drawable? {
            iconOverrideStore.getOverride(key.componentKey)?.let { uri ->
                loadDrawableFromUri(uri)?.let { return it }
            }
            iconPackLoader.getIcon(key.packageName, key.activityClassName)?.let { return it }
            return loadDefaultIcon(key)
        }

        suspend fun setOverride(
            key: AppKey,
            uri: Uri,
        ) {
            iconOverrideStore.setOverride(key.componentKey, uri.toString())
        }

        suspend fun clearOverride(key: AppKey) {
            iconOverrideStore.clearOverride(key.componentKey)
        }

        suspend fun hasOverride(key: AppKey): Boolean = iconOverrideStore.getOverride(key.componentKey) != null

        fun discoverIconPacks(): List<IconPackInfo> = iconPackLoader.discoverInstalledPacks()

        private fun loadDefaultIcon(key: AppKey): Drawable? {
            return try {
                val pm = context.packageManager
                val drawable = pm.getApplicationIcon(key.packageName)
                drawable
            } catch (_: PackageManager.NameNotFoundException) {
                ContextCompat.getDrawable(context, android.R.drawable.sym_def_app_icon)
            }
        }

        private fun loadDrawableFromUri(uriString: String): Drawable? =
            runCatching {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    Drawable.createFromStream(stream, uri.toString())
                }
            }.getOrNull()
    }

data class IconPackInfo(
    val packageName: String,
    val label: String,
)
