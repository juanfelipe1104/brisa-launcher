package io.github.juanfelipe1104.brisa.apps

/** Only package names are persisted. Newly discovered apps retain the catalog order. */
internal data class AppLayout(
    val order: List<String> = emptyList(),
    val hidden: Set<String> = emptySet()
) {
    fun <T> visible(catalog: List<T>, packageOf: (T) -> String): List<T> {
        val rank = order.withIndex().associate { it.value to it.index }
        return catalog.filterNot { packageOf(it) in hidden }
            .sortedBy { rank[packageOf(it)] ?: Int.MAX_VALUE }
    }

    /** Move between visible slots, preserving hidden apps' original positions. */
    fun move(catalog: List<String>, pkg: String, destination: Int): AppLayout {
        val slots = visible(catalog) { it }.toMutableList()
        if (destination !in slots.indices || !slots.remove(pkg)) return this
        slots.add(destination, pkg)
        val iterator = slots.iterator()
        val all = copy(hidden = emptySet()).visible(catalog) { it }
        return copy(order = all.map { if (it in hidden) it else iterator.next() })
    }

    fun hide(pkg: String) = copy(hidden = hidden + pkg)
    fun restore(pkg: String) = copy(hidden = hidden - pkg)
}
