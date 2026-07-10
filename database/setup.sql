-- Employee Management System - Database Setup
-- Database: employees_java_swing
-- phpMyAdmin: http://localhost/phpmyadmin

CREATE DATABASE IF NOT EXISTS employees_java_swing;
USE employees_java_swing;

-- Main staff list (one row per employee)
CREATE TABLE IF NOT EXISTS staff (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    department VARCHAR(50),
    hire_date DATE
);

-- Staff details (one separate row per employee)
CREATE TABLE IF NOT EXISTS staff_details (
    detail_id INT AUTO_INCREMENT PRIMARY KEY,
    staff_id INT NOT NULL UNIQUE,
    gender VARCHAR(20),
    age INT,
    phone_number VARCHAR(20),
    address VARCHAR(255),
    place_of_birth VARCHAR(100),
    position VARCHAR(100),
    employee_type VARCHAR(50) DEFAULT 'Full-time',
    working_hours DECIMAL(6, 2) DEFAULT 40,
    basic_salary DECIMAL(10, 2) DEFAULT 0,
    overtime_hours DECIMAL(6, 2) DEFAULT 0,
    bonus DECIMAL(10, 2) DEFAULT 0,
    CONSTRAINT fk_staff_details_staff
        FOREIGN KEY (staff_id) REFERENCES staff(staff_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    staff_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Present',
    check_in TIME,
    check_out TIME,
    notes VARCHAR(255),
    UNIQUE KEY uk_staff_attendance_date (staff_id, attendance_date),
    CONSTRAINT fk_attendance_staff
        FOREIGN KEY (staff_id) REFERENCES staff(staff_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

INSERT INTO users (username, password, full_name)
SELECT 'mengly', 'mengly123', 'Mengly'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'mengly');

INSERT INTO users (username, password, full_name)
SELECT 'vuthy', 'vuthy123', 'Vuthy'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'vuthy');

INSERT INTO users (username, password, full_name)
SELECT 'kimsaing', 'kimsaing123', 'Kim Saing'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'kimsaing');

INSERT INTO users (username, password, full_name)
SELECT 'phak', 'phak123', 'Phak'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'phak');

INSERT INTO users (username, password, full_name)
SELECT 'chiva', 'chiva123', 'Chiva'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'chiva');

INSERT INTO users (username, password, full_name)
SELECT 'liza', 'liza123', 'Liza'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'liza');

INSERT INTO users (username, password, full_name)
SELECT 'sothearak', 'sothearak123', 'Sothearak'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'sothearak');

-- Sample employees:
--   Short (4 staff):  database/seed_short.sql + database/seed_short_attendance.sql
--   Full shop (10):   database/seed_small_shop.sql + database/seed_attendance.sql