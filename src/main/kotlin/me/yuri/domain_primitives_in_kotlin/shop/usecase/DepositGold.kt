package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Adds gold to the hero's balance in the shop. Needs no password: anyone may give gold to a hero.
 * The first deposit of a new hero stores them, without a password: they register it later,
 * on their first withdrawal or purchase (see [PasswordBook]).
 */
@Service
class DepositGold(private val repository: ShopRepository) {

    @Transactional
    operator fun invoke(heroName: HeroName, amount: Gold): Hero {
        repository.createHeroIfMissing(heroName, STARTING_GOLD)
        repository.addGold(heroName, amount)
        return checkNotNull(repository.findHero(heroName))
    }
}
