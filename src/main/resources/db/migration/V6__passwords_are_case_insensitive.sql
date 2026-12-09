-- Passwords are case-insensitive (business rule 5): the shop now keeps them in lower case,
-- so passwords registered before in another case still match.
UPDATE password_book SET password = LOWER(password);
