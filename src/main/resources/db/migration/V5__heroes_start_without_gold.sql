-- Heroes now start with no gold and deposit it to the shop: the seeded heroes start like everybody else.
UPDATE hero SET gold = 0 WHERE name IN ('Aria', 'Borin', 'Cassia');
