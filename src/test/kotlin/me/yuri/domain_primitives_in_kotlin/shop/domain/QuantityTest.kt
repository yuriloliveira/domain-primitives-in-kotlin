package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class QuantityTest {

    @Test
    fun `can be zero, never negative`() {
        assertEquals(0, Quantity(0).value)
        assertEquals(Int.MAX_VALUE, Quantity(Int.MAX_VALUE).value)
        assertFailsWith<IllegalArgumentException> { Quantity(-1) }
    }

    @Test
    fun `is shown as its number`() {
        assertEquals("3", Quantity(3).toString())
    }
}
