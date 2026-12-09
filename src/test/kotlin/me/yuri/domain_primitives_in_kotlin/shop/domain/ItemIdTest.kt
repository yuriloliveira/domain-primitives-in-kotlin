package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class ItemIdTest {

    @Test
    fun `accepts letters, numbers and hyphens`() {
        listOf("healing-potion", "Potion2", "-", "a".repeat(100)).forEach { assertEquals(it, ItemId(it).value) }
    }

    @Test
    fun `rejects anything else, without repeating it`() {
        listOf("", "healing potion", "../../etc/passwd", "potion;DROP", "é", "a".repeat(101)).forEach { raw ->
            val error = assertFailsWith<IllegalArgumentException>(raw) { ItemId(raw) }
            assertFalse(raw.isNotEmpty() && error.message.orEmpty().contains(raw), raw)
        }
    }
}
