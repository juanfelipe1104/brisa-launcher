package io.github.juanfelipe1104.brisa.apps

import org.junit.Assert.*
import org.junit.Test

class GridOrderTest {
    private val catalog = (1..17).map { "pkg$it" }

    @Test fun cancelRestoresBothOrderAndViewport() {
        val grid = GridOrder(catalog, 5)
        grid.reveal(10)
        assertTrue(grid.begin("pkg11"))
        grid.step(Direction.UP)
        grid.step(Direction.UP)
        grid.step(Direction.RIGHT)
        assertEquals(0, grid.firstRow)
        assertEquals("pkg11", grid.items[1])
        assertNull(grid.finish(false))
        assertEquals(catalog, grid.items)
        assertEquals(1, grid.firstRow)
        assertNull(grid.moving)
    }

    @Test fun cannotMoveMissingOrSingleCard() {
        assertFalse(GridOrder(emptyList(), 4).begin("pkg1"))
        assertFalse(GridOrder(catalog.take(1), 5).begin("pkg1"))
        assertFalse(GridOrder(catalog, 6).begin("missing"))
    }

    @Test fun boundariesDoNotWrapOrCreateAChange() {
        val grid = GridOrder(catalog, 5)
        grid.begin("pkg1")
        grid.step(Direction.LEFT)
        grid.step(Direction.UP)
        assertNull(grid.finish(true))
        assertEquals(4, grid.neighbor(4, Direction.RIGHT))
        assertEquals(16, grid.neighbor(16, Direction.DOWN))
        assertEquals(16, grid.neighbor(16, Direction.RIGHT))
    }

    @Test fun movesToLastAvailableCardInPartialRow() {
        val grid = GridOrder(catalog, 5)
        grid.reveal(14)
        grid.begin("pkg15")
        grid.step(Direction.DOWN)
        assertEquals("pkg15", grid.items.last())
        assertEquals(2, grid.firstRow)
        assertEquals(16, grid.finish(true))
        assertNull(grid.finish(true))
    }

    @Test fun repeatedStepsMatchSavedLayoutWithHiddenApps() {
        val layout = AppLayout(hidden = setOf("pkg3", "pkg10"))
        for (columns in 4..6) {
            val grid = GridOrder(layout.visible(catalog) { it }, columns)
            grid.begin("pkg1")
            grid.step(Direction.RIGHT)
            grid.step(Direction.DOWN)
            grid.step(Direction.DOWN)
            grid.step(Direction.LEFT)
            val index = requireNotNull(grid.finish(true))
            val saved = layout.move(catalog, "pkg1", index)
            assertEquals(grid.items, saved.visible(catalog) { it })
            assertEquals(layout.hidden, saved.hidden)
            assertTrue(grid.begin("pkg1"))
            grid.step(Direction.UP)
            grid.finish(false)
            assertEquals(grid.items, saved.visible(catalog) { it })
        }
    }

    @Test fun viewportAlwaysIncludesFocusedRow() {
        for (columns in 4..6) {
            val grid = GridOrder(catalog, columns)
            for (index in catalog.indices + catalog.indices.reversed()) {
                grid.reveal(index)
                assertTrue(index / columns - grid.firstRow in 0..1)
                assertTrue(grid.firstRow in 0..(catalog.lastIndex / columns - 1))
            }
        }
    }
}
