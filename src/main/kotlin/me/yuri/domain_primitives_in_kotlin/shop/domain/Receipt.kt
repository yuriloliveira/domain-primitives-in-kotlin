package me.yuri.domain_primitives_in_kotlin.shop.domain

data class Receipt(
    val hero: HeroName,
    val itemId: ItemId,
    val quantity: Quantity,
    val total: Gold,
    val goldLeft: Gold,
)
