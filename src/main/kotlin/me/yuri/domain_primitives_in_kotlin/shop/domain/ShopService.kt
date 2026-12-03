package me.yuri.domain_primitives_in_kotlin.shop.domain

import org.springframework.stereotype.Service

@Service
class ShopService {

    private val catalog = listOf(
        Item(id = "healing-potion", name = "Healing Potion", price = 50),
        Item(id = "iron-sword", name = "Iron Sword", price = 300),
        Item(id = "dragon-shield", name = "Dragon Shield", price = 5_000),
    )

    fun listItems(): List<Item> = catalog

    fun getHero(name: String): Hero =
        Hero(name = name, gold = 1_000, inventory = emptyMap())

    fun buyItem(heroName: String, itemId: String, quantity: Int): Receipt {
        val hero = getHero(heroName)
        val item = catalog.first { it.id == itemId }
        val total = item.price * quantity
        return Receipt(
            hero = hero.name,
            itemId = item.id,
            quantity = quantity,
            total = total,
            goldLeft = hero.gold - total,
        )
    }
}
