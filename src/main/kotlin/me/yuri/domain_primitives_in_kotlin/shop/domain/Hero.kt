package me.yuri.domain_primitives_in_kotlin.shop.domain

/** Every hero starts with no gold: they deposit gold to the shop before they can buy anything. */
val STARTING_GOLD = Gold.ZERO

data class Hero(
    val name: HeroName,
    val gold: Gold,
    val inventory: Map<ItemId, Quantity>,
)
