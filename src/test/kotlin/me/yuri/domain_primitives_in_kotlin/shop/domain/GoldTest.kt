package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class GoldTest {

    @Test
    fun `can be zero, never negative`() {
        assertEquals(Gold.ZERO, Gold(0))
        assertEquals(Int.MAX_VALUE, Gold(Int.MAX_VALUE).value)
        assertFailsWith<IllegalArgumentException> { Gold(-1) }
    }

    @Test
    fun `a price times a quantity is the total`() {
        assertEquals(Gold(150), Gold(50) * Quantity(3))
        assertEquals(Gold.ZERO, Gold(50) * Quantity(0))
    }

    @Test
    fun `a total that doesn't fit is refused instead of overflowing`() {
        assertFailsWith<IllegalArgumentException> { Gold(5000) * Quantity(99_999_999) }
    }

    @Test
    fun `is shown as its amount`() {
        assertEquals("50", Gold(50).toString())
    }
}
