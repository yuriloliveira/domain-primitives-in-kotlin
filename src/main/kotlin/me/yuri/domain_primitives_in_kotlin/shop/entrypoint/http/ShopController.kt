package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import jakarta.validation.Valid
import me.yuri.domain_primitives_in_kotlin.shop.domain.*
import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItem
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ListItems
import me.yuri.domain_primitives_in_kotlin.shop.usecase.WithdrawGold
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.*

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
    fun getHero(@PathVariable name: String): Hero = getHero.invoke(name)

    @PostMapping("/purchases")
    fun buyItem(@Valid @RequestBody request: PurchaseRequest): Receipt =
        buyItem.invoke(request.heroName, request.password, request.itemId, request.quantity)

    @PostMapping("/deposits")
    fun deposit(@RequestBody request: DepositRequest): Hero =
        depositGold(request.heroName, request.amount)

    @PostMapping("/withdrawals")
    fun withdraw(@RequestBody request: WithdrawalRequest): Hero =
        withdrawGold(request.heroName, request.password, request.amount)

    /** The message names the hero, never the password that was given. */
    @ExceptionHandler(WrongPasswordException::class)
    fun wrongPassword(e: WrongPasswordException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message)
}
