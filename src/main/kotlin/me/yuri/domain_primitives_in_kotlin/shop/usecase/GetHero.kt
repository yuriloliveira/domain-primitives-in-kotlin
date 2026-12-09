package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service

/**
 * Shows a hero's gold and inventory.
 * A hero who never deposited nor bought anything is not stored yet, but still has their starting gold.
 */
@Service
class GetHero(private val repository: ShopRepository) {

    operator fun invoke(name: HeroName): Hero =
        repository.findHero(name) ?: Hero(name = name, gold = STARTING_GOLD, inventory = emptyMap())
}
