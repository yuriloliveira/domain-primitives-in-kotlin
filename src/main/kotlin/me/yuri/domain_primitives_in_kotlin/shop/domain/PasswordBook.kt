package me.yuri.domain_primitives_in_kotlin.shop.domain

import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Component
import java.security.MessageDigest

/** A purchase gave a password that doesn't match the one in the [PasswordBook]. */
class WrongPasswordException(heroName: String) : RuntimeException("Wrong password for hero $heroName")

/**
 * Keeps the password of every hero. A hero must give their password to make a purchase.
 *
 * The first purchase of a hero who has no password yet registers the password it gives;
 * every later purchase must give the same one.
 *
 * Passwords are stored as plain text for now.
 */
@Component
class PasswordBook(private val repository: ShopRepository) {

    /**
     * Registers [password] if the hero has none yet, otherwise checks it against the one in the book.
     * The hero must already be stored. Throws [WrongPasswordException] if it doesn't match.
     */
    fun checkOrRegister(heroName: String, password: String) {
        require(password.isNotBlank()) { "A password is required" }

        repository.registerPasswordIfMissing(heroName, password)
        val stored = checkNotNull(repository.findPassword(heroName))

        // Compares in constant time, so the response time doesn't tell how much of the password was right.
        if (!MessageDigest.isEqual(stored.toByteArray(), password.toByteArray())) {
            throw WrongPasswordException(heroName)
        }
    }
}
