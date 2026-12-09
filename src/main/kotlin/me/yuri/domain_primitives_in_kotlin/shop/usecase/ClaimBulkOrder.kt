package me.yuri.domain_primitives_in_kotlin.shop.usecase

import me.yuri.domain_primitives_in_kotlin.shop.domain.OrderId
import me.yuri.domain_primitives_in_kotlin.shop.persistence.ShopRepository
import org.springframework.stereotype.Service

/**
 * Records a bulk order as processed. Returns false if it already was, in which case
 * none of its purchases must be made again.
 */
@Service
class ClaimBulkOrder(private val repository: ShopRepository) {

    operator fun invoke(orderId: OrderId): Boolean = repository.claimOrder(orderId)
}
