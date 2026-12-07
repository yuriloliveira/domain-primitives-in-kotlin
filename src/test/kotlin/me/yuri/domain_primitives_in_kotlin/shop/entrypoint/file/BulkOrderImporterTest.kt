package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItem
import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's purchases
class BulkOrderImporterTest(
    @Autowired private val importer: BulkOrderImporter,
    @Autowired private val getHero: GetHero,
    @Autowired private val buyItem: BuyItem,
) {

    @Test
    fun `buys every valid line, skipping the order id, the header and blank lines`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=order-1", "heroName,itemId,quantity", "Aria,healing-potion,2", "", "Aria,iron-sword,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        assertEquals("order-1", result.orderId)
        assertEquals(2, result.lines.size)
        val first = assertIs<OrderLineResult.Purchased>(result.lines[0])
        assertEquals(3, first.lineNumber)
        assertEquals(100, first.receipt.total)
        val second = assertIs<OrderLineResult.Purchased>(result.lines[1])
        assertEquals(5, second.lineNumber)
        assertEquals("iron-sword", second.receipt.itemId)
    }

    @Test
    fun `rejects a line that cannot be processed without stopping the import`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=order-1", "heroName,itemId,quantity", "Aria,healing-potion", "Aria,healing-potion,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        assertIs<OrderLineResult.Rejected>(result.lines[0])
        assertIs<OrderLineResult.Purchased>(result.lines[1])
    }

    @Test
    fun `places an order only once, even from another file`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=order-1", "heroName,itemId,quantity", "Aria,healing-potion,2")
        val copy = Files.copy(file, dir.resolve("copy.csv"))

        assertIs<OrderImportResult.Placed>(importer.import(file))
        assertEquals(OrderImportResult.AlreadyProcessed("order-1"), importer.import(file))
        assertEquals(OrderImportResult.AlreadyProcessed("order-1"), importer.import(copy))

        assertEquals(mapOf("healing-potion" to 2), getHero("Aria").inventory)
    }

    @Test
    fun `rejects a file without an order id and buys nothing`(@TempDir dir: Path) {
        val file = csv(dir, "heroName,itemId,quantity", "Aria,healing-potion,2")

        assertFailsWith<IllegalArgumentException> { importer.import(file) }

        assertEquals(emptyMap(), getHero("Aria").inventory)
    }

    @Test
    fun `needs no password, and leaves a new hero free to choose theirs later`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=order-1", "heroName,itemId,quantity", "Aria,healing-potion,1", "Dax,healing-potion,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        result.lines.forEach { assertIs<OrderLineResult.Purchased>(it) }
        buyItem("Dax", "dragons fly", "healing-potion", 1) // the first purchase of their own registers it
        assertEquals(mapOf("healing-potion" to 2), getHero("Dax").inventory)
    }

    private fun csv(dir: Path, vararg lines: String): Path =
        Files.write(dir.resolve("orders.csv"), lines.toList())
}
