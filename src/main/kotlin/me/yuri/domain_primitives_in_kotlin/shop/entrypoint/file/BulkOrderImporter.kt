package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.OrderId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItemForBulkOrder
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ClaimBulkOrder
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path

sealed interface OrderLineResult {
    val lineNumber: Int

    data class Purchased(override val lineNumber: Int, val receipt: Receipt) : OrderLineResult
    data class Rejected(override val lineNumber: Int, val reason: String) : OrderLineResult
}

sealed interface OrderImportResult {
    val orderId: OrderId

    /** The order was placed now: each line was bought or rejected. */
    data class Placed(override val orderId: OrderId, val lines: List<OrderLineResult>) : OrderImportResult

    /** The order had already been placed before, so nothing was bought this time. */
    data class AlreadyProcessed(override val orderId: OrderId) : OrderImportResult
}

/**
 * Reads a bulk order CSV file and buys every line through [BuyItemForBulkOrder].
 *
 * Expected format (the order id first, then the header):
 * ```
 * orderId=2026-12-01-guild-supplies
 * heroName,itemId,quantity
 * Aria,healing-potion,2
 * ```
 * Bulk orders need no hero passwords: see [BuyItemForBulkOrder].
 *
 * An order is placed at most once: if its id was already processed, the file is skipped.
 * The order is recorded as processed before any purchase, so a partly rejected order
 * is never retried, because retrying would buy its accepted lines twice.
 */
@Component
class BulkOrderImporter(
    private val claimBulkOrder: ClaimBulkOrder,
    private val buyItemForBulkOrder: BuyItemForBulkOrder,
) {

    fun import(file: Path): OrderImportResult {
        val lines = Files.readAllLines(file)
        val orderId = parseOrderId(lines.firstOrNull())

        if (!claimBulkOrder(orderId)) return OrderImportResult.AlreadyProcessed(orderId)

        val results = lines.withIndex()
            .drop(2) // order id and header
            .filter { [_, line] -> line.isNotBlank() }
            .map { [index, line] -> importLine(lineNumber = index + 1, line = line) }
        return OrderImportResult.Placed(orderId, results)
    }

    private fun parseOrderId(line: String?): OrderId {
        val firstLine = line.orEmpty().trim()
        require(firstLine.startsWith(ORDER_ID_PREFIX)) { "the first line must be '${ORDER_ID_PREFIX}<order id>'" }
        return OrderId.of(firstLine.removePrefix(ORDER_ID_PREFIX))
    }

    private fun importLine(lineNumber: Int, line: String): OrderLineResult {
        val columns = line.split(",").map { it.trim() }
        if (columns.size != 3) {
            return OrderLineResult.Rejected(lineNumber, "expected 3 columns, got ${columns.size}")
        }
        val (heroName, itemId, quantity) = columns
        return try {
            val quantityOfItems = Quantity(
                requireNotNull(quantity.toIntOrNull()) { "A quantity of items must be a whole number" }
            )
            OrderLineResult.Purchased(lineNumber, buyItemForBulkOrder(HeroName.of(heroName), ItemId(itemId), quantityOfItems))
        } catch (e: Exception) {
            OrderLineResult.Rejected(lineNumber, "${e::class.simpleName}: ${e.message}")
        }
    }

    private companion object {
        const val ORDER_ID_PREFIX = "orderId="
    }
}
