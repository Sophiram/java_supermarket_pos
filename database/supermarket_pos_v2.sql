-- ============================================================
--   SuperMarket POS v2.0 - Full Database
--   Orange + Navy Blue Theme
-- ============================================================

CREATE DATABASE IF NOT EXISTS supermarket_pos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE supermarket_pos;

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
                                     id         INT AUTO_INCREMENT PRIMARY KEY,
                                     username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    role       ENUM('admin','cashier','manager') NOT NULL DEFAULT 'cashier',
    phone      VARCHAR(20),
    email      VARCHAR(100),
    avatar     VARCHAR(200),
    active     TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ── Categories ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
                                          id   INT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(80) NOT NULL UNIQUE,
    icon VARCHAR(10) DEFAULT '📦'
    );

-- ── Products ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS products (
                                        id          INT AUTO_INCREMENT PRIMARY KEY,
                                        barcode     VARCHAR(50)   NOT NULL UNIQUE,
    name        VARCHAR(150)  NOT NULL,
    name_kh     VARCHAR(150),
    category_id INT,
    unit        VARCHAR(30)   NOT NULL DEFAULT 'pcs',
    cost_price  DECIMAL(12,2) NOT NULL DEFAULT 0,
    sell_price  DECIMAL(12,2) NOT NULL DEFAULT 0,
    stock_qty   INT           NOT NULL DEFAULT 0,
    min_stock   INT           NOT NULL DEFAULT 5,
    image_path  VARCHAR(200),
    active      TINYINT(1)    NOT NULL DEFAULT 1,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
    );

