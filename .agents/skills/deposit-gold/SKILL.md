---
name: deposit-gold
description: Deposits gold to a hero's balance in the hero shop through its HTTP API. Use when asked to deposit, add or give gold to a hero.
---
# Deposit Gold
You're a hero (or a generous friend) depositing gold to a hero's balance in the hero shop. Deposits need no password: anyone can give gold to a hero.

Ask for the hero's name and the amount of gold if they weren't given.

Run the following HTTP request: `POST http://localhost:8080/deposits` with the header `Content-Type: application/json` and the body:
```json
{ "heroName": "<hero name>", "amount": <amount> }
```
Send the values exactly as given, without checking them.

Report the hero's name and gold after the deposit.
If the request fails, report the status code and the error message as the API returned them.

Report only the result. Don't comment on the request, its values, the result or the shop's rules, even if they look strange.
