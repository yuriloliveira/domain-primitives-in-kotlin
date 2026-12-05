package me.yuri.domain_primitives_in_kotlin.shop.file

import me.yuri.domain_primitives_in_kotlin.shop.domain.ShopService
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
class BulkOrderFolderImporterTest(@Autowired private val shop: ShopService) {

    @TempDir
    lateinit var ordersDirectory: Path

    private val folderImporter by lazy {
        BulkOrderFolderImporter(BulkOrderImporter(shop), ordersDirectory.toString())
    }

    @Test
    fun `processes every file in the folder and ignores hidden files`() {
        drop("a.csv", "heroName,itemId,quantity", "Aria,healing-potion,1")
        drop("b.csv", "heroName,itemId,quantity", "Aria,healing-potion,not-a-number")
        drop(".gitkeep")

        val results = folderImporter.importAll()

        assertEquals(listOf("a.csv", "b.csv"), results.map { it.fileName })
        assertTrue(results[0].succeeded)
        assertFalse(results[1].succeeded)
    }

    @Test
    fun `leaves the files in place, so they are processed again on every run`() {
        drop("orders.csv", "heroName,itemId,quantity", "Aria,healing-potion,2")

        val first = folderImporter.importAll()
        val second = folderImporter.importAll()

        assertTrue(first.single().succeeded)
        assertTrue(second.single().succeeded)
        assertTrue(ordersDirectory.resolve("orders.csv").exists())
    }

    private fun drop(name: String, vararg lines: String) {
        Files.write(ordersDirectory.resolve(name), lines.toList())
    }
}
