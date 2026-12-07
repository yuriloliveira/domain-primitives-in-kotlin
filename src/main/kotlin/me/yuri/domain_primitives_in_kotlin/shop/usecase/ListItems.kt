package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service

/** Lists the items for sale, cheapest first. */
@Service
class ListItems(private val repository: ShopRepository) {

    operator fun invoke(): List<Item> = repository.findAllItems()
}
