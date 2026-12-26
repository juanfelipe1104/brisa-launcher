package io.github.juanfelipe1104.brisa.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppOrderTest {
    private val release = "io.github.juanfelipe1104.brisa"
    private val debug = "$release.dev"
    private fun ordered(vararg packages: String) =
        AppOrder.arrange(packages.toList(), debug) { it }

    @Test fun excludesCurrentLauncherAndStableBuild() {
        assertEquals(listOf("other"), ordered(debug, "other", release))
    }

    @Test fun keepsFirstActivityForDuplicatePackages() {
        val entries = listOf("app" to "First", "app" to "Second")
        assertEquals(listOf(entries.first()), AppOrder.arrange(entries, debug) { it.first })
    }

    @Test fun favoritesPrecedeOtherPackagesInOriginalOrder() {
        val netflix = "com.netflix.ninja"
        val prime = "com.amazon.amazonvideo.livingroom"
        assertEquals(listOf(netflix, prime, "a", "z"), ordered("z", prime, "a", netflix))
    }

    @Test fun handlesEmptyCatalog() {
        assertEquals(emptyList<String>(), ordered())
    }
}
