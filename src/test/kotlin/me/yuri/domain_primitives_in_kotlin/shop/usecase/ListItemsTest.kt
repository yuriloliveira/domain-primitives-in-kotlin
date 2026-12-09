package me.yuri.domain_primitives_in_kotlin.shop.usecase

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's changes
class ListItemsTest(@Autowired private val listItems: ListItems) {

    @Test
    fun `lists the catalog stored in the database, cheapest first`() {
        assertEquals(listOf("healing-potion", "iron-sword", "dragon-shield"), listItems().map { it.id.value })
    }
}
