package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItem
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ListItems
import me.yuri.domain_primitives_in_kotlin.shop.usecase.WithdrawGold
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

data class PurchaseRequest(
    val heroName: HeroName,
    val password: Password,
    val itemId: ItemId,
    val quantity: Quantity,
)

data class DepositRequest(
    val heroName: HeroName,
    val amount: Gold,
)

data class WithdrawalRequest(
    val heroName: HeroName,
    val password: Password,
    val amount: Gold,
)

@RestController
class ShopController(
    private val listItems: ListItems,
    private val getHero: GetHero,
    private val depositGold: DepositGold,
    private val withdrawGold: WithdrawGold,
    private val buyItem: BuyItem,
) {

    @GetMapping("/items")
    fun listItems(): List<Item> = listItems.invoke()

    @GetMapping("/heroes/{name}")
    fun getHero(@PathVariable name: HeroName): Hero = getHero.invoke(name)

    @PostMapping("/purchases")
    fun buyItem(@RequestBody request: PurchaseRequest): Receipt =
        buyItem.invoke(
            request.heroName,
            request.password,
            request.itemId,
            request.quantity,
        )

    @PostMapping("/deposits")
    fun deposit(@RequestBody request: DepositRequest): Hero =
        depositGold(request.heroName, request.amount)

    @PostMapping("/withdrawals")
    fun withdraw(@RequestBody request: WithdrawalRequest): Hero =
        withdrawGold(request.heroName, request.password, request.amount)
}
