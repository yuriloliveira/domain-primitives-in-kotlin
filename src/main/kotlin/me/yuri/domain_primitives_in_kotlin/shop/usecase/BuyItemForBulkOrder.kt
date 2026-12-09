package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Buys an item for a hero as part of a bulk order, which needs no password: the guild quartermaster
 * places it on the heroes' behalf. It neither checks nor registers a password,
 * so a new hero can still choose theirs on their first purchase of their own.
 * If anything fails, nothing is stored.
 */
@Service
class BuyItemForBulkOrder(private val checkout: Checkout) {

    @Transactional
    operator fun invoke(heroName: HeroName, itemId: ItemId, quantity: Quantity): Receipt =
        checkout.purchase(heroName, itemId, quantity) {}
}
