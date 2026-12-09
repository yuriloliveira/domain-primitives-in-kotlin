package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ARIA
import me.yuri.domain_primitives_in_kotlin.shop.usecase.HEALING_POTION
import me.yuri.domain_primitives_in_kotlin.shop.usecase.quantity
import org.junit.jupiter.api.BeforeEach
import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.gold
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's purchases
class BulkOrderFolderImporterTest(
    @Autowired private val importer: BulkOrderImporter,
    @Autowired private val getHero: GetHero,
    @Autowired private val depositGold: DepositGold,
) {

    /** Gold can never be negative, so the heroes need gold to buy anything. Deposits need no password. */
    @BeforeEach
    fun heroesHaveGold() {
        depositGold(ARIA, gold(10_000))
    }

    @TempDir
    lateinit var ordersDirectory: Path

    private val folderImporter by lazy {
        BulkOrderFolderImporter(importer, ordersDirectory.toString())
    }

    @Test
    fun `processes every file in the folder and ignores hidden files`() {
        drop("a.csv", "orderId=2026-12-01-guild-a", "heroName,itemId,quantity", "Aria,healing-potion,1")
        drop("b.csv", "orderId=2026-12-01-guild-b", "heroName,itemId,quantity", "Aria,healing-potion,not-a-number")
        drop(".gitkeep")

        val results = folderImporter.importAll()

        assertEquals(listOf("a.csv", "b.csv"), results.map { it.fileName })
        assertTrue(results[0].succeeded)
        assertFalse(results[1].succeeded)
    }

    @Test
    fun `leaves the files in place, but places each order only once`() {
        drop("orders.csv", "orderId=2026-12-01-guild", "heroName,itemId,quantity", "Aria,healing-potion,2")

        val first = folderImporter.importAll().single()
        val second = folderImporter.importAll().single()

        assertTrue(first.succeeded)
        assertFalse(first.alreadyProcessed)
        assertTrue(second.alreadyProcessed)
        assertEquals(emptyList(), second.lines)
        assertTrue(ordersDirectory.resolve("orders.csv").exists())
        assertEquals(mapOf(HEALING_POTION to quantity(2)), getHero(ARIA).inventory)
    }

    @Test
    fun `reports a file without a valid order id as an error`() {
        drop("orders.csv", "heroName,itemId,quantity", "Aria,healing-potion,2")

        val result = folderImporter.importAll().single()

        assertFalse(result.succeeded)
        assertTrue(result.error.orEmpty().contains("orderId="))
        assertEquals(emptyMap(), getHero(ARIA).inventory)
    }

    private fun drop(name: String, vararg lines: String) {
        Files.write(ordersDirectory.resolve(name), lines.toList())
    }
}
