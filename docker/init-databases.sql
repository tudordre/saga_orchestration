CREATE DATABASE IF NOT EXISTS product_db;
CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS payment_db;
CREATE DATABASE IF NOT EXISTS inventory_db;
CREATE DATABASE IF NOT EXISTS shipping_db;
CREATE DATABASE IF NOT EXISTS orchestrator_db;

GRANT ALL PRIVILEGES ON product_db.* TO 'saga'@'%';
GRANT ALL PRIVILEGES ON order_db.* TO 'saga'@'%';
GRANT ALL PRIVILEGES ON payment_db.* TO 'saga'@'%';
GRANT ALL PRIVILEGES ON inventory_db.* TO 'saga'@'%';
GRANT ALL PRIVILEGES ON shipping_db.* TO 'saga'@'%';
GRANT ALL PRIVILEGES ON orchestrator_db.* TO 'saga'@'%';
FLUSH PRIVILEGES;
