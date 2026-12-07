package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.WrongPasswordException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's changes
class WithdrawGoldTest(
    @Autowired private val withdrawGold: WithdrawGold,
    @Autowired private val depositGold: DepositGold,
    @Autowired private val getHero: GetHero,
) {

    @Test
    fun `a withdrawal takes gold out with the hero's password`() {
        depositGold("Aria", 500)

        val hero = withdrawGold("Aria", ARIA_PASSWORD, 200)

        assertEquals(300, hero.gold)
        assertEquals(hero, getHero("Aria"))
    }

    @Test
    fun `a withdrawal with a wrong password is refused and takes nothing`() {
        depositGold("Aria", 500)

        assertFailsWith<WrongPasswordException> { withdrawGold("Aria", "guessing", 200) }

        assertEquals(500, getHero("Aria").gold)
    }
}
