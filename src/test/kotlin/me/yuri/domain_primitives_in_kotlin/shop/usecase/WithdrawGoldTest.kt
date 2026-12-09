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
        depositGold(ARIA, gold(500))

        val hero = withdrawGold(ARIA, ARIA_PASSWORD, gold(200))

        assertEquals(gold(300), hero.gold)
        assertEquals(hero, getHero(ARIA))
    }

    @Test
    fun `a withdrawal with a wrong password is refused and takes nothing`() {
        depositGold(ARIA, gold(500))

        assertFailsWith<WrongPasswordException> { withdrawGold(ARIA, WRONG_PASSWORD, gold(200)) }

        assertEquals(gold(500), getHero(ARIA).gold)
    }

    @Test
    fun `a hero can't withdraw more gold than they have`() {
        depositGold(ARIA, gold(100))

        assertFailsWith<IllegalArgumentException> { withdrawGold(ARIA, ARIA_PASSWORD, gold(101)) }
    }
}
