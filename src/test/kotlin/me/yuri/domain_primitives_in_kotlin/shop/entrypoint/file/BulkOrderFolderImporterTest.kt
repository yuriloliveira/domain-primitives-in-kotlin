package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import me.yuri.domain_primitives_in_kotlin.shop.usecase.GetHero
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
) {

    @TempDir
    lateinit var ordersDirectory: Path

    private val folderImporter by lazy {
        BulkOrderFolderImporter(importer, ordersDirectory.toString())
    }

    @Test
    fun `processes every file in the folder and ignores hidden files`() {
        drop("a.csv", "orderId=order-a", "heroName,itemId,quantity", "Aria,healing-potion,1")
        drop("b.csv", "orderId=order-b", "heroName,itemId,quantity", "Aria,healing-potion,not-a-number")
        drop(".gitkeep")

        val results = folderImporter.importAll()

        assertEquals(listOf("a.csv", "b.csv"), results.map { it.fileName })
        assertTrue(results[0].succeeded)
        assertFalse(results[1].succeeded)
    }

    @Test
    fun `leaves the files in place, but places each order only once`() {
        drop("orders.csv", "orderId=order-1", "heroName,itemId,quantity", "Aria,healing-potion,2")

        val first = folderImporter.importAll().single()
        val second = folderImporter.importAll().single()

        assertTrue(first.succeeded)
        assertFalse(first.alreadyProcessed)
        assertTrue(second.alreadyProcessed)
        assertEquals(emptyList(), second.lines)
        assertTrue(ordersDirectory.resolve("orders.csv").exists())
        assertEquals(mapOf("healing-potion" to 2), getHero("Aria").inventory)
    }

    @Test
    fun `reports a file without a valid order id as an error`() {
        drop("orders.csv", "heroName,itemId,quantity", "Aria,healing-potion,2")

        val result = folderImporter.importAll().single()

        assertFalse(result.succeeded)
        assertTrue(result.error.orEmpty().contains("orderId="))
        assertEquals(emptyMap(), getHero("Aria").inventory)
    }

    private fun drop(name: String, vararg lines: String) {
        Files.write(ordersDirectory.resolve(name), lines.toList())
    }
}
