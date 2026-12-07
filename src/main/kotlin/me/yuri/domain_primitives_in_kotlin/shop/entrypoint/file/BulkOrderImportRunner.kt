package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.file

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

/**
 * File entrypoint: once the application is ready (web server already listening),
 * processes every file in the orders folder on a background thread,
 * so it never blocks or delays the HTTP entrypoint.
 *
 * Disable it with `shop.orders.import-on-startup=false`.
 */
@Component
@ConditionalOnProperty(name = ["shop.orders.import-on-startup"], havingValue = "true", matchIfMissing = true)
class BulkOrderImportRunner(private val folderImporter: BulkOrderFolderImporter) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Async
    @EventListener(ApplicationReadyEvent::class)
    fun importOrders() {
        try {
            log.info("Bulk order import started: {}", folderImporter.directory)
            val files = folderImporter.importAll()
            if (files.isEmpty()) log.info("No files to process.")
            files.forEach(::report)
            log.info("Bulk order import finished: {} file(s) processed", files.size)
        } catch (e: Exception) {
            log.error("Bulk order import failed", e)
        }
    }

    private fun report(file: OrderFileResult) {
        log.info("--- {} ---", file.fileName)
        if (file.alreadyProcessed) {
            log.info("SKIPPED: order {} was already processed", file.orderId)
            return
        }
        file.error?.let { log.warn("could not read the file: {}", it) }
        file.lines.forEach { line ->
            when (line) {
                is OrderLineResult.Purchased -> with(line.receipt) {
                    log.info("line {}: OK       {} bought {} x {} for {} gold ({} gold left)", line.lineNumber, hero, quantity, itemId, total, goldLeft)
                }
                is OrderLineResult.Rejected ->
                    log.warn("line {}: REJECTED {}", line.lineNumber, line.reason)
            }
        }
        log.info("{}: {} (order {})", if (file.succeeded) "SUCCESS" else "FAILED", file.fileName, file.orderId)
    }
}
