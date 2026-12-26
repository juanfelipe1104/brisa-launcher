package io.github.juanfelipe1104.brisa.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputConfigTest {
    private val port = TvInput("hdmi:port1", "HDMI 1") {}

    @Test fun defaultUsesSystemLabel() {
        assertEquals("HDMI 1", InputConfig().label(port))
    }

    @Test fun renameNormalizesWhitespaceAndKeepsSourceVisibleInMenu() {
        val config = InputConfig().rename(port, "  Salón   PC  ")
        assertEquals("Salón PC", config.label(port))
        assertEquals("Salón PC · HDMI 1", config.description(port))
    }

    @Test fun blankDoesNotEraseAlias() {
        val config = InputConfig("PC")
        assertEquals(config, config.rename(port, "   "))
    }

    @Test fun originalNameClearsOverride() {
        assertNull(InputConfig("PC").rename(port, " HDMI 1 ").alias)
    }

    @Test fun hideAndRestorePreserveName() {
        val hidden = InputConfig("PC").copy(hidden = true)
        assertEquals("PC", hidden.copy(hidden = false).label(port))
    }
}
