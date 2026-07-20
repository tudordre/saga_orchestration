CREATE TABLE product_stock (
    product_id BIGINT PRIMARY KEY,
    quantity INT NOT NULL
);

INSERT INTO product_stock (product_id, quantity) VALUES
    (1, 50),
    (2, 200),
    (3, 120),
    (4, 80),
    (5, 35);

CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(32) NOT NULL
);

CREATE TABLE processed_events (
    event_id VARCHAR(36) PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL
);
