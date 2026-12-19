CREATE DATABASE IF NOT EXISTS hotel_reservations;
USE hotel_reservations;

-- Para sa Login module
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'Staff',
    full_name VARCHAR(100) NOT NULL
);

-- Para sa Rooms module
CREATE TABLE rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    room_type VARCHAR(50) NOT NULL,
    price_per_night DECIMAL(10, 2) NOT NULL,
    status ENUM('Available', 'Occupied', 'Maintenance') NOT NULL DEFAULT 'Available'
);

-- Para sa Guests module
CREATE TABLE guests (
    guest_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    email VARCHAR(100) UNIQUE,
    address VARCHAR(255)
);

-- Para sa Reservations & Check-in/Check-out module
CREATE TABLE reservations (
    reservation_id INT AUTO_INCREMENT PRIMARY KEY,
    guest_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    status ENUM('Pending', 'Confirmed', 'Checked-In', 'Checked-Out', 'Cancelled') NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (guest_id) REFERENCES guests(guest_id) ON DELETE RESTRICT,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE RESTRICT
);

-- Para sa Billing Records module
CREATE TABLE billing (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL UNIQUE,
    total_amount DECIMAL(10, 2) NOT NULL,
    payment_status ENUM('Unpaid', 'Paid') NOT NULL DEFAULT 'Unpaid',
    payment_method VARCHAR(30),
    payment_date TIMESTAMP NULL,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE
);

-- Sample data para ma-test dayon
INSERT INTO users (username, password, role, full_name) VALUES
('admin', 'admin123', 'Admin', 'Hotel Administrator'),
('staff1', 'staff123', 'Staff', 'Front Desk Staff');

INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES
('101', 'Standard', 1500.00, 'Available'),
('102', 'Deluxe', 2500.00, 'Available'),
('201', 'Suite', 4000.00, 'Maintenance');

INSERT INTO guests (full_name, contact_number, email, address) VALUES
('Juan Dela Cruz', '09171234567', 'juan@example.com', 'Cagayan de Oro City'),
('Maria Santos', '09181234567', 'maria@example.com', 'Iligan City');