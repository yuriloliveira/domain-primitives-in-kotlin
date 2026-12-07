package me.yuri.domain_primitives_in_kotlin.shop.persistence

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import org.springframework.stereotype.Component

/** The shop's storage, as the domain sees it. Backed by Spring Data JDBC repositories. */
@Component
class ShopRepository(
    private val items: ItemRepository,
    private val heroes: HeroRepository,
    private val purchases: PurchaseRepository,
    private val processedOrders: ProcessedOrderRepository,
    private val passwords: PasswordBookRepository,
) {

    fun findAllItems(): List<Item> = items.findAllByOrderByPrice().map { it.toDomain() }

    fun findItem(id: String): Item? = items.findById(id)?.toDomain()

    fun findHero(name: String): Hero? = heroes.findById(name)?.toDomain()

    fun createHeroIfMissing(name: String, gold: Int) = heroes.createIfMissing(name, gold)

    /** Updates the gold in the database itself, so concurrent deposits don't overwrite each other. */
    fun addGold(heroName: String, amount: Int) = heroes.addGold(heroName, amount)

    /** Updates the gold in the database itself, so concurrent purchases and withdrawals don't overwrite each other. */
    fun spendGold(heroName: String, amount: Int) = heroes.spendGold(heroName, amount)

    fun addToInventory(heroName: String, itemId: String, quantity: Int) =
        heroes.addToInventory(heroName, itemId, quantity)

    fun recordPurchase(heroName: String, itemId: String, quantity: Int, total: Int) {
        purchases.save(PurchaseRow(heroName = heroName, itemId = itemId, quantity = quantity, total = total))
    }

    fun findPassword(heroName: String): String? = passwords.findById(heroName)?.password

    /** Keeps the hero's current password if they already have one. */
    fun registerPasswordIfMissing(heroName: String, password: String) = passwords.registerIfMissing(heroName, password)

    /** Returns true if the order was not processed before and is now recorded as processed. */
    fun claimOrder(orderId: String): Boolean = processedOrders.claim(orderId) == 1

    private fun ItemRow.toDomain() = Item(id = id, name = name, price = price)

    private fun HeroRow.toDomain() =
        Hero(name = name, gold = gold, inventory = inventory.mapValues { (_, row) -> row.quantity }.toSortedMap())
}
