package me.yuri.domain_primitives_in_kotlin.shop.domain

data class Item(
    val id: String,
    val name: String,
    val price: Int,
)

data class Hero(
    val name: String,
    val gold: Int,
    val inventory: Map<String, Int>,
)

data class Receipt(
    val hero: String,
    val itemId: String,
    val quantity: Int,
    val total: Int,
    val goldLeft: Int,
)
