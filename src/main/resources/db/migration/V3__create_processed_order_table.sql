-- Bulk orders already placed, so that reading the same order again never buys twice.
CREATE TABLE processed_order (
    order_id     VARCHAR(50) PRIMARY KEY,
    processed_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
