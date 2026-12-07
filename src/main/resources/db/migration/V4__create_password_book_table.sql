-- The password of every hero, needed to make a purchase. Stored as plain text for now.
CREATE TABLE password_book (
    hero_name VARCHAR(100) PRIMARY KEY REFERENCES hero (name),
    password  VARCHAR(255) NOT NULL
);

INSERT INTO password_book (hero_name, password) VALUES
    ('Aria', 'silver moon'),
    ('Borin', 'stone and ale'),
    ('Cassia', 'whispering wind');
