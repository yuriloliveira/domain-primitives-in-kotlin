package me.yuri.domain_primitives_in_kotlin.shop.mcp

import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import me.yuri.domain_primitives_in_kotlin.shop.domain.ShopService
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

@Component
class ShopMcpTools(private val shop: ShopService) {

    @McpTool(name = "list_items", description = "List the items for sale in the shop")
    fun listItems(): List<Item> = shop.listItems()

    @McpTool(name = "get_hero", description = "Show a hero's gold and inventory")
    fun getHero(
        @McpToolParam(description = "The hero's name") name: String,
    ): Hero = shop.getHero(name)

    @McpTool(name = "buy_item", description = "Buy an item from the shop for a hero")
    fun buyItem(
        @McpToolParam(description = "The hero's name") heroName: String,
        @McpToolParam(description = "The item id, as list_items returns it") itemId: String,
        @McpToolParam(description = "How many to buy") quantity: Int,
    ): Receipt = shop.buyItem(heroName, itemId, quantity)
}
