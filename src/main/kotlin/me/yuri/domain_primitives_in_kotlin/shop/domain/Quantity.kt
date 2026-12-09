package me.yuri.domain_primitives_in_kotlin.shop.domain

/** A number of items, such as in a purchase or an inventory. Never negative (business rule 3). */
@JvmInline
value class Quantity(val value: Int) {
    init {
        require(value >= 0) { "A quantity of items can never be negative" }
    }

    override fun toString() = value.toString()
}
