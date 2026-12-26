package io.github.juanfelipe1104.brisa.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRedirectTest {
    private val policy = HomeRedirect()
    private val pkg = "com.google.android.apps.tv.launcherx"
    private val home = "$pkg.home.HomeActivity"

    @Test fun firstHomeOpensImmediately() {
        assertTrue(policy.accept(pkg, home, 0, 7))
    }

    @Test fun otherWindowsAreIgnored() {
        assertFalse(policy.accept(pkg, "$pkg.SettingsActivity", 10, 7))
        assertFalse(policy.accept("com.google.android.tungsten.setupwraith", home, 20, 7))
        assertFalse(policy.accept("io.github.juanfelipe1104.brisa", home, 30, 7))
        assertFalse(policy.accept(null, null, 40, 7))
        assertTrue(policy.accept(pkg, home, 50, 7))
    }

    @Test fun rapidPressesIncludingLastHomeAreAccepted() {
        for (time in listOf(1000L, 1080L, 1170L, 1260L, 1330L)) {
            assertTrue(policy.accept(pkg, home, time, 7))
        }
    }

    @Test fun duplicateDoesNotBlockNextEvent() {
        assertTrue(policy.accept(pkg, home, 1000, 7))
        assertFalse(policy.accept(pkg, home, 1000, 7))
        assertTrue(policy.accept(pkg, home, 1001, 7))
    }

    @Test fun differentWindowWithSameTimestampIsAccepted() {
        assertTrue(policy.accept(pkg, home, 1000, 7))
        assertTrue(policy.accept(pkg, home, 1000, 8))
    }
}
