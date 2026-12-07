package me.yuri.domain_primitives_in_kotlin.shop.domain

data class Receipt(
    val hero: String,
    val itemId: String,
    val quantity: Int,
    val total: Int,
    val goldLeft: Int,
)