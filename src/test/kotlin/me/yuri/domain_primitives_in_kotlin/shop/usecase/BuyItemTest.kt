package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.domain.WrongPasswordException
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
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
        depositGold(ARIA, gold(1000))
        buyItem(ARIA, ARIA_PASSWORD, HEALING_POTION, quantity(2))
        val receipt = buyItem(ARIA, ARIA_PASSWORD, HEALING_POTION, quantity(1))

        assertEquals(gold(50), receipt.total)
        assertEquals(gold(850), receipt.goldLeft)
        assertEquals(Hero(ARIA, gold(850), mapOf(HEALING_POTION to quantity(3))), getHero(ARIA))
        assertEquals(2, purchasesOf(ARIA))
    }

    @Test
    fun `a new hero's first purchase registers their password`() {
        depositGold(DAX, gold(1000))

        buyItem(DAX, DAX_PASSWORD, IRON_SWORD, quantity(1))

        assertEquals(Hero(DAX, gold(700), mapOf(IRON_SWORD to quantity(1))), getHero(DAX))
        assertFailsWith<WrongPasswordException> { withdrawGold(DAX, WRONG_PASSWORD, gold(100)) }
    }

    @Test
    fun `later purchases must give the registered password`() {
        depositGold(DAX, gold(1000))
        buyItem(DAX, DAX_PASSWORD, HEALING_POTION, quantity(1))

        assertFailsWith<WrongPasswordException> { buyItem(DAX, WRONG_PASSWORD, HEALING_POTION, quantity(1)) }
        buyItem(DAX, DAX_PASSWORD, HEALING_POTION, quantity(1))

        assertEquals(2, purchasesOf(DAX))
    }

    @Test
    fun `buying an unknown item fails and stores nothing`() {
        assertFailsWith<NoSuchElementException> { buyItem(DAX, DAX_PASSWORD, ItemId("unknown-item"), quantity(1)) }

        assertEquals(Hero(DAX, STARTING_GOLD, emptyMap()), getHero(DAX))
        assertEquals(0, purchasesOf(DAX))
    }

    @Test
    fun `a wrong password is refused and nothing is spent`() {
        assertFailsWith<WrongPasswordException> { buyItem(ARIA, WRONG_PASSWORD, HEALING_POTION, quantity(1)) }

        assertEquals(Hero(ARIA, STARTING_GOLD, emptyMap()), getHero(ARIA))
        assertEquals(0, purchasesOf(ARIA))
    }

    @Test
    fun `the password is case-insensitive`() {
        depositGold(ARIA, gold(100))

        buyItem(ARIA, Password.of("Silver MOON"), HEALING_POTION, quantity(1))

        assertEquals(1, purchasesOf(ARIA))
    }

    @Test
    fun `a hero can't spend more gold than they have`() {
        depositGold(ARIA, gold(100))

        assertFailsWith<IllegalArgumentException> { buyItem(ARIA, ARIA_PASSWORD, IRON_SWORD, quantity(1)) }
    }

    @Test
    fun `a total too large for gold is refused instead of overflowing`() {
        assertFailsWith<IllegalArgumentException> {
            buyItem(ARIA, ARIA_PASSWORD, ItemId("dragon-shield"), quantity(Int.MAX_VALUE))
        }
        assertEquals(0, purchasesOf(ARIA))
    }

    private fun purchasesOf(heroName: HeroName): Int =
        jdbc.sql("SELECT COUNT(*) FROM purchase WHERE hero_name = :name")
            .param("name", heroName.value)
            .query(Int::class.javaObjectType)
            .single()
}
