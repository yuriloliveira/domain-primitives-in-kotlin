package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PasswordTest {

    @Test
    fun `accepts letters and spaces, with at least one word of at least 4 letters`() {
        listOf("moon", "silver moon", "a b moon", " moon ", "x".repeat(255)).forEach { Password.of(it) }
    }

    @Test
    fun `rejects anything else, without repeating it`() {
        listOf("", "moo", "a b c", "s3cret", "silver-moon", "silver\tmoon", "x".repeat(256)).forEach { raw ->
            val error = assertFailsWith<IllegalArgumentException>(raw) { Password.of(raw) }
            assertFalse(raw.isNotEmpty() && error.message.orEmpty().contains(raw), raw)
        }
    }

    @Test
    fun `is case-insensitive`() {
        assertTrue(Password.of("Silver MOON").matches(Password.of("silver moon")))
        assertEquals(Password.of("Silver MOON"), Password.of("silver moon"))
        assertFalse(Password.of("silver moon").matches(Password.of("silver moons")))
    }

    @Test
    fun `never shows its value`() {
        val password = Password.of("silver moon")

        assertEquals("Password(****)", password.toString())
        assertFalse(listOf(password).toString().contains("silver"))
        assertFalse(Holder(password).toString().contains("silver"))
        assertEquals("silver moon", password.reveal())
    }

    private data class Holder(val password: Password)
}
