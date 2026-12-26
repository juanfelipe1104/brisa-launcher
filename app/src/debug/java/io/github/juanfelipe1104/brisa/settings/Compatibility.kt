package io.github.juanfelipe1104.brisa.settings

import android.app.Activity

// Dev never registers a service or redirects the remote.
internal object Compatibility {
    val active = false
    val option: String? = null
    fun show(@Suppress("UNUSED_PARAMETER") activity: Activity) = Unit
}
