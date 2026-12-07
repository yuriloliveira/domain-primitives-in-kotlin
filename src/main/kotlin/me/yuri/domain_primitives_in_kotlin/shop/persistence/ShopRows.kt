package me.yuri.domain_primitives_in_kotlin.shop.persistence

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.MappedCollection
import org.springframework.data.relational.core.mapping.Table

// How the shop is stored in the database. These types never leave the persistence package:
// ShopRepository turns them into domain objects.
// Names given explicitly are quoted as written, so they are in upper case: that is how H2 stores unquoted identifiers.

@Table("ITEM")
data class ItemRow(
    @Id val id: String,
    val name: String,
    val price: Int,
)

/** A hero and their inventory form one aggregate: loading a hero also loads what they own. */
@Table("HERO")
data class HeroRow(
    @Id val name: String,
    val gold: Int,
    @MappedCollection(idColumn = "HERO_NAME", keyColumn = "ITEM_ID")
    val inventory: Map<String, InventoryRow> = emptyMap(),
)

@Table("INVENTORY")
data class InventoryRow(
    val quantity: Int,
)

/** purchased_at is left out, so the database fills it in. */
@Table("PURCHASE")
data class PurchaseRow(
    @Id val id: Long? = null,
    val heroName: String,
    val itemId: String,
    val quantity: Int,
    val total: Int,
)

/** A hero's password, kept apart from the hero so it is never loaded with them, nor shown with them. */
@Table("PASSWORD_BOOK")
data class PasswordRow(
    @Id val heroName: String,
    val password: String,
)

/** processed_at is left out, so the database fills it in. */
@Table("PROCESSED_ORDER")
data class ProcessedOrderRow(
    @Id val orderId: String,
)