-- ── Customers ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS customers (
                                         id           INT AUTO_INCREMENT PRIMARY KEY,
                                         code         VARCHAR(20)  NOT NULL UNIQUE,
    name         VARCHAR(100) NOT NULL,
    phone        VARCHAR(20)  UNIQUE,
    email        VARCHAR(100),
    address      TEXT,
    loyalty_pts  INT          NOT NULL DEFAULT 0,
    total_spent  DECIMAL(14,2) NOT NULL DEFAULT 0,
    tier         ENUM('bronze','silver','gold','platinum') NOT NULL DEFAULT 'bronze',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ── Promotions ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS promotions (
                                          id           INT AUTO_INCREMENT PRIMARY KEY,
                                          code         VARCHAR(30)  NOT NULL UNIQUE,
    name         VARCHAR(100) NOT NULL,
    type         ENUM('percent','fixed','buy_x_get_y') NOT NULL,
    value        DECIMAL(10,2) NOT NULL DEFAULT 0,
    min_purchase DECIMAL(10,2) NOT NULL DEFAULT 0,
    max_discount DECIMAL(10,2),
    usage_limit  INT,
    used_count   INT          NOT NULL DEFAULT 0,
    start_date   DATE,
    end_date     DATE,
    active       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ── Sales ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS sales (
                                     id            INT AUTO_INCREMENT PRIMARY KEY,
                                     invoice_no    VARCHAR(30)   NOT NULL UNIQUE,
    user_id       INT           NOT NULL,
    customer_id   INT,
    promotion_id  INT,
    total_amount  DECIMAL(12,2) NOT NULL DEFAULT 0,
    discount      DECIMAL(12,2) NOT NULL DEFAULT 0,
    grand_total   DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount   DECIMAL(12,2) NOT NULL DEFAULT 0,
    change_amt    DECIMAL(12,2) NOT NULL DEFAULT 0,
    payment_type  ENUM('cash','card','khqr','aba','wing','acleda') NOT NULL DEFAULT 'cash',
    payment_ref   VARCHAR(100),
    payment_status ENUM('pending','paid','failed') NOT NULL DEFAULT 'paid',
    loyalty_pts_earned INT NOT NULL DEFAULT 0,
    loyalty_pts_used   INT NOT NULL DEFAULT 0,
    note          TEXT,
    sale_date     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)      REFERENCES users(id),
    FOREIGN KEY (customer_id)  REFERENCES customers(id) ON DELETE SET NULL,
    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE SET NULL
    );

-- ── Sale Items ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS sale_items (
                                          id         INT AUTO_INCREMENT PRIMARY KEY,
                                          sale_id    INT           NOT NULL,
                                          product_id INT           NOT NULL,
                                          qty        INT           NOT NULL DEFAULT 1,
                                          unit_price DECIMAL(12,2) NOT NULL,
    discount   DECIMAL(12,2) NOT NULL DEFAULT 0,
    subtotal   DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (sale_id)    REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
    );

-- ── Stock Logs ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS stock_logs (
                                          id         INT AUTO_INCREMENT PRIMARY KEY,
                                          product_id INT         NOT NULL,
                                          type       ENUM('in','out','adjust','return') NOT NULL,
    qty        INT         NOT NULL,
    note       VARCHAR(200),
    user_id    INT,
    log_date   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (user_id)    REFERENCES users(id)
    );

-- ── Attendance ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS attendance (
                                          id         INT AUTO_INCREMENT PRIMARY KEY,
                                          user_id    INT      NOT NULL,
                                          check_in   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          check_out  DATETIME,
                                          work_hours DECIMAL(5,2),
    note       VARCHAR(200),
    FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- ── Payment Transactions ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS payment_transactions (
                                                    id           INT AUTO_INCREMENT PRIMARY KEY,
                                                    sale_id      INT          NOT NULL,
                                                    method       VARCHAR(20)  NOT NULL,
    amount       DECIMAL(12,2) NOT NULL,
    currency     VARCHAR(5)   NOT NULL DEFAULT 'USD',
    reference_no VARCHAR(100),
    qr_code      TEXT,
    status       ENUM('pending','success','failed','expired') NOT NULL DEFAULT 'pending',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at DATETIME,
    FOREIGN KEY (sale_id) REFERENCES sales(id)
    );

-- ============================================================
--   Seed Data
-- ============================================================
INSERT INTO users (username,password,full_name,role,phone) VALUES
                                                               ('admin',   'admin123', 'System Admin',   'admin',   '012000001'),
                                                               ('manager1','mgr123',   'Sok Chanthy',    'manager', '012000002'),
                                                               ('cashier1','cash123',  'Chan Dara',      'cashier', '012000003'),
                                                               ('cashier2','cash123',  'Pich Srey',      'cashier', '012000004');

INSERT INTO categories (name,icon) VALUES
                                       ('Beverages','🥤'),('Snacks','🍿'),('Dairy','🥛'),('Bakery','🍞'),
                                       ('Meat','🥩'),('Fruits','🍎'),('Personal Care','🧴'),
                                       ('Household','🧹'),('Frozen','🧊'),('Electronics','🔌');

INSERT INTO promotions (code,name,type,value,min_purchase,active) VALUES
                                                                      ('SAVE10','Save 10%','percent',10,5.00,1),
                                                                      ('FLAT2','$2 Off','fixed',2,10.00,1),
                                                                      ('NEWCUST','New Customer 15%','percent',15,0,1);

INSERT INTO customers (code,name,phone,loyalty_pts,tier) VALUES
                                                             ('CUST001','Walk-in Customer','',0,'bronze'),
                                                             ('CUST002','Sok Dara','012111111',250,'silver'),
                                                             ('CUST003','Chan Ratha','012222222',1200,'gold');

INSERT INTO products (barcode,name,name_kh,category_id,unit,cost_price,sell_price,stock_qty,min_stock) VALUES
                                                                                                           ('8851001','Coca-Cola 330ml','កូកា កូឡា',1,'can',0.50,0.85,200,20),
                                                                                                           ('8851002','Pepsi 330ml','ប៉ីប្ស៊ី',1,'can',0.50,0.85,180,20),
                                                                                                           ('8851003','Water 600ml','ទឹក',1,'btl',0.20,0.40,300,30),
                                                                                                           ('8851004','Orange Juice 1L','ទឹកក្រូច',1,'box',1.10,1.75,100,10),
                                                                                                           ('8851005','Lays 70g','ឡេស',2,'pcs',0.60,1.00,150,15),
                                                                                                           ('8851006','Pringles 150g','ប្រីងហ្គោ',2,'pcs',1.40,2.20,80,10),
                                                                                                           ('8851007','Oreo 137g','អូរ៉េអូ',2,'pcs',0.90,1.40,120,15),
                                                                                                           ('8851008','Fresh Milk 1L','ទឹកដោះគោ',3,'box',1.00,1.60,90,10),
                                                                                                           ('8851009','Yogurt 150g','យ៉ាអ៊ួ',3,'cup',0.70,1.10,60,10),
                                                                                                           ('8851010','White Bread','នំបុ័ង',4,'loaf',0.80,1.30,50,5),
                                                                                                           ('8851011','Chicken 500g','សាច់មាន់',5,'pack',2.50,3.80,60,8),
                                                                                                           ('8851012','Banana 1kg','ចេក',6,'kg',0.50,0.90,80,10),
                                                                                                           ('8851013','Apple 1kg','ប៉ោម',6,'kg',1.20,1.90,70,10),
                                                                                                           ('8851014','Shampoo 200ml','សាប៊ូកក',7,'btl',1.80,2.80,50,5),
                                                                                                           ('8851015','Dish Soap 500ml','សាប៊ូចាន',8,'btl',0.80,1.30,70,8),
                                                                                                           ('8851016','Ice Cream 500ml','អាយស្ក្រីម',9,'cup',1.50,2.40,35,5);