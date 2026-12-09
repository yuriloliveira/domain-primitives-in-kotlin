package me.yuri.domain_primitives_in_kotlin.shop.domain

/**
 * The name a hero chose: letters only, at least 3 of them (business rule 1).
 * Case-insensitive: `aria`, `ARIA` and `Aria` are the same hero, always stored and shown as `Aria`.
 */
@ConsistentCopyVisibility
data class HeroName private constructor(val value: String) {
    override fun toString() = value

    companion object {
        private const val MAX_LENGTH = 100
        private val FORMAT = Regex("[A-Za-z]{3,}")

        fun of(raw: String): HeroName {
            require(raw.length <= MAX_LENGTH) { "A hero name can have at most $MAX_LENGTH letters" }
            require(FORMAT.matches(raw)) { "A hero name can only contain letters and must have at least 3 letters" }
            return HeroName(raw.lowercase().replaceFirstChar { it.titlecase() })
        }
    }
}