package com.micomposed.launcher.data.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import org.xmlpull.v1.XmlPullParser
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads icons from common "dashboard" style icon packs:
 * res/xml/appfilter.xml mapping targetPackage/component to drawable name.
 */
@Singleton
class IconPackLoader
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private var packPackage: String? = null
        private val drawableMap = mutableMapOf<String, String>()

        fun loadPack(packageName: String?) {
            drawableMap.clear()
            packPackage = packageName
            if (packageName == null) return
            runCatching {
                val res = context.packageManager.getResourcesForApplication(packageName)
                parseAppFilter(res, packageName)
            }
        }

        fun getIcon(
            packageName: String,
            activityClassName: String,
        ): Drawable? {
            val pack = packPackage ?: return null
            val componentKey = "$packageName/$activityClassName"
            val drawableName =
                drawableMap[componentKey]
                    ?: drawableMap[packageName]
                    ?: return null
            return runCatching {
                val res = context.packageManager.getResourcesForApplication(pack)
                val id = res.getIdentifier(drawableName, "drawable", pack)
                if (id != 0) res.getDrawable(id, null) else null
            }.getOrNull()
        }

        fun discoverInstalledPacks(): List<IconPackInfo> {
            val intent = Intent("com.novalauncher.THEME")
            val packs =
                context.packageManager.queryIntentActivities(intent, PackageManager.GET_META_DATA)
            return packs.mapNotNull { resolve ->
                val pkg = resolve.activityInfo?.applicationInfo?.packageName ?: return@mapNotNull null
                val label = resolve.loadLabel(context.packageManager)?.toString() ?: pkg
                IconPackInfo(pkg, label)
            }.distinctBy { it.packageName }
        }

        private fun parseAppFilter(
            res: Resources,
            packPackage: String,
        ) {
            val xmlId = res.getIdentifier("appfilter", "xml", packPackage)
            if (xmlId == 0) return
            val parser = res.getXml(xmlId)
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    if (component != null && drawable != null) {
                        val normalized = component.removePrefix("ComponentInfo{").removeSuffix("}")
                        drawableMap[normalized] = drawable
                        val pkg = normalized.substringBefore("/")
                        if (!drawableMap.containsKey(pkg)) {
                            drawableMap[pkg] = drawable
                        }
                    }
                }
                event = parser.next()
            }
        }
    }
