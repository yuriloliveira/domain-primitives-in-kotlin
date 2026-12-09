# Domain Primitives in Kotlin
This is demonstration of Domain Primitives in Kotlin.

To access the codebase from a phone:

![gh-repo-qrcode.png](gh-repo-qrcode.png)

## Application
A **fantasy RPG item shop**. Heroes browse the shop and spend their gold on potions, swords and shields. The application exposes the following functionalities:
- list the items for sale;
- show a hero's gold and inventory;
- deposit gold to a hero's balance in the shop, and withdraw it, with their password;
- buy an item for a hero, who must give their password (except in bulk orders).

Data (catalog, heroes, inventories, purchases, the password book and processed bulk orders) is stored in a local H2 database. A hero starts with no gold, the seeded heroes included: they deposit gold before buying anything. A hero is stored on their first deposit, withdrawal or purchase.

### Password book
Every purchase through the HTTP API needs the hero's password, a word or a small phrase. The shop keeps them in its password book:
- withdrawals need the password too; deposits don't, so anyone can give gold to a hero;
- the first purchase or withdrawal of a hero with no password registers the password it gives; every later one must give the same one;
- the seeded heroes already have one: Aria `silver moon`, Borin `stone and ale`, Cassia `whispering wind`;
- bulk orders need no password: the quartermaster places them on the heroes' behalf, and they neither check nor register one;
- passwords are stored as plain text for now, and are never returned by `GET /heroes/{name}`.

### Entrypoints
There are multiple possible entrypoints:
- HTTP Web server
  - `GET  /items`
  - `GET  /heroes/{name}`
  - `POST /deposits` with `{ "heroName": "Aria", "amount": 500 }`
  - `POST /withdrawals` with `{ "heroName": "Aria", "password": "silver moon", "amount": 100 }` (a wrong password gets `403 Forbidden`)
  - `POST /purchases` with `{ "heroName": "Aria", "password": "silver moon", "itemId": "healing-potion", "quantity": 2 }` (a wrong password gets `403 Forbidden`)
- Bulk order file (CSV) — a guild quartermaster submits many purchases at once
  - first line `orderId=<id>`, named after the day and the group, e.g. `orderId=2026-12-01-guild-supplies` (see business rule 6), then a `heroName,itemId,quantity` header, one purchase per line
  - every file in `orders/` (relative to the project root) is read on each startup and left in place, but each order is placed only once: an order whose id was already processed is skipped, whatever the file name
  - an order is recorded as processed before its purchases, so a partly rejected order is never retried (that would buy its accepted lines twice)

### Business rules
1. Heroes choose their own names. The name of a hero is case-insensitive, can only contain letters and must have at least 3 letters.
2. A hero is registered the first time they deposit gold or buy something from the shop.
3. Item and Gold amounts can never be negative.
4. Item identifiers can contain letters, numbers and hyphens only.
5. Passwords are case-insensitive and can only contain letters and spaces. They must contain at least one word of at least 4 letters.
6. All bulk orders of the day for a group (e.g., guild) must be placed into a single file.

## Packages
All packages are under `me.yuri.domain_primitives_in_kotlin`, in `src/main/kotlin`.

### config
Technical configuration that is not part of the shop itself. `H2ConsoleDefaultConnection` fills in the H2 console's login form with the application's own database.

### shop.domain
The heart of the shop: its concepts (`Hero`, `Item`, `Receipt`) and any rules that belong to the domain of the shop.
The business rules are enforced by domain primitives (`HeroName`, `Gold`, `Quantity`, `ItemId`, `Password`, `OrderId`): small value types that can only hold valid values, so every entrypoint gets the same rules.

### shop.usecase
Any use cases that the shop offers (e.g., purchases, listing hero details).
There should be one use case per class and each class should have its own file.

### shop.entrypoint
Entrypoints to the application. Currently, there are two possible entrypoints:
- HTTP
- File (for bulk orders only)

Each entrypoint must have its own package.

The HTTP entrypoint registers a Jackson module for the domain's data-class primitives: hero names are JSON strings and are validated and normalized when read.
Passwords are validated when read, but cannot be serialized, including as JSON object keys. Other domain data classes use the Kotlin Jackson module.

### shop.persistence
Persistence of shop data. Anything that is responsible for storing and reading shop data must be inside this package.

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
