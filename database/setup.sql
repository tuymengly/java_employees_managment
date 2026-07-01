-- Your existing phpMyAdmin database structure
-- Database: employees_java_swing
-- Table: staff

USE employees_java_swing;

CREATE TABLE IF NOT EXISTS staff (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    hire_date DATE,
    department VARCHAR(50),
    salary DECIMAL(10, 2)
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

INSERT INTO users (username, password, full_name)
SELECT 'admin', 'admin123', 'Administrator'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');