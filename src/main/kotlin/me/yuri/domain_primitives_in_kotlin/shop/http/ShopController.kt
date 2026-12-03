package me.yuri.domain_primitives_in_kotlin.shop.http

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.domain.ShopService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class PurchaseRequest(
    val heroName: String,
    val itemId: String,
    val quantity: Int,
)

@RestController
@RequestMapping("/shop")
class ShopController(private val shop: ShopService) {

    @GetMapping("/items")
    fun listItems(): List<Item> = shop.listItems()

    @GetMapping("/heroes/{name}")
    fun getHero(@PathVariable name: String): Hero = shop.getHero(name)

    @PostMapping("/purchases")
    fun buyItem(@Valid @RequestBody request: PurchaseRequest): Receipt =
        shop.buyItem(request.heroName, request.itemId, request.quantity)
}
