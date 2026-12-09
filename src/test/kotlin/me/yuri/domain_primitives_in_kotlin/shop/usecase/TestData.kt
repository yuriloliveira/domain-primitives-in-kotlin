package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity

/** A seeded hero, with the password of the V4 migration. */
val ARIA = HeroName.of("Aria")
val ARIA_PASSWORD = Password.of("silver moon")

/** A hero who is not seeded, and a password for them. */
val DAX = HeroName.of("Dax")
val DAX_PASSWORD = Password.of("dragons fly")

/** Another password, wrong for every hero above. */
val WRONG_PASSWORD = Password.of("guessing")

val HEALING_POTION = ItemId("healing-potion")
val IRON_SWORD = ItemId("iron-sword")

fun gold(amount: Int) = Gold(amount)
fun quantity(amount: Int) = Quantity(amount)
