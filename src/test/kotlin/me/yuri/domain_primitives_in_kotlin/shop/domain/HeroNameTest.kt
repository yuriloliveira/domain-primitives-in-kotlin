package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class HeroNameTest {

    @Test
    fun `accepts letters only, at least 3 of them`() {
        assertEquals("Ana", HeroName.of("Ana").value)
        assertEquals("A".repeat(100), HeroName.of("a".repeat(100)).value.uppercase())
    }

    @Test
    fun `is case-insensitive, always shown with a capital first letter`() {
        assertEquals(HeroName.of("Aria"), HeroName.of("aria"))
        assertEquals(HeroName.of("Aria"), HeroName.of("ARIA"))
        assertEquals("Aria", HeroName.of("aRIA").toString())
    }

    @Test
    fun `rejects anything else, without repeating it`() {
        listOf("", "Al", "Aria1", "Aria Moon", "Ária", "<script>", "a".repeat(101)).forEach { raw ->
            val error = assertFailsWith<IllegalArgumentException>(raw) { HeroName.of(raw) }
            assertFalse(raw.isNotEmpty() && error.message.orEmpty().contains(raw), raw)
        }
    }
}
