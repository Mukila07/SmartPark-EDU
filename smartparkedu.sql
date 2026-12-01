-- ============================================================
-- SmartPark EDU - Smart College Parking Management System
-- Database Setup Script for XAMPP MySQL / phpMyAdmin
-- Database: smartparkedu
-- ============================================================

CREATE DATABASE IF NOT EXISTS smartparkedu;
USE smartparkedu;

-- ------------------------------------------------------------
-- 1. Table: users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    register_no VARCHAR(30) UNIQUE,
    role ENUM('Student', 'Faculty', 'Admin', 'Security') NOT NULL,
    department VARCHAR(50),
    phone VARCHAR(15),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(100) NOT NULL
);

-- ------------------------------------------------------------
-- 2. Table: parking_slots
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id INT AUTO_INCREMENT PRIMARY KEY,
    zone VARCHAR(20) NOT NULL,
    slot_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type ENUM('Bike', 'Car') NOT NULL,
    status ENUM('Available', 'Occupied', 'Reserved') DEFAULT 'Available'
);

-- ------------------------------------------------------------
-- 3. Table: vehicles
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    vehicle_number VARCHAR(20) UNIQUE,
    vehicle_type ENUM('Bike', 'Car'),
    brand VARCHAR(50),
    color VARCHAR(30),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 4. Table: bookings
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    booking_id VARCHAR(20) PRIMARY KEY,
    vehicle_number VARCHAR(20),
    vehicle_type VARCHAR(20),
    department VARCHAR(50),
    zone VARCHAR(20),
    slot VARCHAR(20),
    booking_date DATE,
    booking_time TIME,
    status VARCHAR(20),
    user_id INT,
    student_name VARCHAR(100)
);

-- ============================================================
-- SAMPLE SEED DATA
-- ============================================================

-- Seed Users
INSERT INTO users (user_id, name, register_no, role, department, phone, email, password) VALUES
(1, 'Alex Johnson', 'student1', 'Student', 'CSE', '9876543210', 'student@smartpark.edu', 'student123'),
(2, 'System Administrator', 'admin', 'Admin', 'IT Admin', '9876543211', 'admin@smartpark.edu', 'admin123'),
(3, 'Dr. Robert Smith', 'faculty1', 'Faculty', 'CSBS', '9876543212', 'faculty@smartpark.edu', 'faculty123')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- Seed Parking Slots (12 Slots: Zone A, Zone B, Zone C)
INSERT INTO parking_slots (slot_id, zone, slot_number, vehicle_type, status) VALUES
(1, 'Zone A', 'A01', 'Bike', 'Available'),
(2, 'Zone A', 'A02', 'Bike', 'Available'),
(3, 'Zone A', 'A03', 'Bike', 'Occupied'),
(4, 'Zone A', 'A04', 'Bike', 'Available'),
(5, 'Zone B', 'B01', 'Bike', 'Available'),
(6, 'Zone B', 'B02', 'Bike', 'Available'),
(7, 'Zone B', 'B03', 'Bike', 'Available'),
(8, 'Zone B', 'B04', 'Bike', 'Occupied'),
(9, 'Zone C', 'C01', 'Car', 'Available'),
(10, 'Zone C', 'C02', 'Car', 'Available'),
(11, 'Zone C', 'C03', 'Car', 'Available'),
(12, 'Zone C', 'C04', 'Car', 'Available')
ON DUPLICATE KEY UPDATE zone=VALUES(zone);

-- Seed Initial Bookings
INSERT INTO bookings (booking_id, vehicle_number, vehicle_type, department, zone, slot, booking_date, booking_time, status, user_id, student_name) VALUES
('BK1001', 'TN67AB1234', 'Bike', 'CSE', 'Zone A', 'A03', CURDATE(), '09:00:00', 'Booked', 1, 'Alex Johnson'),
('BK1002', 'TN67XY9876', 'Bike', 'CSBS', 'Zone B', 'B04', CURDATE(), '09:15:00', 'Booked', 1, 'Alex Johnson')
ON DUPLICATE KEY UPDATE status=VALUES(status);
