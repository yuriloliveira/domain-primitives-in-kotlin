package me.yuri.domain_primitives_in_kotlin.shop.domain

/** An amount of gold, such as a hero's balance, a price or a total. Never negative (business rule 3). */
@JvmInline
value class Gold(val value: Int) {
    init {
        require(value >= 0) { "An amount of gold can never be negative" }
    }

    /** The total price of [quantity] items that cost this much each. Fails instead of overflowing. */
    operator fun times(quantity: Quantity): Gold =
        try {
            Gold(Math.multiplyExact(value, quantity.value))
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("An amount of gold can be at most ${Int.MAX_VALUE}")
        }

    override fun toString() = value.toString()

    companion object {
        val ZERO = Gold(0)
    }
}
