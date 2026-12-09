package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Buys an item for a hero, who must give their password (see [PasswordBook]).
 * If anything fails, such as a wrong password, nothing is stored.
 */
@Service
class BuyItem(
    private val checkout: Checkout,
    private val passwordBook: PasswordBook,
) {

    @Transactional
    operator fun invoke(heroName: HeroName, password: Password, itemId: ItemId, quantity: Quantity): Receipt =
        checkout.purchase(heroName, itemId, quantity) { passwordBook.checkOrRegister(heroName, password) }
}
