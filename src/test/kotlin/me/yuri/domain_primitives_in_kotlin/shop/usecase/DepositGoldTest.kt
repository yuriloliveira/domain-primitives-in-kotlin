package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's changes
class DepositGoldTest(
    @Autowired private val depositGold: DepositGold,
    @Autowired private val getHero: GetHero,
) {

    @Test
    fun `a deposit adds gold and stores a new hero, without needing a password`() {
        depositGold(DAX, gold(500))
        val hero = depositGold(DAX, gold(200))

        assertEquals(Hero(DAX, gold(700), emptyMap()), hero)
        assertEquals(hero, getHero(DAX))
    }

    @Test
    fun `the hero name is case-insensitive`() {
        depositGold(HeroName.of("aria"), gold(100))
        depositGold(HeroName.of("ARIA"), gold(200))

        assertEquals(Hero(ARIA, gold(300), emptyMap()), getHero(ARIA))
    }
}
