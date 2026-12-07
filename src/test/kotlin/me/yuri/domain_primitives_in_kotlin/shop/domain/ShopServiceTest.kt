package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's purchases
class ShopServiceTest(
    @Autowired private val shop: ShopService,
    @Autowired private val jdbc: JdbcClient,
) {

    @Test
    fun `lists the catalog stored in the database`() {
        assertEquals(listOf("healing-potion", "iron-sword", "dragon-shield"), shop.listItems().map { it.id })
    }

    @Test
    fun `buying spends the hero's gold and adds the item to the inventory`() {
        shop.buyItem("Aria", ARIA_PASSWORD, "healing-potion", 2)
        val receipt = shop.buyItem("Aria", ARIA_PASSWORD, "healing-potion", 1)

        assertEquals(50, receipt.total)
        assertEquals(850, receipt.goldLeft)
        assertEquals(Hero("Aria", 850, mapOf("healing-potion" to 3)), shop.getHero("Aria"))
        assertEquals(2, purchasesOf("Aria"))
    }

    @Test
    fun `a new hero gets the starting gold and is stored on their first purchase`() {
        assertEquals(Hero("Dax", STARTING_GOLD, emptyMap()), shop.getHero("Dax"))

        shop.buyItem("Dax", "dragons fly", "iron-sword", 1)

        assertEquals(Hero("Dax", 700, mapOf("iron-sword" to 1)), shop.getHero("Dax"))
    }

    @Test
    fun `buying an unknown item fails and stores nothing`() {
        assertFailsWith<NoSuchElementException> { shop.buyItem("Dax", "dragons fly", "unknown-item", 1) }

        assertEquals(Hero("Dax", STARTING_GOLD, emptyMap()), shop.getHero("Dax"))
        assertEquals(0, purchasesOf("Dax"))
    }

    @Test
    fun `a wrong password is refused and nothing is spent`() {
        assertFailsWith<WrongPasswordException> { shop.buyItem("Aria", "guessing", "healing-potion", 1) }

        assertEquals(Hero("Aria", STARTING_GOLD, emptyMap()), shop.getHero("Aria"))
        assertEquals(0, purchasesOf("Aria"))
    }

    @Test
    fun `a new hero's first purchase registers their password, and later purchases must give it`() {
        shop.buyItem("Dax", "dragons fly", "healing-potion", 1)

        assertFailsWith<WrongPasswordException> { shop.buyItem("Dax", "something else", "healing-potion", 1) }
        shop.buyItem("Dax", "dragons fly", "healing-potion", 1)

        assertEquals(2, purchasesOf("Dax"))
    }

    @Test
    fun `a blank password is refused and nothing is bought`() {
        assertFailsWith<IllegalArgumentException> { shop.buyItem("Dax", " ", "healing-potion", 1) }

        assertEquals(0, purchasesOf("Dax"))
    }

    private fun purchasesOf(heroName: String): Int =
        jdbc.sql("SELECT COUNT(*) FROM purchase WHERE hero_name = :name")
            .param("name", heroName)
            .query(Int::class.javaObjectType)
            .single()

    private companion object {
        /** Seeded by the V4 migration. */
        const val ARIA_PASSWORD = "silver moon"
    }
}
