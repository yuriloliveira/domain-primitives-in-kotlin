package me.yuri.domain_primitives_in_kotlin.shop.http

import jakarta.validation.Valid
import me.yuri.domain_primitives_in_kotlin.shop.domain.*
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.*

data class PurchaseRequest(
    val heroName: String,
    val password: String,
    val itemId: String,
    val quantity: Int,
)

@RestController
class ShopController(private val shop: ShopService) {

    @GetMapping("/items")
    fun listItems(): List<Item> = shop.listItems()

    @GetMapping("/heroes/{name}")
    fun getHero(@PathVariable name: String): Hero = shop.getHero(name)

    @PostMapping("/purchases")
    fun buyItem(@Valid @RequestBody request: PurchaseRequest): Receipt =
        shop.buyItem(request.heroName, request.password, request.itemId, request.quantity)

    /** The message names the hero, never the password that was given. */
    @ExceptionHandler(WrongPasswordException::class)
    fun wrongPassword(e: WrongPasswordException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message)
}
