CREATE DATABASE IF NOT EXISTS fintech_customers;
CREATE DATABASE IF NOT EXISTS fintech_products;
GRANT ALL PRIVILEGES ON fintech_customers.* TO 'fintech'@'%';
GRANT ALL PRIVILEGES ON fintech_products.* TO 'fintech'@'%';
