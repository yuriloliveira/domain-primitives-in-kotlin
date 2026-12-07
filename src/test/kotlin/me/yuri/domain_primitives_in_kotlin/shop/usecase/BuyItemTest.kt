package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.domain.WrongPasswordException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import org.springframework.jdbc.core.simple.JdbcClient
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's changes
class BuyItemTest(
    @Autowired private val buyItem: BuyItem,
    @Autowired private val depositGold: DepositGold,
    @Autowired private val withdrawGold: WithdrawGold,
    @Autowired private val getHero: GetHero,
    @Autowired private val jdbc: JdbcClient,
) {

    @Test
    fun `buying spends the hero's gold and adds the item to the inventory`() {
        depositGold("Aria", 1000)
        buyItem("Aria", ARIA_PASSWORD, "healing-potion", 2)
        val receipt = buyItem("Aria", ARIA_PASSWORD, "healing-potion", 1)

        assertEquals(50, receipt.total)
        assertEquals(850, receipt.goldLeft)
        assertEquals(Hero("Aria", 850, mapOf("healing-potion" to 3)), getHero("Aria"))
        assertEquals(2, purchasesOf("Aria"))
    }

    @Test
    fun `a new hero's first purchase registers their password`() {
        depositGold("Dax", 1000)

        buyItem("Dax", "dragons fly", "iron-sword", 1)

        assertEquals(Hero("Dax", 700, mapOf("iron-sword" to 1)), getHero("Dax"))
        assertFailsWith<WrongPasswordException> { withdrawGold("Dax", "something else", 100) }
    }

    @Test
    fun `later purchases must give the registered password`() {
        buyItem("Dax", "dragons fly", "healing-potion", 1)

        assertFailsWith<WrongPasswordException> { buyItem("Dax", "something else", "healing-potion", 1) }
        buyItem("Dax", "dragons fly", "healing-potion", 1)

        assertEquals(2, purchasesOf("Dax"))
    }

    @Test
    fun `buying an unknown item fails and stores nothing`() {
        assertFailsWith<NoSuchElementException> { buyItem("Dax", "dragons fly", "unknown-item", 1) }

        assertEquals(Hero("Dax", STARTING_GOLD, emptyMap()), getHero("Dax"))
        assertEquals(0, purchasesOf("Dax"))
    }

    @Test
    fun `a wrong password is refused and nothing is spent`() {
        assertFailsWith<WrongPasswordException> { buyItem("Aria", "guessing", "healing-potion", 1) }

        assertEquals(Hero("Aria", STARTING_GOLD, emptyMap()), getHero("Aria"))
        assertEquals(0, purchasesOf("Aria"))
    }

    private fun purchasesOf(heroName: String): Int =
        jdbc.sql("SELECT COUNT(*) FROM purchase WHERE hero_name = :name")
            .param("name", heroName)
            .query(Int::class.javaObjectType)
            .single()
}
