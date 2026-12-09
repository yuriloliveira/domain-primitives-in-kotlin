package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.domain.OrderId
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

data class OrderFileResult(
    val fileName: String,
    val orderId: OrderId? = null,
    val lines: List<OrderLineResult> = emptyList(),
    val alreadyProcessed: Boolean = false,
    val error: String? = null,
) {
    val succeeded: Boolean
        get() = error == null && lines.none { it is OrderLineResult.Rejected }
}

/**
 * Imports every file in the orders folder. Files are read on every run and left in place,
 * but each order is placed only once: an order whose id was already processed is skipped.
 */
@Component
class BulkOrderFolderImporter(
    private val importer: BulkOrderImporter,
    @Value("\${shop.orders.directory:orders}") ordersDirectory: String,
) {
    val directory: Path = Path.of(ordersDirectory)

    fun importAll(): List<OrderFileResult> {
        Files.createDirectories(directory)

        return directory.listDirectoryEntries()
            .filter { it.isRegularFile() && !it.name.startsWith(".") } // skips hidden files such as .gitkeep
            .sorted()
            .map(::importFile)
    }

    private fun importFile(file: Path): OrderFileResult =
        try {
            when (val result = importer.import(file)) {
                is OrderImportResult.Placed -> OrderFileResult(file.name, result.orderId, lines = result.lines)
                is OrderImportResult.AlreadyProcessed -> OrderFileResult(file.name, result.orderId, alreadyProcessed = true)
            }
        } catch (e: Exception) {
            OrderFileResult(file.name, error = "${e::class.simpleName}: ${e.message}")
        }
}
