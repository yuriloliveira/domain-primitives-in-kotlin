package me.yuri.domain_primitives_in_kotlin.shop.domain

/** Every hero starts with no gold: they deposit gold to the shop before they can buy anything. */
const val STARTING_GOLD = 0

data class Hero(
    val name: String,
    val gold: Int,
    val inventory: Map<String, Int>,
)
