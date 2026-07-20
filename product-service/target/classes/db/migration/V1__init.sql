CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    stock_quantity INT NOT NULL
);

INSERT INTO products (name, price, stock_quantity) VALUES
    ('Laptop Pro 15', 1299.99, 50),
    ('Wireless Mouse', 29.99, 200),
    ('Mechanical Keyboard', 89.99, 120),
    ('USB-C Hub', 49.99, 80),
    ('Monitor 27 inch', 349.99, 35);
