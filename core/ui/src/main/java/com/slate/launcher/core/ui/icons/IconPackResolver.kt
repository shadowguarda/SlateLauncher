package com.slate.launcher.core.ui.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

data class InstalledIconPack(
    val packageName: String,
    val label: String,
)

/**
 * Discovers third-party icon packs (ADW, Nova, Go Launcher formats) and resolves
 * component mappings from `appfilter.xml`.
 */
object IconPackResolver {

    private val ICON_PACK_ACTIONS = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.gau.go.launcherex.theme",
    )

    private val appFilterCache = ConcurrentHashMap<String, Map<String, String>>()

    suspend fun getInstalledIconPacks(context: Context): List<InstalledIconPack> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val seen = LinkedHashMap<String, InstalledIconPack>()
            for (action in ICON_PACK_ACTIONS) {
                val resolved = runCatching {
                    pm.queryIntentActivities(Intent(action), PackageManager.MATCH_DEFAULT_ONLY)
                }.getOrDefault(emptyList())
                for (info in resolved) {
                    val pkg = info.activityInfo?.packageName ?: continue
                    if (pkg !in seen) {
                        val label = info.loadLabel(pm)?.toString() ?: pkg
                        seen[pkg] = InstalledIconPack(pkg, label)
                    }
                }
            }
            seen.values.sortedBy { it.label.lowercase() }
        }

    fun loadIconFromPack(
        context: Context,
        packPackage: String,
        componentPackage: String,
        componentClass: String,
    ): Drawable? {
        val packRes = runCatching {
            context.packageManager.getResourcesForApplication(packPackage)
        }.getOrNull() ?: return null

        val mapping = appFilterCache.getOrPut(packPackage) {
            parseAppFilter(packRes, packPackage)
        }

        val componentKey = "ComponentInfo{$componentPackage/$componentClass}"
        val drawableName = mapping[componentKey] ?: return null
        val resId = packRes.getIdentifier(drawableName, "drawable", packPackage)
        if (resId == 0) return null

        return runCatching {
            ResourcesCompat.getDrawable(packRes, resId, null)
        }.getOrNull()
    }

    private fun parseAppFilter(res: Resources, packPackage: String): Map<String, String> {
        val result = HashMap<String, String>()
        val xmlResId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                res.getXml(xmlResId).use { parser ->
                    readXmlMapping(parser, result)
                }
            }
        }
        return result
    }

    private fun readXmlMapping(parser: XmlPullParser, out: MutableMap<String, String>) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    out[component] = drawable
                }
            }
            eventType = parser.next()
        }
    }
}
