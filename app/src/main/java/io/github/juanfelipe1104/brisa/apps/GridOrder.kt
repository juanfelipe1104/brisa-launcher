package io.github.juanfelipe1104.brisa.apps

internal enum class Direction { LEFT, RIGHT, UP, DOWN }

/** The visual order is a draft until finish(true). No preferences or Android views here. */
internal class GridOrder(initial: List<String>, val columns: Int) {
    var items = initial
        private set
    var firstRow = 0
        private set
    private var original = initial
    private var originalRow = 0
    var moving: String? = null
        private set

    fun reveal(index: Int) {
        if (index !in items.indices) return
        val row = index / columns
        firstRow = firstRow.coerceIn(maxOf(0, row - 1), row)
    }

    fun neighbor(index: Int, direction: Direction): Int {
        if (index !in items.indices) return index
        return when (direction) {
            Direction.LEFT -> if (index % columns > 0) index - 1 else index
            Direction.RIGHT -> if (index % columns < columns - 1 && index < items.lastIndex) index + 1 else index
            Direction.UP -> if (index >= columns) index - columns else index
            Direction.DOWN -> if (index / columns < items.lastIndex / columns)
                minOf(index + columns, items.lastIndex) else index
        }
    }

    fun begin(pkg: String): Boolean {
        if (moving != null || items.size < 2 || pkg !in items) return false
        original = items
        originalRow = firstRow
        moving = pkg
        return true
    }

    fun step(direction: Direction) {
        val pkg = moving ?: return
        val from = items.indexOf(pkg)
        val to = neighbor(from, direction)
        if (to == from) return
        items = items.toMutableList().apply {
            removeAt(from)
            add(to, pkg)
        }
        reveal(to)
    }

    fun finish(save: Boolean): Int? {
        val pkg = moving ?: return null
        moving = null
        if (!save) {
            items = original
            firstRow = originalRow
        }
        return if (items == original) null else items.indexOf(pkg)
    }
}
