package me.yuri.domain_primitives_in_kotlin.shop.domain

import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** Every hero starts with this much gold the first time they visit the shop. */
const val STARTING_GOLD = 1_000

@Service
class ShopService(
    private val repository: ShopRepository,
    private val passwordBook: PasswordBook,
) {

    fun listItems(): List<Item> = repository.findAllItems()

    /** A hero who never bought anything is not stored yet, but still has their starting gold. */
    fun getHero(name: String): Hero =
        repository.findHero(name) ?: Hero(name = name, gold = STARTING_GOLD, inventory = emptyMap())

    /**
     * Records the order as processed. Returns false if it already was, in which case
     * none of its purchases must be made again.
     */
    fun claimOrder(orderId: String): Boolean = repository.claimOrder(orderId)

    /**
     * Buys an item for a hero, who must give their password (see [PasswordBook]).
     * If anything fails, such as a wrong password, nothing is stored.
     */
    @Transactional
    fun buyItem(heroName: String, password: String, itemId: String, quantity: Int): Receipt =
        purchase(heroName, itemId, quantity) { passwordBook.checkOrRegister(heroName, password) }

    /**
     * Buys an item for a hero as part of a bulk order, which needs no password: the guild quartermaster
     * places it on the heroes' behalf. It neither checks nor registers a password,
     * so a new hero can still choose theirs on their first purchase of their own.
     * If anything fails, nothing is stored.
     */
    @Transactional
    fun buyItemForBulkOrder(heroName: String, itemId: String, quantity: Int): Receipt =
        purchase(heroName, itemId, quantity) {}

    /** [authorize] runs once the hero is stored and before any gold is spent; it throws to refuse the purchase. */
    private fun purchase(heroName: String, itemId: String, quantity: Int, authorize: () -> Unit): Receipt {
        val item = repository.findItem(itemId) ?: throw NoSuchElementException("Item not found: $itemId")
        val total = item.price * quantity

        repository.createHeroIfMissing(heroName, STARTING_GOLD)
        authorize()
        repository.spendGold(heroName, total)
        repository.addToInventory(heroName, item.id, quantity)
        repository.recordPurchase(heroName, item.id, quantity, total)

        val hero = checkNotNull(repository.findHero(heroName))
        return Receipt(
            hero = hero.name,
            itemId = item.id,
            quantity = quantity,
            total = total,
            goldLeft = hero.gold,
        )
    }
}
