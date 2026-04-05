DROP DATABASE IF EXISTS mobile_showroom;
CREATE DATABASE mobile_showroom;
USE mobile_showroom;

-- Users Table (Admin Login)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- Insert Default Admin User (username: admin, password: admin123)
-- In a real app we'd hash this, but we keep it simple here.
INSERT IGNORE INTO users (username, password) VALUES ('admin', 'admin123');

-- Mobiles Table
CREATE TABLE IF NOT EXISTS mobiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    image_url TEXT
);

-- Insert Sample Mobile Data
INSERT INTO mobiles (brand, model, price, quantity, image_url) VALUES 
('Apple', 'iPhone 13', 59900.00, 15, 'iphone13.jpg'),
('Apple', 'iPhone 14', 69900.00, 20, 'iphone14.jpg'),
('Apple', 'iPhone 15', 79900.00, 25, 'iphone15.jpg'),
('Apple', 'iPhone 15 Pro', 134900.00, 10, 'iphone15pro_white.png'),
('Apple', 'iPhone 15 Pro Max', 159900.00, 5, 'iphone15promax.png'),
('Samsung', 'Galaxy S21', 49999.00, 12, 'samsung.png'),
('Samsung', 'Galaxy S22', 62999.00, 18, 'galaxys22.png'),
('Samsung', 'Galaxy S23', 74999.00, 22, 'samsung.png'),
('Samsung', 'Galaxy A14', 14999.00, 30, 'galaxy14.jpg'),
('Samsung', 'Galaxy A54', 38999.00, 15, 'galaxya54.png'),
('OnePlus', 'OnePlus 9', 37999.00, 10, 'oneplus.png'),
('OnePlus', 'OnePlus 10 Pro', 61999.00, 8, 'oneplus10pro.png'),
('OnePlus', 'OnePlus 11R', 39999.00, 25, 'oneplus.png'),
('OnePlus', 'Nord CE 3', 26999.00, 40, 'oneplus.png'),
('Realme', 'Narzo 60', 17999.00, 30, 'narzo60.jpg'),
('Realme', 'GT Neo 3', 38999.00, 15, 'realme_gtneo3.png');

-- Customers Table
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mobile_number VARCHAR(15) NOT NULL,
    aadhar_number VARCHAR(12),
    address TEXT
);

-- Bills Table
CREATE TABLE IF NOT EXISTS bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    mobile_id INT NOT NULL,
    quantity INT NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    gst_percentage DECIMAL(5,2) DEFAULT 0,
    bill_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    FOREIGN KEY (mobile_id) REFERENCES mobiles(id) ON DELETE CASCADE
);

-- Accessories Table
CREATE TABLE IF NOT EXISTS accessories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    watts INT,
    compatible_model VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL
);

-- Insert Sample Accessories
INSERT INTO accessories (name, brand, type, watts, compatible_model, price, stock) VALUES 
('20W USB-C Power Adapter', 'Apple', 'Charger', 20, 'iPhone 15', 1900.00, 50),
('AirPods Pro', 'Apple', 'Earphones', NULL, 'iPhone 15', 24900.00, 20),
('Clear Case with MagSafe', 'Apple', 'Case', NULL, 'iPhone 15', 4900.00, 30),
('80W SuperVOOC Charger', 'OnePlus', 'Charger', 80, 'OnePlus 11R', 2999.00, 40),
('Buds Pro 2', 'OnePlus', 'Earphones', NULL, 'OnePlus 11R', 11999.00, 15),
('Sandstone Bumper Case', 'OnePlus', 'Case', NULL, 'OnePlus 11R', 999.00, 50);

-- Bill Accessories Junction Table
CREATE TABLE IF NOT EXISTS bill_accessories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    accessory_id INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE,
    FOREIGN KEY (accessory_id) REFERENCES accessories(id) ON DELETE CASCADE
);

