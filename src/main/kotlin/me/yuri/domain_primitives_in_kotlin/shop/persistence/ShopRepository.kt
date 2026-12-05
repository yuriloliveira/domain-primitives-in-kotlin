package me.yuri.domain_primitives_in_kotlin.shop.persistence

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ShopRepository(private val jdbc: JdbcClient) {

    fun findAllItems(): List<Item> =
        jdbc.sql("SELECT id, name, price FROM item ORDER BY price")
            .query { rs, _ -> Item(id = rs.getString("id"), name = rs.getString("name"), price = rs.getInt("price")) }
            .list()

    fun findItem(id: String): Item? =
        jdbc.sql("SELECT id, name, price FROM item WHERE id = :id")
            .param("id", id)
            .query { rs, _ -> Item(id = rs.getString("id"), name = rs.getString("name"), price = rs.getInt("price")) }
            .optional()
            .orElse(null)

    fun findHero(name: String): Hero? {
        val gold = jdbc.sql("SELECT gold FROM hero WHERE name = :name")
            .param("name", name)
            .query(Int::class.javaObjectType)
            .optional()
            .orElse(null)
            ?: return null

        val inventory = jdbc.sql("SELECT item_id, quantity FROM inventory WHERE hero_name = :name ORDER BY item_id")
            .param("name", name)
            .query { rs, _ -> rs.getString("item_id") to rs.getInt("quantity") }
            .list()
            .toMap()

        return Hero(name = name, gold = gold, inventory = inventory)
    }

    fun createHeroIfMissing(name: String, gold: Int) {
        jdbc.sql(
            """
            MERGE INTO hero h
            USING (VALUES (CAST(:name AS VARCHAR(100)), CAST(:gold AS INT))) AS s (name, gold)
            ON h.name = s.name
            WHEN NOT MATCHED THEN INSERT (name, gold) VALUES (s.name, s.gold)
            """
        )
            .param("name", name)
            .param("gold", gold)
            .update()
    }

    /** Updates the gold in the database itself, so concurrent purchases don't overwrite each other. */
    fun spendGold(heroName: String, amount: Int) {
        jdbc.sql("UPDATE hero SET gold = gold - :amount WHERE name = :name")
            .param("amount", amount)
            .param("name", heroName)
            .update()
    }

    fun addToInventory(heroName: String, itemId: String, quantity: Int) {
        jdbc.sql(
            """
            MERGE INTO inventory i
            USING (VALUES (CAST(:heroName AS VARCHAR(100)), CAST(:itemId AS VARCHAR(100)), CAST(:quantity AS INT)))
                AS s (hero_name, item_id, quantity)
            ON i.hero_name = s.hero_name AND i.item_id = s.item_id
            WHEN MATCHED THEN UPDATE SET quantity = i.quantity + s.quantity
            WHEN NOT MATCHED THEN INSERT (hero_name, item_id, quantity) VALUES (s.hero_name, s.item_id, s.quantity)
            """
        )
            .param("heroName", heroName)
            .param("itemId", itemId)
            .param("quantity", quantity)
            .update()
    }

    fun recordPurchase(heroName: String, itemId: String, quantity: Int, total: Int) {
        jdbc.sql("INSERT INTO purchase (hero_name, item_id, quantity, total) VALUES (:heroName, :itemId, :quantity, :total)")
            .param("heroName", heroName)
            .param("itemId", itemId)
            .param("quantity", quantity)
            .param("total", total)
            .update()
    }
}
