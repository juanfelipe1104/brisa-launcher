package io.github.juanfelipe1104.brisa.apps


internal object AppOrder {
    private val favorites = listOf("com.netflix.ninja", "com.amazon.amazonvideo.livingroom",
        "com.disney.disneyplus", "com.wbd.stream", "com.google.android.youtube.tv",
        "com.apple.atve.androidtv.appletv", "com.skyshowtime.skyshowtime.google",
        "com.rtve.androidtv", "com.antena3.atresplayer.tv", "com.phlox.tvwebbrowser")

    fun <T> arrange(items: List<T>, self: String, packageOf: (T) -> String): List<T> =
        items.filterNot { packageOf(it) == self || packageOf(it) == "io.github.juanfelipe1104.brisa" }
            .distinctBy(packageOf)
            .sortedWith(compareBy<T> {
                favorites.indexOf(packageOf(it)).let { rank -> if (rank < 0) Int.MAX_VALUE else rank }
            }.thenBy(packageOf))
}
