package io.github.juanfelipe1104.brisa.tv

internal data class InputConfig(val alias: String? = null, val hidden: Boolean = false) {
    fun label(input: TvInput) = alias ?: input.name

    fun description(input: TvInput) = if (alias == null) input.name else "$alias · ${input.name}"

    fun rename(input: TvInput, value: String): InputConfig {
        val name = value.trim().replace(Regex("\\s+"), " ")
        if (name.isBlank()) return this
        return copy(alias = name.takeUnless { it == input.name })
    }
}
