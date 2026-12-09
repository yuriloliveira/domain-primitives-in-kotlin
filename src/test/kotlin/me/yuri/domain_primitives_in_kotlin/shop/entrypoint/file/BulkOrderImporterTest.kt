package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.usecase.BuyItem
import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import me.yuri.domain_primitives_in_kotlin.shop.domain.OrderId
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ARIA
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DAX
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DAX_PASSWORD
import me.yuri.domain_primitives_in_kotlin.shop.usecase.HEALING_POTION
import me.yuri.domain_primitives_in_kotlin.shop.usecase.IRON_SWORD
import me.yuri.domain_primitives_in_kotlin.shop.usecase.gold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.quantity
import kotlin.test.assertFalse
import org.junit.jupiter.api.BeforeEach
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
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
    @Autowired private val depositGold: DepositGold,
) {

    /** Gold can never be negative, so the heroes need gold to buy anything. Deposits need no password. */
    @BeforeEach
    fun heroesHaveGold() {
        depositGold(ARIA, gold(10_000))
        depositGold(DAX, gold(10_000))
    }

    @Test
    fun `buys every valid line, skipping the order id, the header and blank lines`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion,2", "", "Aria,iron-sword,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        assertEquals(ORDER_ID, result.orderId)
        assertEquals(2, result.lines.size)
        val first = assertIs<OrderLineResult.Purchased>(result.lines[0])
        assertEquals(3, first.lineNumber)
        assertEquals(gold(100), first.receipt.total)
        val second = assertIs<OrderLineResult.Purchased>(result.lines[1])
        assertEquals(5, second.lineNumber)
        assertEquals(IRON_SWORD, second.receipt.itemId)
    }

    @Test
    fun `rejects a line that cannot be processed without stopping the import`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion", "Aria,healing-potion,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        assertIs<OrderLineResult.Rejected>(result.lines[0])
        assertIs<OrderLineResult.Purchased>(result.lines[1])
    }

    @Test
    fun `places an order only once, even from another file`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion,2")
        val copy = Files.copy(file, dir.resolve("copy.csv"))

        assertIs<OrderImportResult.Placed>(importer.import(file))
        assertEquals(OrderImportResult.AlreadyProcessed(ORDER_ID), importer.import(file))
        assertEquals(OrderImportResult.AlreadyProcessed(ORDER_ID), importer.import(copy))

        assertEquals(mapOf(HEALING_POTION to quantity(2)), getHero(ARIA).inventory)
    }

    @Test
    fun `rejects a file without an order id and buys nothing`(@TempDir dir: Path) {
        val file = csv(dir, "heroName,itemId,quantity", "Aria,healing-potion,2")

        assertFailsWith<IllegalArgumentException> { importer.import(file) }

        assertEquals(emptyMap(), getHero(ARIA).inventory)
    }

    @Test
    fun `a group places all its orders of the day in a single file, whatever the case of its name`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion,1")
        val sameDayAndGroup = Files.write(dir.resolve("more.csv"), listOf("orderId=2026-12-01-GUILD", "heroName,itemId,quantity", "Aria,healing-potion,1"))

        assertIs<OrderImportResult.Placed>(importer.import(file))
        assertIs<OrderImportResult.AlreadyProcessed>(importer.import(sameDayAndGroup))

        assertEquals(mapOf(HEALING_POTION to quantity(1)), getHero(ARIA).inventory)
    }

    @Test
    fun `rejects an order id that isn't a day and a group, and buys nothing`(@TempDir dir: Path) {
        listOf("order-1", "2026-13-01-guild", "2026-12-01-", "2026-12-01-<guild>").forEach { orderId ->
            val file = csv(dir, "orderId=$orderId", "heroName,itemId,quantity", "Aria,healing-potion,1")
            assertFailsWith<IllegalArgumentException>(orderId) { importer.import(file) }
        }

        assertEquals(emptyMap(), getHero(ARIA).inventory)
    }

    @Test
    fun `rejects every line that breaks a business rule, without stopping the import`(@TempDir dir: Path) {
        val file = csv(
            dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity",
            "Aria,healing-potion,-5",
            ",healing-potion,1",
            "<script>alert('pwned')</script>,healing-potion,1",
            "Aria,../../etc/passwd,1",
            "Aria,healing-potion,lots",
            "Aria,dragon-shield,99999999",
            "aria,healing-potion,1",
        )

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        result.lines.dropLast(1).forEach { line ->
            val rejected = assertIs<OrderLineResult.Rejected>(line)
            assertFalse(rejected.reason.contains("<script>") || rejected.reason.contains("passwd") || rejected.reason.contains("lots"))
        }
        val purchased = assertIs<OrderLineResult.Purchased>(result.lines.last())
        assertEquals(ARIA, purchased.receipt.hero)
    }

    @Test
    fun `needs no password, and leaves a new hero free to choose theirs later`(@TempDir dir: Path) {
        val file = csv(dir, "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion,1", "Dax,healing-potion,1")

        val result = assertIs<OrderImportResult.Placed>(importer.import(file))

        result.lines.forEach { assertIs<OrderLineResult.Purchased>(it) }
        buyItem(DAX, DAX_PASSWORD, HEALING_POTION, quantity(1)) // the first purchase of their own registers it
        assertEquals(mapOf(HEALING_POTION to quantity(2)), getHero(DAX).inventory)
    }

    private companion object {
        val ORDER_ID = OrderId.of("2026-12-01-guild")
    }

    private fun csv(dir: Path, vararg lines: String): Path =
        Files.write(dir.resolve("orders.csv"), lines.toList())
}
