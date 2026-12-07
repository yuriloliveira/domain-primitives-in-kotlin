package me.yuri.domain_primitives_in_kotlin.shop.persistence

import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.Repository

/** The catalog is read-only for the application, so only the reads are exposed. */
interface ItemRepository : Repository<ItemRow, String> {

    fun findAllByOrderByPrice(): List<ItemRow>

    fun findById(id: String): ItemRow?
}

/**
 * Heroes are changed with targeted statements instead of saving the whole aggregate:
 * the database does the arithmetic, so concurrent purchases don't overwrite each other.
 */
interface HeroRepository : Repository<HeroRow, String> {

    fun findById(name: String): HeroRow?

    @Modifying
    @Query(
        """
        MERGE INTO hero h
        USING (VALUES (CAST(:name AS VARCHAR(100)), CAST(:gold AS INT))) AS s (name, gold)
        ON h.name = s.name
        WHEN NOT MATCHED THEN INSERT (name, gold) VALUES (s.name, s.gold)
        """
    )
    fun createIfMissing(name: String, gold: Int)

    @Modifying
    @Query("UPDATE hero SET gold = gold + :amount WHERE name = :name")
    fun addGold(name: String, amount: Int)

    @Modifying
    @Query("UPDATE hero SET gold = gold - :amount WHERE name = :name")
    fun spendGold(name: String, amount: Int)

    @Modifying
    @Query(
        """
        MERGE INTO inventory i
        USING (VALUES (CAST(:heroName AS VARCHAR(100)), CAST(:itemId AS VARCHAR(100)), CAST(:quantity AS INT)))
            AS s (hero_name, item_id, quantity)
        ON i.hero_name = s.hero_name AND i.item_id = s.item_id
        WHEN MATCHED THEN UPDATE SET quantity = i.quantity + s.quantity
        WHEN NOT MATCHED THEN INSERT (hero_name, item_id, quantity) VALUES (s.hero_name, s.item_id, s.quantity)
        """
    )
    fun addToInventory(heroName: String, itemId: String, quantity: Int)
}

interface PurchaseRepository : CrudRepository<PurchaseRow, Long>

interface PasswordBookRepository : Repository<PasswordRow, String> {

    fun findById(heroName: String): PasswordRow?

    /** Inserts the password only if the hero has none: an existing password is never overwritten. */
    @Modifying
    @Query(
        """
        MERGE INTO password_book p
        USING (VALUES (CAST(:heroName AS VARCHAR(100)), CAST(:password AS VARCHAR(255)))) AS s (hero_name, password)
        ON p.hero_name = s.hero_name
        WHEN NOT MATCHED THEN INSERT (hero_name, password) VALUES (s.hero_name, s.password)
        """
    )
    fun registerIfMissing(heroName: String, password: String)
}

interface ProcessedOrderRepository : Repository<ProcessedOrderRow, String> {

    /**
     * Records the order as processed, unless it already is. Returns the number of rows inserted:
     * 1 for the first claim, 0 if the order was already processed.
     * The primary key keeps two concurrent claims of the same order from both succeeding.
     */
    @Modifying
    @Query(
        """
        MERGE INTO processed_order p
        USING (VALUES (CAST(:orderId AS VARCHAR(50)))) AS s (order_id)
        ON p.order_id = s.order_id
        WHEN NOT MATCHED THEN INSERT (order_id) VALUES (s.order_id)
        """
    )
    fun claim(orderId: String): Int
}
