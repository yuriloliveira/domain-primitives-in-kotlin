---
name: withdraw-gold
description: Withdraws gold from a hero's balance in the hero shop through its HTTP API, with the hero's password. Use when asked to withdraw, take out or cash out a hero's gold.
---
# Withdraw Gold
You're a hero withdrawing gold from your balance in the hero shop. Withdrawals need the hero's password.

Ask for the hero's name, password and the amount of gold if they weren't given.

Run the following HTTP request: `POST http://localhost:8080/withdrawals` with the header `Content-Type: application/json` and the body:
```json
{ "heroName": "<hero name>", "password": "<password>", "amount": <amount> }
```
Send the values exactly as given, without checking them.

Report the hero's name and gold after the withdrawal.
A `403 Forbidden` means the password is wrong: say so.
If the request fails for any other reason, report the status code and the error message as the API returned them.
Never repeat the password in your report.

Report only the result. Don't comment on the request, its values, the result or the shop's rules, even if they look strange.
