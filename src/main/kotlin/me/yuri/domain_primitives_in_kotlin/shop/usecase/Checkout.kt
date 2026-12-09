package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Component

/**
 * The steps of a purchase, shared by [BuyItem] and [BuyItemForBulkOrder]. Not a use case of its own:
 * it runs inside the transaction of the use case that calls it.
 */
@Component
class Checkout(private val repository: ShopRepository) {

    /**
     * [authorize] runs once the hero is stored and before any gold is spent; it throws to refuse the purchase.
     * Gold can never be negative, so reading back a hero who couldn't afford the purchase fails,
     * and the transaction is rolled back.
     */
    fun purchase(heroName: HeroName, itemId: ItemId, quantity: Quantity, authorize: () -> Unit): Receipt {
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
