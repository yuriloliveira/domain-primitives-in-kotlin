package me.yuri.domain_primitives_in_kotlin.shop.domain

data class Item(
    val id: ItemId,
    val name: String,
    val price: Gold,
)
