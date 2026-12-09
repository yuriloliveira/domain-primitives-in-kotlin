package me.yuri.domain_primitives_in_kotlin.shop.domain

/** Identifies an item of the catalog: letters, numbers and hyphens only (business rule 4). */
@JvmInline
value class ItemId(val value: String) {
    init {
        require(value.length <= MAX_LENGTH) { "An item id can have at most $MAX_LENGTH characters" }
        require(FORMAT.matches(value)) { "An item id can only contain letters, numbers and hyphens" }
    }

    override fun toString() = value

    private companion object {
        const val MAX_LENGTH = 100
        val FORMAT = Regex("[A-Za-z0-9-]+")
    }
}
