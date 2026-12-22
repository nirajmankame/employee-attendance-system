-- Employee Attendance System Database Schema (MySQL 8+)
-- Run this script to initialize the database and sample data.

CREATE DATABASE IF NOT EXISTS employee_attendance;
USE employee_attendance;

CREATE TABLE IF NOT EXISTS employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    department VARCHAR(80) NOT NULL,
    designation VARCHAR(80) NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    password_salt VARCHAR(32) NOT NULL,
    role ENUM('ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS attendance_logs (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    clock_in DATETIME NULL,
    clock_out DATETIME NULL,
    status ENUM('PRESENT', 'LATE', 'HALF_DAY', 'ABSENT') NOT NULL DEFAULT 'PRESENT',
    total_hours DECIMAL(5,2) DEFAULT 0.00,
    remarks VARCHAR(255) NULL,
    UNIQUE KEY uq_employee_date (employee_id, attendance_date),
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
);

-- Seed sample employees
INSERT IGNORE INTO employees (employee_code, full_name, email, department, designation) VALUES
('EMP001', 'Aarav Sharma', 'aarav.sharma@example.com', 'Engineering', 'Software Engineer'),
('EMP002', 'Priya Patel', 'priya.patel@example.com', 'Engineering', 'QA Analyst'),
('EMP003', 'Rohan Verma', 'rohan.verma@example.com', 'HR', 'HR Executive'),
('EMP004', 'Sneha Nair', 'sneha.nair@example.com', 'Finance', 'Accountant'),
('EMP005', 'Vikram Joshi', 'vikram.joshi@example.com', 'Operations', 'Operations Lead');

-- Seed sample attendance logs
INSERT IGNORE INTO attendance_logs (employee_id, attendance_date, clock_in, clock_out, status, total_hours, remarks) VALUES
(1, CURDATE() - INTERVAL 1 DAY, CONCAT(CURDATE() - INTERVAL 1 DAY, ' 09:02:00'), CONCAT(CURDATE() - INTERVAL 1 DAY, ' 17:45:00'), 'PRESENT', 8.72, 'On time'),
(2, CURDATE() - INTERVAL 1 DAY, CONCAT(CURDATE() - INTERVAL 1 DAY, ' 09:35:00'), CONCAT(CURDATE() - INTERVAL 1 DAY, ' 18:00:00'), 'LATE', 8.42, 'Traffic delay'),
(3, CURDATE() - INTERVAL 1 DAY, CONCAT(CURDATE() - INTERVAL 1 DAY, ' 09:00:00'), CONCAT(CURDATE() - INTERVAL 1 DAY, ' 13:15:00'), 'HALF_DAY', 4.25, 'Medical appointment'),
(4, CURDATE() - INTERVAL 1 DAY, CONCAT(CURDATE() - INTERVAL 1 DAY, ' 08:55:00'), CONCAT(CURDATE() - INTERVAL 1 DAY, ' 17:30:00'), 'PRESENT', 8.58, 'On time'),
(5, CURDATE() - INTERVAL 1 DAY, NULL, NULL, 'ABSENT', 0.00, 'Approved leave');

-- NOTE: Use the Java application's setup utility or seed script to create hashed user accounts.
-- To generate a password hash with salt from the CLI, run:
--   java -cp out com.attendance.util.PasswordUtil <your-password>
