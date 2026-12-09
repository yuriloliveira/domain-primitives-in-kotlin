package me.yuri.domain_primitives_in_kotlin.shop.domain

import java.security.MessageDigest

/**
 * A hero's password: letters and spaces only, with at least one word of at least 4 letters (business rule 5).
 * Case-insensitive: `Silver Moon` and `silver moon` are the same password.
 *
 * Never shown: [toString] hides it, and [reveal] is the only way to read it.
 */
@ConsistentCopyVisibility
data class Password private constructor(private val value: String) {
    override fun toString() = "Password(****)"

    /** Compares in constant time, so the response time doesn't tell how much of the password was right. */
    fun matches(other: Password): Boolean = MessageDigest.isEqual(value.toByteArray(), other.value.toByteArray())

    /** Only for storing it in the password book. */
    fun reveal(): String = value

    companion object {
        private const val MAX_LENGTH = 255
        private const val MIN_WORD_LENGTH = 4
        private val FORMAT = Regex("[A-Za-z ]+")

        fun of(raw: String): Password {
            require(raw.length <= MAX_LENGTH) { "A password can have at most $MAX_LENGTH characters" }
            require(FORMAT.matches(raw)) { "A password can only contain letters and spaces" }
            require(raw.split(' ').any { it.length >= MIN_WORD_LENGTH }) {
                "A password must contain at least one word of at least $MIN_WORD_LENGTH letters"
            }
            return Password(raw.lowercase())
        }
    }
}
