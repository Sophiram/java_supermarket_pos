-- ============================================
--   Supermarket POS System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS supermarket_pos




    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE supermarket_pos;

-- ── Users ────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
                                     id         INT AUTO_INCREMENT PRIMARY KEY,
                                     username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    role       ENUM('admin','cashier') NOT NULL DEFAULT 'cashier',
    active     TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ── Categories ───────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
                                          id   INT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(80) NOT NULL UNIQUE
    );

-- ── Products ─────────────────────────────────
CREATE TABLE IF NOT EXISTS products (
                                        id          INT AUTO_INCREMENT PRIMARY KEY,
                                        barcode     VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(150)   NOT NULL,
    category_id INT,
    unit        VARCHAR(30)    NOT NULL DEFAULT 'pcs',
    cost_price  DECIMAL(12,2)  NOT NULL DEFAULT 0,
    sell_price  DECIMAL(12,2)  NOT NULL DEFAULT 0,
    stock_qty   INT            NOT NULL DEFAULT 0,
    min_stock   INT            NOT NULL DEFAULT 5,
    active      TINYINT(1)     NOT NULL DEFAULT 1,
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
    );

-- ── Sales Header ─────────────────────────────
CREATE TABLE IF NOT EXISTS sales (
                                     id           INT AUTO_INCREMENT PRIMARY KEY,
                                     invoice_no   VARCHAR(30)   NOT NULL UNIQUE,
    user_id      INT           NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    discount     DECIMAL(12,2) NOT NULL DEFAULT 0,
    grand_total  DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount  DECIMAL(12,2) NOT NULL DEFAULT 0,
    change_amt   DECIMAL(12,2) NOT NULL DEFAULT 0,
    payment_type ENUM('cash','card') NOT NULL DEFAULT 'cash',
    sale_date    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- ── Sale Items ───────────────────────────────
CREATE TABLE IF NOT EXISTS sale_items (
                                          id         INT AUTO_INCREMENT PRIMARY KEY,
                                          sale_id    INT           NOT NULL,
                                          product_id INT           NOT NULL,
                                          qty        INT           NOT NULL DEFAULT 1,
                                          unit_price DECIMAL(12,2) NOT NULL,
    subtotal   DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (sale_id)    REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
    );

-- ── Stock Logs ───────────────────────────────
CREATE TABLE IF NOT EXISTS stock_logs (
                                          id         INT AUTO_INCREMENT PRIMARY KEY,
                                          product_id INT         NOT NULL,
                                          type       ENUM('in','out','adjust') NOT NULL,
    qty        INT         NOT NULL,
    note       VARCHAR(200),
    user_id    INT,
    log_date   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (user_id)    REFERENCES users(id)
    );

-- ============================================
--   Seed Data
-- ============================================

INSERT INTO users (username, password, full_name, role) VALUES
                                                            ('admin',   'admin123',    'System Admin',   'admin'),
                                                            ('cashier1','cashier123',  'Sok Dara',       'cashier'),
                                                            ('cashier2','cashier123',  'Chan Ratha',     'cashier');

INSERT INTO categories (name) VALUES
                                  ('Beverages'),('Snacks'),('Dairy'),('Bakery'),
                                  ('Meat & Seafood'),('Fruits & Vegetables'),
                                  ('Personal Care'),('Household'),('Frozen Food');

INSERT INTO products (barcode,name,category_id,unit,cost_price,sell_price,stock_qty,min_stock) VALUES
                                                                                                   ('8851234001','Coca-Cola 330ml',        1,'can',  0.50, 0.80, 200,20),
                                                                                                   ('8851234002','Pepsi 330ml',            1,'can',  0.50, 0.80, 180,20),
                                                                                                   ('8851234003','Water Dasani 600ml',     1,'bottle',0.25,0.45, 300,30),
                                                                                                   ('8851234004','Orange Juice 1L',        1,'box',  1.20, 1.80, 100,10),
                                                                                                   ('8851234005','Lays Original 70g',      2,'pcs',  0.60, 1.00, 150,15),
                                                                                                   ('8851234006','Pringles 150g',          2,'pcs',  1.40, 2.20,  80,10),
                                                                                                   ('8851234007','Oreo 137g',              2,'pcs',  0.90, 1.40, 120,15),
                                                                                                   ('8851234008','Fresh Milk 1L',          3,'box',  1.00, 1.60,  90,10),
                                                                                                   ('8851234009','Yogurt Strawberry 150g', 3,'cup',  0.70, 1.10,  60,10),
                                                                                                   ('8851234010','White Bread',            4,'loaf', 0.80, 1.30,  50, 5),
                                                                                                   ('8851234011','Croissant 4pcs',         4,'pack', 1.20, 1.90,  40, 5),
                                                                                                   ('8851234012','Chicken Breast 500g',    5,'pack', 2.50, 3.80,  60, 8),
                                                                                                   ('8851234013','Fresh Salmon 300g',      5,'pack', 4.00, 6.00,  30, 5),
                                                                                                   ('8851234014','Banana 1kg',             6,'kg',   0.50, 0.90,  80,10),
                                                                                                   ('8851234015','Apple Fuji 1kg',         6,'kg',   1.20, 1.90,  70,10),
                                                                                                   ('8851234016','Shampoo Pantene 200ml',  7,'btl',  1.80, 2.80,  50, 5),
                                                                                                   ('8851234017','Toothpaste Colgate 100g',7,'pcs',  0.90, 1.40,  60, 5),
                                                                                                   ('8851234018','Dish Soap 500ml',        8,'btl',  0.80, 1.30,  70, 8),
                                                                                                   ('8851234019','Laundry Powder 1kg',     8,'bag',  2.00, 3.20,  40, 5),
                                                                                                   ('8851234020','Ice Cream Vanilla 500ml',9,'cup',  1.50, 2.40,  35, 5);