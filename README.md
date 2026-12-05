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
- Bulk order file (CSV) — a guild quartermaster submits many purchases at once
  - `heroName,itemId,quantity` header, one purchase per line
  - every file in `orders/` (relative to the project root) is processed on each startup; files are not moved or marked as processed

## Running
```
./mvnw spring-boot:run
```
The HTTP Web server listens on `http://localhost:8080`.

Once the application is ready, the bulk order files in `orders/` are processed on a background thread, so the web server is never blocked. The result of each line is logged. Disable it with `--shop.orders.import-on-startup=false`.
