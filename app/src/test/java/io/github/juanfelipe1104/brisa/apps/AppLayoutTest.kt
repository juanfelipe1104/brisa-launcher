package io.github.juanfelipe1104.brisa.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLayoutTest {
    private val catalog = listOf("a", "b", "c", "d")
    private fun AppLayout.shown(items: List<String> = catalog) = visible(items) { it }

    @Test fun noPreferencesRespectCatalogOrder() {
        assertEquals(catalog, AppLayout().shown())
    }

    @Test fun moveInBothDirections() {
        val moved = AppLayout().move(catalog, "a", 3)
        assertEquals(listOf("b", "c", "d", "a"), moved.shown())
        assertEquals(catalog, moved.move(catalog, "a", 0).shown())
    }

    @Test fun hidingAndRestoringKeepsTheOriginalSlot() {
        val hidden = AppLayout().hide("b")
        assertEquals(listOf("a", "c", "d"), hidden.shown())
        val moved = hidden.move(catalog, "d", 0)
        assertEquals(listOf("d", "a", "c"), moved.shown())
        assertEquals(listOf("d", "b", "a", "c"), moved.restore("b").shown())
    }

    @Test fun staleDestinationAndMissingAppAreIgnored() {
        val layout = AppLayout().hide("c")
        assertEquals(layout, layout.move(catalog, "c", 1))
        assertEquals(layout, layout.move(catalog, "x", 1))
        assertEquals(layout, layout.move(catalog, "b", 3))
        assertEquals(layout, layout.move(catalog, "b", -1))
    }

    @Test fun installedAndRemovedPackagesReconcileWithStoredOrder() {
        val moved = AppLayout().move(catalog, "d", 0)
        assertEquals(listOf("d", "a", "new"), moved.shown(listOf("new", "a", "d")))
    }

    @Test fun lastHiddenApplicationCanBeRestored() {
        val layout = AppLayout(hidden = catalog.toSet())
        assertEquals(emptyList<String>(), layout.shown())
        assertEquals(listOf("b"), layout.restore("b").shown())
    }
}
