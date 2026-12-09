package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.domain.WrongPasswordException
import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItem
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ListItems
import me.yuri.domain_primitives_in_kotlin.shop.usecase.WithdrawGold
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

data class PurchaseRequest(
    val heroName: String,
    val password: String,
    val itemId: String,
    val quantity: Int,
)

data class DepositRequest(
    val heroName: String,
    val amount: Int,
)

data class WithdrawalRequest(
    val heroName: String,
    val password: String,
    val amount: Int,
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
    fun getHero(@PathVariable name: String): Hero = getHero.invoke(HeroName.of(name))

    @PostMapping("/purchases")
    fun buyItem(@RequestBody request: PurchaseRequest): Receipt =
        buyItem.invoke(
            HeroName.of(request.heroName),
            Password.of(request.password),
            ItemId(request.itemId),
            Quantity(request.quantity),
        )

    @PostMapping("/deposits")
    fun deposit(@RequestBody request: DepositRequest): Hero =
        depositGold(HeroName.of(request.heroName), Gold(request.amount))

    @PostMapping("/withdrawals")
    fun withdraw(@RequestBody request: WithdrawalRequest): Hero =
        withdrawGold(HeroName.of(request.heroName), Password.of(request.password), Gold(request.amount))

    /** The message names the hero, never the password that was given. */
    @ExceptionHandler(WrongPasswordException::class)
    fun wrongPassword(e: WrongPasswordException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message)

    /** A value that breaks a business rule. The message states the rule, never the value that was given. */
    @ExceptionHandler(IllegalArgumentException::class)
    fun invalidValue(e: IllegalArgumentException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message)
}
