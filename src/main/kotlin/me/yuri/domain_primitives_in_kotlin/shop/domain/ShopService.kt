package me.yuri.domain_primitives_in_kotlin.shop.domain

import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** Every hero starts with this much gold the first time they visit the shop. */
const val STARTING_GOLD = 1_000

@Service
class ShopService(private val repository: ShopRepository) {

    fun listItems(): List<Item> = repository.findAllItems()

    /** A hero who never bought anything is not stored yet, but still has their starting gold. */
    fun getHero(name: String): Hero =
        repository.findHero(name) ?: Hero(name = name, gold = STARTING_GOLD, inventory = emptyMap())

    /**
     * Records the order as processed. Returns false if it already was, in which case
     * none of its purchases must be made again.
     */
    fun claimOrder(orderId: String): Boolean = repository.claimOrder(orderId)

    @Transactional
    fun buyItem(heroName: String, itemId: String, quantity: Int): Receipt {
        val item = repository.findItem(itemId) ?: throw NoSuchElementException("Item not found: $itemId")
        val total = item.price * quantity

        repository.createHeroIfMissing(heroName, STARTING_GOLD)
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
