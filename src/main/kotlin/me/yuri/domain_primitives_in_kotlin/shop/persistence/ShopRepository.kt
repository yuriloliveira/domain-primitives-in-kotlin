package me.yuri.domain_primitives_in_kotlin.shop.persistence

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.OrderId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import org.springframework.stereotype.Component

/**
 * The shop's storage, as the domain sees it. Backed by Spring Data JDBC repositories.
 * Takes and returns domain primitives: it turns them into the raw values of the rows, and back.
 */
@Component
class ShopRepository(
    private val items: ItemRepository,
    private val heroes: HeroRepository,
    private val purchases: PurchaseRepository,
    private val processedOrders: ProcessedOrderRepository,
    private val passwords: PasswordBookRepository,
) {

    fun findAllItems(): List<Item> = items.findAllByOrderByPrice().map { it.toDomain() }

    fun findItem(id: ItemId): Item? = items.findById(id.value)?.toDomain()

    fun findHero(name: HeroName): Hero? = heroes.findById(name.value)?.toDomain()

    fun createHeroIfMissing(name: HeroName, gold: Gold) = heroes.createIfMissing(name.value, gold.value)

    /** Updates the gold in the database itself, so concurrent deposits don't overwrite each other. */
    fun addGold(heroName: HeroName, amount: Gold) = heroes.addGold(heroName.value, amount.value)

    /** Updates the gold in the database itself, so concurrent purchases and withdrawals don't overwrite each other. */
    fun spendGold(heroName: HeroName, amount: Gold) = heroes.spendGold(heroName.value, amount.value)

    fun addToInventory(heroName: HeroName, itemId: ItemId, quantity: Quantity) =
        heroes.addToInventory(heroName.value, itemId.value, quantity.value)

    fun recordPurchase(heroName: HeroName, itemId: ItemId, quantity: Quantity, total: Gold) {
        purchases.save(
            PurchaseRow(heroName = heroName.value, itemId = itemId.value, quantity = quantity.value, total = total.value)
        )
    }

    fun findPassword(heroName: HeroName): Password? = passwords.findById(heroName.value)?.let { Password.of(it.password) }

    /** Keeps the hero's current password if they already have one. */
    fun registerPasswordIfMissing(heroName: HeroName, password: Password) =
        passwords.registerIfMissing(heroName.value, password.reveal())

    /** Returns true if the order was not processed before and is now recorded as processed. */
    fun claimOrder(orderId: OrderId): Boolean = processedOrders.claim(orderId.value) == 1

    private fun ItemRow.toDomain() = Item(id = ItemId(id), name = name, price = Gold(price))

    private fun HeroRow.toDomain() = Hero(
        name = HeroName.of(name),
        gold = Gold(gold),
        inventory = inventory.entries
            .associate { (itemId, row) -> ItemId(itemId) to Quantity(row.quantity) }
            .toSortedMap(compareBy { it.value }),
    )
}
