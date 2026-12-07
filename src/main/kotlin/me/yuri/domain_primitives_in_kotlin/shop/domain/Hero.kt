package me.yuri.domain_primitives_in_kotlin.shop.domain

data class Hero(
    val name: String,
    val gold: Int,
    val inventory: Map<String, Int>,
)