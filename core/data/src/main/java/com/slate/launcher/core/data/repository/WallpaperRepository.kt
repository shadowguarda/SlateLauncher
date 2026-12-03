package com.slate.launcher.core.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages Slate's in-app custom wallpaper image strictly inside app-private storage.
 * Never calls WallpaperManager.setBitmap() so the device's system wallpaper stays untouched.
 */
@Singleton
class WallpaperRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val wallpaperFile: File
        get() = File(context.filesDir, "slate_in_app_wallpaper.jpg")

    suspend fun saveInAppWallpaperFromUri(uri: Uri, maxDimension: Int = 1920): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }

                var sampleSize = 1
                while (
                    bounds.outWidth / sampleSize > maxDimension ||
                    bounds.outHeight / sampleSize > maxDimension
                ) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null

                FileOutputStream(wallpaperFile).use { out ->
                    decoded.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                decoded.recycle()
                wallpaperFile.absolutePath
            }.getOrNull()
        }
}
