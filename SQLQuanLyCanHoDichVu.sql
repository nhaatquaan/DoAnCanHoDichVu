-- ======================================================================
-- SCRIPT KHỞI TẠO DATABASE VÀ DỮ LIỆU MẪU CHO RENTMANAGER
-- ======================================================================

-- 1. Tạo và sử dụng Database
CREATE DATABASE IF NOT EXISTS rentmanager_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rentmanager_db;

-- 2. Tạm tắt kiểm tra khóa ngoại để xóa bảng cũ an toàn
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS issues;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS contracts;
DROP TABLE IF EXISTS room_amenities;
DROP TABLE IF EXISTS amenities;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;
SET FOREIGN_KEY_CHECKS = 1;

-- ======================================================================
-- 3. KHỞI TẠO CẤU TRÚC BẢNG (SCHEMA)
-- ======================================================================

-- Bảng roles (Vai trò)
CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

-- Bảng users (Người dùng)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    role_id INT,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE SET NULL
);

-- Bảng categories (Loại hình phòng)
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- Bảng rooms (Phòng trọ/Căn hộ) - Đã gộp các cột phí và vị trí
CREATE TABLE rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    address VARCHAR(255) NOT NULL,
    ward VARCHAR(100),
    district VARCHAR(100),
    city VARCHAR(100),
    area DOUBLE NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    electricity_fee VARCHAR(100),
    water_fee VARCHAR(100),
    parking_fee VARCHAR(100),
    service_fee VARCHAR(100),
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    category_id INT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Bảng amenities (Danh mục Tiện ích)
CREATE TABLE amenities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Bảng room_amenities (Bảng trung gian N-N giữa Phòng và Tiện ích)
CREATE TABLE room_amenities (
    room_id BIGINT,
    amenity_id INT,
    PRIMARY KEY (room_id, amenity_id),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (amenity_id) REFERENCES amenities(id) ON DELETE CASCADE
);

-- Bảng contracts (Hợp đồng thuê)
CREATE TABLE contracts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    deposit DECIMAL(12,2) NOT NULL,
    rental_price DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

-- Bảng invoices (Hóa đơn)
CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    room_cost DECIMAL(12,2) NOT NULL,
    electricity_cost DECIMAL(12,2) DEFAULT 0,
    water_cost DECIMAL(12,2) DEFAULT 0,
    other_service_cost DECIMAL(12,2) DEFAULT 0,
    total_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'UNPAID',
    FOREIGN KEY (contract_id) REFERENCES contracts(id) ON DELETE CASCADE
);

