package me.yuri.domain_primitives_in_kotlin.shop.file

import me.yuri.domain_primitives_in_kotlin.shop.domain.ShopService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertIs

class BulkOrderImporterTest {

    private val importer = BulkOrderImporter(ShopService())

    @Test
    fun `buys every valid line, skipping the header and blank lines`(@TempDir dir: Path) {
        val file = csv(dir, "heroName,itemId,quantity", "Aria,healing-potion,2", "", "Aria,iron-sword,1")

        val results = importer.import(file)

        assertEquals(2, results.size)
        val first = assertIs<OrderLineResult.Purchased>(results[0])
        assertEquals(2, first.lineNumber)
        assertEquals(100, first.receipt.total)
        val second = assertIs<OrderLineResult.Purchased>(results[1])
        assertEquals(4, second.lineNumber)
        assertEquals("iron-sword", second.receipt.itemId)
    }

    @Test
    fun `rejects a line that cannot be processed without stopping the import`(@TempDir dir: Path) {
        val file = csv(dir, "heroName,itemId,quantity", "Aria,healing-potion", "Aria,healing-potion,1")

        val results = importer.import(file)

        assertIs<OrderLineResult.Rejected>(results[0])
        assertIs<OrderLineResult.Purchased>(results[1])
    }

    private fun csv(dir: Path, vararg lines: String): Path =
        Files.write(dir.resolve("orders.csv"), lines.toList())
}
