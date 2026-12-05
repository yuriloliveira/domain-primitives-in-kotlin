CREATE TABLE item (
    id    VARCHAR(100) PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    price INT          NOT NULL
);

CREATE TABLE hero (
    name VARCHAR(100) PRIMARY KEY,
    gold INT          NOT NULL
);

CREATE TABLE inventory (
    hero_name VARCHAR(100) NOT NULL REFERENCES hero (name),
    item_id   VARCHAR(100) NOT NULL REFERENCES item (id),
    quantity  INT          NOT NULL,
    PRIMARY KEY (hero_name, item_id)
);

CREATE TABLE purchase (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    hero_name    VARCHAR(100) NOT NULL REFERENCES hero (name),
    item_id      VARCHAR(100) NOT NULL REFERENCES item (id),
    quantity     INT          NOT NULL,
    total        INT          NOT NULL,
    purchased_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
