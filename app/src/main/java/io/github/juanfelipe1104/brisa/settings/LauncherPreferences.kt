package io.github.juanfelipe1104.brisa.settings

import android.content.Context
import android.net.Uri

internal class LauncherPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("brisa", Context.MODE_PRIVATE)

    var columns: Int
        get() = prefs.getInt("columns", 5).coerceIn(4, 6)
        set(value) { prefs.edit().putInt("columns", value.coerceIn(4, 6)).apply() }

    var theme: Int
        get() = prefs.getInt("theme", ALPINE)
        set(value) { prefs.edit().putInt("theme", value).apply() }

    val photo: Uri? get() = prefs.getString("photo", null)?.let(Uri::parse)

    fun selectPhoto(uri: Uri) {
        prefs.edit().putString("photo", uri.toString()).putInt("theme", PHOTO).apply()
    }

    // Persisted values from 0.1.1. Keep these stable across upgrades.
    companion object {
        const val ALPINE = 0
        const val AURORA = 1
        const val SUNSET = 2
        const val PHOTO = 3
    }
}
