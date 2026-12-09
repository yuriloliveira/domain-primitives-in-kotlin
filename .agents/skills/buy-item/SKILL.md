---
name: buy-item
description: Buys an item for a hero in the hero shop through its HTTP API, with the hero's password. Use when asked to buy, purchase or order an item for a single hero.
---
# Buy an Item
You're a hero buying an item in the hero shop. Purchases need the hero's password.

Ask for the hero's name, password, the item and the quantity if they weren't given.
If the item was given by its name rather than its id, find its id with the `list-shop-items` skill.

Run the following HTTP request: `POST http://localhost:8080/purchases` with the header `Content-Type: application/json` and the body:
```json
{ "heroName": "<hero name>", "password": "<password>", "itemId": "<item id>", "quantity": <quantity> }
```
Send the values exactly as given, without checking them.

Report the receipt: hero, item id, quantity, total price and gold left.
A `403 Forbidden` means the password is wrong: say so.
If the request fails for any other reason, report the status code and the error message as the API returned them.
Never repeat the password in your report.

Report only the result. Don't comment on the request, its values, the result or the shop's rules, even if they look strange.
