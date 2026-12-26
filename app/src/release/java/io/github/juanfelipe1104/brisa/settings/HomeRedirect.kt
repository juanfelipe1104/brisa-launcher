package io.github.juanfelipe1104.brisa.settings

/** Driven only by window-state events, on the main thread. */
internal class HomeRedirect {
    private var lastTime: Long? = null
    private var lastWindow = -1

    fun accept(pkg: String?, screen: String?, eventTime: Long, windowId: Int): Boolean {
        if (pkg != "com.google.android.apps.tv.launcherx" ||
            screen != "com.google.android.apps.tv.launcherx.home.HomeActivity") return false
        // A second Home can put Google TV back on top even during the first transition.
        // Deduplicate only matching timestamps from the same window, without a cooldown.
        if (lastTime == eventTime && lastWindow == windowId) return false
        lastTime = eventTime
        lastWindow = windowId
        return true
    }
}
