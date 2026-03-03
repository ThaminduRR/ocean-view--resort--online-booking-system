DROP DATABASE IF EXISTS ocean_view_resort;
CREATE DATABASE ocean_view_resort CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ocean_view_resort;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'RECEPTIONIST', 'MANAGER') DEFAULT 'RECEPTIONIST',
    full_name VARCHAR(100),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_username (username),
    INDEX idx_role (role)
);

CREATE TABLE room_types (
    room_type_id INT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    rate_per_night DECIMAL(10,2) NOT NULL,
    max_occupancy INT DEFAULT 2,
    total_rooms INT DEFAULT 10,
    amenities TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type_name (type_name)
);

CREATE TABLE reservations (
    reservation_id VARCHAR(20) PRIMARY KEY,
    user_id INT,
    guest_name VARCHAR(100) NOT NULL,
    guest_email VARCHAR(100),
    address VARCHAR(255),
    contact_number VARCHAR(20) NOT NULL,
    room_type_id INT,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    num_nights INT NOT NULL,
    num_guests INT DEFAULT 1,
    room_rate DECIMAL(10,2),
    total_amount DECIMAL(10,2),
    status ENUM('PENDING', 'CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED') DEFAULT 'CONFIRMED',
    special_requests TEXT,
    payment_status ENUM('PENDING', 'PAID', 'REFUNDED') DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_dates (check_in, check_out),
    INDEX idx_status (status),
    INDEX idx_guest_name (guest_name),
    INDEX idx_reservation_id (reservation_id),
    INDEX idx_user (user_id)
);

INSERT INTO room_types (type_name, description, rate_per_night, max_occupancy, total_rooms, amenities) VALUES
('Standard', 'Comfortable room with basic amenities', 5000.00, 2, 15, 'AC, TV, WiFi, Attached Bathroom'),
('Deluxe', 'Spacious room with sea view', 8000.00, 3, 10, 'AC, TV, WiFi, Mini Bar, Balcony, Sea View'),
('Suite', 'Luxury suite with separate living area', 15000.00, 4, 5, 'AC, TV, WiFi, Mini Bar, Living Room, Bedroom, Ocean View, Breakfast Included'),
('Presidential', 'Ultra-luxury suite with premium services', 25000.00, 6, 2, 'All Suite amenities + Butler Service, Private Pool, Jacuzzi, All Meals Included');

INSERT INTO users (username, password_hash, role, full_name, email) VALUES
('admin', '$2a$10$CJkA.7wEgwfJqEuzsJVMDuZBRDeCv/ZR7BqmvvgsqhgB/6v7.4j8u', 'ADMIN', 'System Administrator', 'admin@oceanview.com'),
('reception', '$2a$10$4RxYSTi7BZYRFTH9kwVF6.G1wCea1sZBbjf9j0/hyjYJU5dcokTAi', 'RECEPTIONIST', 'Front Desk Reception', 'reception@oceanview.com'),
('manager', '$2a$10$Dk7DY/GINhNkPEENSbR88e.XLaikWt5fE3BjKXo8uKh40IPZAsqZW', 'MANAGER', 'Hotel Manager', 'manager@oceanview.com');
