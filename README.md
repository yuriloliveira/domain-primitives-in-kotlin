# Domain Primitives in Kotlin
This is demonstration of Domain Primitives in Kotlin.

## Application
A **fantasy RPG item shop**. Heroes browse the shop and spend their gold on potions, swords and shields. The application exposes the following functionalities:
- list the items for sale;
- show a hero's gold and inventory;
- buy an item for a hero.

The implementation is a dummy for now: a hardcoded catalog and hero, no persistence.

There are multiple possible entrypoints:
- HTTP Web server
  - `GET  /shop/items`
  - `GET  /shop/heroes/{name}`
  - `POST /shop/purchases` with `{ "heroName": "Aria", "itemId": "healing-potion", "quantity": 2 }`
- MCP Server (Streamable HTTP at `/mcp`)
  - `list_items`, `get_hero`, `buy_item`

## Running
```
./mvnw spring-boot:run
```
The HTTP server and the MCP server both listen on `http://localhost:8080`.
