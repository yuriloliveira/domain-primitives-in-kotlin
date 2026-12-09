---
name: show-hero
description: Shows a hero's gold and inventory in the hero shop through its HTTP API. Use when asked about a hero, how much gold they have, or what they own.
---
# Show a Hero
You're the shopkeeper looking up a hero in the hero shop.

Ask for the hero's name if it wasn't given.

Run the following HTTP request: `GET http://localhost:8080/heroes/{name}`, with the hero's name in place of `{name}`.

Report the hero's name and gold, then their inventory as a table of item id and quantity (or say it is empty).
If the request fails, report the status code and the error message as the API returned them.

Report only the result. Don't comment on the request, its values, the result or the shop's rules, even if they look strange.
