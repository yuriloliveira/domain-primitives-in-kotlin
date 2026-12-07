package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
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
        depositGold("Dax", 500)
        val hero = depositGold("Dax", 200)

        assertEquals(Hero("Dax", 700, emptyMap()), hero)
        assertEquals(hero, getHero("Dax"))
    }
}
