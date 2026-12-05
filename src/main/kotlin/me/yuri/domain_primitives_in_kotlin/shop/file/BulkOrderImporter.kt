package me.yuri.domain_primitives_in_kotlin.shop.file

import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.domain.ShopService
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path

sealed interface OrderLineResult {
    val lineNumber: Int

    data class Purchased(override val lineNumber: Int, val receipt: Receipt) : OrderLineResult
    data class Rejected(override val lineNumber: Int, val reason: String) : OrderLineResult
}

/**
 * Reads a bulk order CSV file and buys every line through the [ShopService].
 *
 * Expected format (first line is the header):
 * ```
 * heroName,itemId,quantity
 * Aria,healing-potion,2
 * ```
 */
@Component
class BulkOrderImporter(private val shop: ShopService) {

    fun import(file: Path): List<OrderLineResult> =
        Files.readAllLines(file)
            .withIndex()
            .drop(1) // header
            .filter { [_, line] -> line.isNotBlank() }
            .map { [index, line] -> importLine(lineNumber = index + 1, line = line) }

    private fun importLine(lineNumber: Int, line: String): OrderLineResult {
        val columns = line.split(",").map { it.trim() }
        if (columns.size != 3) {
            return OrderLineResult.Rejected(lineNumber, "expected 3 columns, got ${columns.size}")
        }
        val (heroName, itemId, quantity) = columns
        return try {
            OrderLineResult.Purchased(lineNumber, shop.buyItem(heroName, itemId, quantity.toInt()))
        } catch (e: Exception) {
            OrderLineResult.Rejected(lineNumber, "${e::class.simpleName}: ${e.message}")
        }
    }
}
