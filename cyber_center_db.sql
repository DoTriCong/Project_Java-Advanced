CREATE DATABASE IF NOT EXISTS cyber_center_db;
USE cyber_center_db;

-- Bảng Users
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    role VARCHAR(50) NOT NULL, -- ADMIN, STAFF, CUSTOMER
    balance DOUBLE DEFAULT 0,
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    INDEX idx_username (username),
    INDEX idx_role (role)
);

-- Bảng PCs
CREATE TABLE IF NOT EXISTS pcs (
    pc_id INT AUTO_INCREMENT PRIMARY KEY,
    pc_name VARCHAR(100) NOT NULL,
    region VARCHAR(50) NOT NULL, -- STANDARD, VIP, STREAM_ROOM
    configuration VARCHAR(255),
    price_per_hour DOUBLE NOT NULL,
    status VARCHAR(50) DEFAULT 'AVAILABLE', -- AVAILABLE, IN_USE, MAINTENANCE
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    INDEX idx_region (region),
    INDEX idx_status (status)
);

-- Bảng Foods
CREATE TABLE IF NOT EXISTS foods (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    food_name VARCHAR(255) NOT NULL,
    description TEXT,
    price DOUBLE NOT NULL,
    stock INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'AVAILABLE', -- AVAILABLE, OUT_OF_STOCK
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    INDEX idx_food_name (food_name),
    INDEX idx_status (status)
);

-- Bảng Bookings
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    pc_id INT NOT NULL,
    start_time BIGINT NOT NULL,
    end_time BIGINT NOT NULL,
    estimated_price DOUBLE NOT NULL,
    actual_price DOUBLE DEFAULT 0,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, CONFIRMED, IN_SERVICE, COMPLETED, CANCELLED
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (pc_id) REFERENCES pcs(pc_id),
    INDEX idx_user_id (user_id),
    INDEX idx_pc_id (pc_id),
    INDEX idx_status (status)
);

-- Bảng Orders
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    user_id INT NOT NULL,
    total_price DOUBLE DEFAULT 0,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, CONFIRMED, IN_PREPARATION, READY, COMPLETED, CANCELLED
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
);

-- Bảng OrderItems
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    food_id INT NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    subtotal DOUBLE NOT NULL,
    created_at BIGINT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (food_id) REFERENCES foods(food_id),
    INDEX idx_order_id (order_id),
    INDEX idx_food_id (food_id)
);

-- Bảng Transactions (tùy chọn - để ghi lịch sử giao dịch)
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    amount DOUBLE NOT NULL,
    transaction_type VARCHAR(50), -- DEPOSIT, WITHDRAW, PAYMENT
    description VARCHAR(255),
    created_at BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
);

-- Dữ liệu mẫu
-- Admin user
INSERT INTO users (username, password, full_name, phone_number, role, balance, status, created_at, updated_at) VALUES
('admin', 'vLFfghR5tNV3K9DKhmwArV+SbjWAcgZZzIDTnJ0JgCo=', 'Admin System', '0123456789', 'ADMIN', 0, 'ACTIVE', 1672531200000, 1672531200000);

-- Staff users
INSERT INTO users (username, password, full_name, phone_number, role, balance, status, created_at, updated_at) VALUES
('staff1', 'vLFfghR5tNV3K9DKhmwArV+SbjWAcgZZzIDTnJ0JgCo=', 'Nguyễn Văn A', '0987654321', 'STAFF', 0, 'ACTIVE', 1672531200000, 1672531200000),
('staff2', 'vLFfghR5tNV3K9DKhmwArV+SbjWAcgZZzIDTnJ0JgCo=', 'Trần Thị B', '0987654322', 'STAFF', 0, 'ACTIVE', 1672531200000, 1672531200000),
('staff3', 'vLFfghR5tNV3K9DKhmwArV+SbjWAcgZZzIDTnJ0JgCo=', 'Lê Văn C', '0987654323', 'STAFF', 0, 'ACTIVE', 1672531200000, 1672531200000);

-- Sample PCs
INSERT INTO pcs (pc_name, region, configuration, price_per_hour, status, created_at, updated_at) VALUES
('PC-SD01', 'STANDARD', 'Intel i5, 8GB RAM, GTX 1660', 20000, 'AVAILABLE', 1672531200000, 1672531200000),
('PC-SD02', 'STANDARD', 'Intel i5, 8GB RAM, GTX 1660', 20000, 'AVAILABLE', 1672531200000, 1672531200000),
('PC-SD03', 'STANDARD', 'Intel i5, 8GB RAM, GTX 1660', 20000, 'AVAILABLE', 1672531200000, 1672531200000),
('PC-V04', 'VIP', 'Intel i7, 16GB RAM, RTX 2060', 40000, 'AVAILABLE', 1672531200000, 1672531200000),
('PC-V05', 'VIP', 'Intel i7, 16GB RAM, RTX 2060', 40000, 'AVAILABLE', 1672531200000, 1672531200000),
('PC-SR06', 'STREAM_ROOM', 'Intel i9, 32GB RAM, RTX 3070', 60000, 'AVAILABLE', 1672531200000, 1672531200000);

-- Sample Foods
INSERT INTO foods (food_name, description, price, stock, status, created_at, updated_at) VALUES
('Mì Tôm Trứng', 'Mì tôm nóng với trứng gà', 15000, 50, 'AVAILABLE', 1672531200000, 1672531200000),
('Cơm Gà', 'Cơm nấu với gà chiên', 25000, 30, 'AVAILABLE', 1672531200000, 1672531200000),
('Bánh Mì Thịt', 'Bánh mì Việt với thịt lợn', 20000, 40, 'AVAILABLE', 1672531200000, 1672531200000),
('Coca Cola', 'Nước ngọt lạnh', 10000, 100, 'AVAILABLE', 1672531200000, 1672531200000),
('Sting Dâu', 'Nước tăng lực', 12000, 80, 'AVAILABLE', 1672531200000, 1672531200000),
('Cà Phê Đen', 'Cà phê đen đậm đà', 18000, 60, 'AVAILABLE', 1672531200000, 1672531200000),
('Kem Ốc Quế', 'Kem ốc quế lạnh', 15000, 45, 'AVAILABLE', 1672531200000, 1672531200000),
('Tôm Nước Tamarind', 'Tôm nước dã ngoại', 20000, 35, 'AVAILABLE', 1672531200000, 1672531200000);