-- Bảng issues (Báo cáo sự cố)
CREATE TABLE issues (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

-- ======================================================================
-- 4. BƠM DỮ LIỆU MẪU (DUMMY DATA)
-- ======================================================================

-- Thêm quyền
INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_TENANT');

-- Thêm loại phòng
INSERT INTO categories (name) VALUES ('Phòng trọ độc lập'), ('Ký túc xá'), ('Căn hộ dịch vụ');

-- Thêm tiện ích
INSERT INTO amenities (name) VALUES ('Ban công'), ('Bếp từ'), ('Máy giặt'), ('Thang máy'), ('Chỗ để xe'), ('Camera 24/7'), ('Dọn phòng');

-- Thêm Users (Mật khẩu dạng thô: 123456)
INSERT INTO users (username, password, full_name, email, phone, role_id) VALUES
('admin', '123456', 'Quản Trị Viên', 'admin@rentmanager.vn', '0901234567', 1),
('thuongdang', '123456', 'Đặng Ngọc Thưởng', 'thuongdang@gmail.com', '0987654321', 2),
('khach1', '123456', 'Trần Hữu Kiên', 'kien.tran@gmail.com', '0911222333', 2),
('khach2', '123456', 'Nguyễn Mai Phương', 'phuong.mai@gmail.com', '0933444555', 2),
('tuyendang', '123456', 'Đặng Thanh Tuyên', 'tuyendang@gmail.com', '0988777666', 2);

-- Thêm Rooms
INSERT INTO rooms (title, description, address, ward, district, city, area, price, electricity_fee, water_fee, parking_fee, service_fee, status, category_id) VALUES
('Căn hộ Studio cao cấp - Tòa D', 'Căn hộ dịch vụ tiện nghi, an ninh.', 'Quận 4, TP.HCM', 'Phường 1', 'Quận 4', 'TP.HCM', 65.0, 12000000.00, '3.500đ/kWh', '20.000đ/m3', '100k/xe', '150k/tháng', 'AVAILABLE', 3),
('Phòng trọ sinh viên gần HUIT', 'Phòng thoáng mát, gần Đại học Công Thương.', 'Tân Phú, TP.HCM', 'Tây Thạnh', 'Tân Phú', 'TP.HCM', 30.0, 6500000.00, '3.500đ/kWh', '20.000đ/m3', '100k/xe', '150k/tháng', 'RENTED', 1),
('Giường KTX Cao Cấp KTX-01', 'Ký túc xá giá rẻ, bao trọn gói điện nước wifi.', 'Gò Vấp, TP.HCM', 'Phường 10', 'Gò Vấp', 'TP.HCM', 20.0, 2800000.00, 'Bao trọn gói', 'Bao trọn gói', 'Free', 'Free', 'AVAILABLE', 2),
('Phòng trọ sinh viên giá rẻ', 'Phòng trống có cửa sổ, khu vực an ninh.', '89 Lê Đức Thọ', 'Phường 17', 'Gò Vấp', 'TP.HCM', 15.0, 1800000.00, '3.000đ/kWh', '80.000đ/người', '50k/xe', '50k/tháng', 'AVAILABLE', 1),
('Phòng trọ cao cấp có gác lửng', 'Không gian thoáng mát, hẻm xe tải.', '12A Lê Trọng Tấn', 'Tây Thạnh', 'Tân Phú', 'TP.HCM', 25.0, 2500000.00, '3.500đ/kWh', '100.000đ/người', 'Free', '100k/tháng', 'AVAILABLE', 1),
('Ký túc xá nam hiện đại', 'Giường tầng chắc chắn, nệm êm.', '200 Điện Biên Phủ', 'Phường 22', 'Bình Thạnh', 'TP.HCM', 30.0, 1500000.00, 'Bao trọn gói', 'Bao trọn gói', 'Free', 'Free', 'AVAILABLE', 2),
('Chung cư mini nội thất cơ bản', 'An ninh tốt, giờ giấc tự do.', '150 Cách Mạng Tháng 8', 'Phường 10', 'Quận 3', 'TP.HCM', 35.0, 4500000.00, '3.500đ/kWh', '20.000đ/m3', '100k/xe', '150k/tháng', 'AVAILABLE', 3),
('Chung cư mini full nội thất', 'Chỉ cần xách vali vào ở.', '45 Nguyễn Đình Chiểu', 'Đa Kao', 'Quận 1', 'TP.HCM', 40.0, 6500000.00, '4.000đ/kWh', '25.000đ/m3', '150k/xe', '200k/tháng', 'AVAILABLE', 3),
('Phòng Studio ban công lớn', 'Ánh sáng tự nhiên 100%, view Landmark 81.', '50 Nguyễn Hữu Cảnh', 'Phường 22', 'Bình Thạnh', 'TP.HCM', 55.0, 9500000.00, '3.500đ/kWh', '20.000đ/m3', '200k/xe', '300k/tháng', 'AVAILABLE', 3);

-- Gắn tiện ích cho các phòng
INSERT INTO room_amenities (room_id, amenity_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 6),
(2, 5), (2, 6), (2, 7),
(3, 4), (3, 5),
(4, 5),
(5, 5), (5, 6),
(6, 3), (6, 6), (6, 7),
(7, 1), (7, 2), (7, 4), (7, 5),
(8, 2), (8, 3), (8, 4), (8, 6),
(9, 1), (9, 2), (9, 3), (9, 4), (9, 5), (9, 6), (9, 7);

-- Tạo hợp đồng cho thuongdang (user_id = 2) thuê phòng gần HUIT (room_id = 2)
INSERT INTO contracts (tenant_id, room_id, start_date, end_date, deposit, rental_price, status) VALUES
(2, 2, '2026-01-15', '2027-01-15', 6500000.00, 6500000.00, 'ACTIVE');

-- Tạo hóa đơn
INSERT INTO invoices (contract_id, invoice_date, room_cost, electricity_cost, water_cost, other_service_cost, total_amount, status) VALUES
(1, '2026-05-15', 6500000.00, 150000.00, 80000.00, 150000.00, 6880000.00, 'PAID'),
(1, '2026-06-15', 6500000.00, 185000.00, 80000.00, 150000.00, 6915000.00, 'UNPAID');

-- Tạo báo cáo sự cố
INSERT INTO issues (tenant_id, room_id, title, description, status) VALUES
(2, 2, 'Bóng đèn nhà vệ sinh bị chớp', 'Bóng đèn có dấu hiệu sắp cháy, admin cử người thay giúp.', 'PENDING');

-- tao bang dat lich coi phong lich hen
CREATE TABLE appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    guest_name VARCHAR(100) NOT NULL,
    guest_phone VARCHAR(15) NOT NULL,
    appointment_date DATETIME NOT NULL,
    notes TEXT,
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING (Chờ duyệt), CONFIRMED (Đã xác nhận), CANCELLED (Đã hủy)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);


select * from user
DELETE FROM users WHERE username = 'testdk';