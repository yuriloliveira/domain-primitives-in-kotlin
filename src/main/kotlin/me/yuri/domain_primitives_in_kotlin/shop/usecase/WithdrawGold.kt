package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.STARTING_GOLD
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Takes gold out of the hero's balance in the shop. The hero must give their password (see [PasswordBook]).
 * If anything fails, such as a wrong password, nothing is stored.
 */
@Service
class WithdrawGold(
    private val repository: ShopRepository,
    private val passwordBook: PasswordBook,
) {

    @Transactional
    operator fun invoke(heroName: String, password: String, amount: Int): Hero {
        repository.createHeroIfMissing(heroName, STARTING_GOLD)
        passwordBook.checkOrRegister(heroName, password)
        repository.spendGold(heroName, amount)
        return checkNotNull(repository.findHero(heroName))
    }
}
