package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class OrderIdTest {

    @Test
    fun `is the day and the group`() {
        assertEquals("2026-12-01-guild-supplies", OrderId.of("2026-12-01-guild-supplies").value)
        assertEquals("2028-02-29-a", OrderId.of("2028-02-29-a").value)
    }

    @Test
    fun `the group is case-insensitive, so it can't be bypassed`() {
        assertEquals(OrderId.of("2026-12-01-guild-supplies"), OrderId.of("2026-12-01-Guild-SUPPLIES"))
    }

    @Test
    fun `rejects anything else, without repeating it`() {
        listOf(
            "", "potion-traders", "2031-01-07", "2031-01-07-", "2031-01-07--guild", "2026-13-01-guild",
            "2027-02-29-guild", "26-12-01-guild", "2031-01-07-guild supplies", "2031-01-07-<guild>",
            "2031-01-07-" + "g".repeat(40),
        ).forEach { raw ->
            val error = assertFailsWith<IllegalArgumentException>(raw) { OrderId.of(raw) }
            // The message shows a valid example; only the rest of it must not repeat the input.
            val message = error.message.orEmpty().replace("2026-12-01-guild-supplies", "")
            assertFalse(raw.isNotEmpty() && message.contains(raw), raw)
        }
    }
}
