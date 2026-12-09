package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's changes
class GetHeroTest(@Autowired private val getHero: GetHero) {

    @Test
    fun `heroes start without gold, the seeded ones included`() {
        assertEquals(gold(0), STARTING_GOLD)
        assertEquals(Hero(ARIA, gold(0), emptyMap()), getHero(ARIA))
    }

    @Test
    fun `a hero who is not stored yet still has their starting gold`() {
        assertEquals(Hero(DAX, STARTING_GOLD, emptyMap()), getHero(DAX))
    }
}
