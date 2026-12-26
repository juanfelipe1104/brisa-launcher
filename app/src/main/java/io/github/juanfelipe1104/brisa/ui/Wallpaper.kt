package io.github.juanfelipe1104.brisa.ui

import android.graphics.BitmapFactory
import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import android.widget.Toast
import io.github.juanfelipe1104.brisa.R
import io.github.juanfelipe1104.brisa.settings.LauncherPreferences
import java.util.concurrent.ExecutorService

internal class Wallpaper(
    private val wallpaper: ImageView,
    private val preferences: LauncherPreferences,
    private val worker: ExecutorService
) {
    private var backgroundId = 0

    fun render() {
        val id = ++backgroundId
        val theme = preferences.theme
        if (theme == LauncherPreferences.AURORA || theme == LauncherPreferences.SUNSET) {
            val colors = if (theme == LauncherPreferences.AURORA) intArrayOf(0xff47cdc7.toInt(), 0xff6547bc.toInt())
                else intArrayOf(0xffffb362.toInt(), 0xffb13577.toInt(), 0xff372574.toInt())
            wallpaper.setImageDrawable(GradientDrawable(GradientDrawable.Orientation.TL_BR, colors))
            return
        }
        val uri = preferences.photo
        val context = wallpaper.context
        worker.execute {
            fun stream() = if (theme == LauncherPreferences.PHOTO && uri != null) context.contentResolver.openInputStream(uri)
                else context.resources.openRawResource(R.drawable.alpes)
            val image = runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true; inSampleSize = 1 }
                stream()?.use { BitmapFactory.decodeStream(it, null, opts) }
                opts.inJustDecodeBounds = false
                while (maxOf(opts.outWidth, opts.outHeight) / opts.inSampleSize > 2048) opts.inSampleSize *= 2
                stream()?.use { BitmapFactory.decodeStream(it, null, opts) }
            }.getOrNull()
            wallpaper.post {
                if (id == backgroundId && !worker.isShutdown) {
                    if (image != null) wallpaper.setImageBitmap(image)
                    else if (theme == LauncherPreferences.PHOTO) {
                        Toast.makeText(wallpaper.context, "No se pudo leer la foto", Toast.LENGTH_SHORT).show()
                        preferences.theme = LauncherPreferences.ALPINE
                        render()
                    }
                }
            }
        }
    }
}
