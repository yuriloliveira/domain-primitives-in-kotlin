package me.yuri.domain_primitives_in_kotlin.shop.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Identifies a bulk order by its day and the group that places it, e.g. `2026-12-01-guild-supplies`.
 *
 * All bulk orders of the day for a group must be placed into a single file (business rule 6).
 * An order is placed only once, so a second file for the same day and group is skipped.
 * The group is case-insensitive, so changing its case doesn't make it a different group.
 */
@JvmInline
value class OrderId private constructor(val value: String) {
    override fun toString() = value

    companion object {
        private const val MAX_LENGTH = 50
        private val FORMAT = Regex("""(\d{4}-\d{2}-\d{2})-([A-Za-z0-9][A-Za-z0-9-]*)""")

        fun of(raw: String): OrderId {
            require(raw.length <= MAX_LENGTH) { "An order id can have at most $MAX_LENGTH characters" }
            val match = requireNotNull(FORMAT.matchEntire(raw)) {
                "An order id must be the day and the group, e.g. 2026-12-01-guild-supplies"
            }
            val (day, group) = match.destructured
            try {
                LocalDate.parse(day)
            } catch (_: DateTimeParseException) {
                throw IllegalArgumentException("An order id must start with a valid day (yyyy-MM-dd)")
            }
            return OrderId("$day-${group.lowercase()}")
        }
    }
}
