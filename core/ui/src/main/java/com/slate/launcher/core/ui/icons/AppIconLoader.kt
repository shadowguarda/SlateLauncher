package com.slate.launcher.core.ui.icons

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.UserManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.slate.launcher.core.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Off-main-thread icon loader with an in-memory LRU bitmap cache.
 * Resolves third-party icon packs, Android 13+ monochrome themed icons, and work-profile badges.
 */
object AppIconLoader {

    private const val MAX_CACHE_ENTRIES = 240
    private val cache = object : LruCache<String, ImageBitmap>(MAX_CACHE_ENTRIES) {}

    fun clearCache() {
        cache.evictAll()
    }

    suspend fun loadIcon(
        context: Context,
        app: AppItem,
        iconPackPackage: String? = null,
        themedMonochrome: Boolean = false,
        themedTintArgb: Int? = null,
        sizePx: Int = 144,
    ): ImageBitmap? {
        val cacheKey = "${app.componentKey}|${iconPackPackage.orEmpty()}|$themedMonochrome|$themedTintArgb"
        cache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            cache.get(cacheKey)?.let { return@withContext it }

            runCatching {
                val drawable = resolveDrawable(
                    context = context,
                    app = app,
                    iconPackPackage = iconPackPackage,
                    themedMonochrome = themedMonochrome,
                    themedTintArgb = themedTintArgb,
                ) ?: return@runCatching null

                val bitmap = drawableToBitmap(drawable, sizePx).asImageBitmap()
                cache.put(cacheKey, bitmap)
                bitmap
            }.getOrNull()
        }
    }

    private fun resolveDrawable(
        context: Context,
        app: AppItem,
        iconPackPackage: String?,
        themedMonochrome: Boolean,
        themedTintArgb: Int?,
    ): Drawable? {
        val overridePack = app.iconOverridePackage ?: iconPackPackage
        if (!overridePack.isNullOrBlank()) {
            IconPackResolver.loadIconFromPack(
                context = context,
                packPackage = overridePack,
                componentPackage = app.packageName,
                componentClass = app.className,
            )?.let { return it }
        }

        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val userHandle = userManager.getUserForSerialNumber(app.userSerialNumber)
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.className)
        }

        val baseDrawable = runCatching {
            if (userHandle != null) {
                launcherApps.resolveActivity(intent, userHandle)
                    ?.getBadgedIcon(context.resources.displayMetrics.densityDpi)
            } else {
                null
            }
        }.getOrNull() ?: runCatching {
            context.packageManager.getApplicationIcon(app.packageName)
        }.getOrNull() ?: return null

        if (themedMonochrome && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            baseDrawable is AdaptiveIconDrawable
        ) {
            baseDrawable.monochrome?.let { mono ->
                val mutated = mono.mutate()
                if (themedTintArgb != null) {
                    mutated.colorFilter = PorterDuffColorFilter(themedTintArgb, PorterDuff.Mode.SRC_IN)
                }
                return mutated
            }
        }

        return baseDrawable
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width == sizePx && drawable.bitmap.height == sizePx
        ) {
            return drawable.bitmap
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
