package me.yuri.domain_primitives_in_kotlin.shop.file

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

data class OrderFileResult(
    val fileName: String,
    val lines: List<OrderLineResult>,
    val error: String? = null,
) {
    val succeeded: Boolean
        get() = error == null && lines.none { it is OrderLineResult.Rejected }
}

/**
 * Imports every file in the orders folder. Files are processed on every run:
 * they are neither moved nor marked as processed.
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
            OrderFileResult(file.name, lines = importer.import(file))
        } catch (e: Exception) {
            OrderFileResult(file.name, lines = emptyList(), error = "${e::class.simpleName}: ${e.message}")
        }
}
