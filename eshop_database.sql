-- ============================================
--  E-SHOP DATABASE SCHEMA
--  Mini Project | Group A + B
--  Technology: Java (NetBeans) + MySQL
-- ============================================

CREATE DATABASE IF NOT EXISTS eshop_db;
USE eshop_db;

-- -----------------------------------------------
-- TABLE: users
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    full_name   VARCHAR(100),
    role        ENUM('admin','customer') DEFAULT 'customer',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------
-- TABLE: categories
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL,
    description   TEXT
);

-- -----------------------------------------------
-- TABLE: products
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    product_name  VARCHAR(150) NOT NULL,
    description   TEXT,
    price         DECIMAL(10,2) NOT NULL,
    stock_qty     INT DEFAULT 0,
    category_id   INT,
    image_path    VARCHAR(255),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

-- -----------------------------------------------
-- TABLE: orders
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    order_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    order_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount  DECIMAL(10,2),
    status        ENUM('Pending','Processing','Shipped','Delivered','Cancelled') DEFAULT 'Pending',
    shipping_addr VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- -----------------------------------------------
-- TABLE: order_items
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS order_items (
    item_id       INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL,
    unit_price    DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- -----------------------------------------------
-- SAMPLE DATA
-- -----------------------------------------------
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin',    'admin123',    'admin@eshop.com',   'Admin User',      'admin'),
('john_doe', 'pass123',     'john@email.com',    'John Doe',        'customer'),
('jane_sm',  'pass456',     'jane@email.com',    'Jane Smith',      'customer');

INSERT INTO categories (category_name, description) VALUES
('Electronics',  'Electronic gadgets and devices'),
('Clothing',     'Fashion and apparel'),
('Books',        'Books and stationery'),
('Home & Kitchen','Home and kitchen products');

INSERT INTO products (product_name, description, price, stock_qty, category_id) VALUES
('Smartphone X10',    'Latest 5G smartphone',         29999.00, 50,  1),
('Laptop Pro 15',     '15-inch laptop, 16GB RAM',     75000.00, 20,  1),
('Wireless Earbuds',  'Noise-cancelling earbuds',      3499.00, 100, 1),
('Men\'s T-Shirt',    'Cotton round-neck t-shirt',      599.00, 200, 2),
('Jeans Classic',     'Slim fit denim jeans',          1299.00, 150, 2),
('Java Programming',  'Core Java for beginners',        499.00,  75, 3),
('DBMS Concepts',     'Database management systems',    399.00,  60, 3),
('Coffee Maker',      'Automatic drip coffee maker',   2499.00,  30, 4);

INSERT INTO orders (user_id, total_amount, status, shipping_addr) VALUES
(2, 33498.00, 'Delivered',  '123 MG Road, Pune, MH 411001'),
(3,  1898.00, 'Shipped',    '45 Lake View, Mumbai, MH 400001'),
(2,  2499.00, 'Pending',    '123 MG Road, Pune, MH 411001');

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 29999.00),
(1, 3, 1,  3499.00),
(2, 4, 1,   599.00),
(2, 5, 1,  1299.00),
(3, 8, 1,  2499.00);
