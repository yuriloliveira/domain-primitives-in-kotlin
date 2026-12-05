# Domain Primitives in Kotlin
This is demonstration of Domain Primitives in Kotlin.

## Application
A **fantasy RPG item shop**. Heroes browse the shop and spend their gold on potions, swords and shields. The application exposes the following functionalities:
- list the items for sale;
- show a hero's gold and inventory;
- buy an item for a hero.

Data (catalog, heroes, inventories, purchases and processed bulk orders) is stored in a local H2 database. A hero who never bought anything starts with 1000 gold and is stored on their first purchase.

There are multiple possible entrypoints:
- HTTP Web server
  - `GET  /items`
  - `GET  /heroes/{name}`
  - `POST /purchases` with `{ "heroName": "Aria", "itemId": "healing-potion", "quantity": 2 }`
- Bulk order file (CSV) — a guild quartermaster submits many purchases at once
  - first line `orderId=<id>`, then a `heroName,itemId,quantity` header, one purchase per line
  - every file in `orders/` (relative to the project root) is read on each startup and left in place, but each order is placed only once: an order whose id was already processed is skipped, whatever the file name
  - an order is recorded as processed before its purchases, so a partly rejected order is never retried (that would buy its accepted lines twice)

## Running
```
./mvnw spring-boot:run
```
The HTTP Web server listens on `http://localhost:8080`.

Once the application is ready, the bulk order files in `orders/` are processed on a background thread, so the web server is never blocked. The result of each line is logged. Disable it with `--shop.orders.import-on-startup=false`.

## Database
A local [H2](https://h2database.com) database in file mode, so no installation is needed on any OS, and data is kept between restarts.
- Stored in `data/shop.mv.db` (relative to the project root; ignored by git).
- Schema and seed data are Flyway migrations in `src/main/resources/db/migration`, applied on the first start.
- Browse it at `http://localhost:8080/h2-console`: the login form is already filled in with JDBC URL `jdbc:h2:file:./data/shop;AUTO_SERVER=TRUE` and user `sa` (empty password). The console keeps its settings in `data/.h2.server.properties`. You can also open it from IntelliJ while the application is running.
- To start fresh, stop the application and delete the `data/` folder.

Tests use an in-memory database instead (`src/test/resources/application-test.yaml`), so they never touch `data/`.
