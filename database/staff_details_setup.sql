-- Run this in phpMyAdmin: employees_java_swing database
-- Creates staff_details table (one row per employee) linked to staff

USE employees_java_swing;

-- Core employee list
CREATE TABLE IF NOT EXISTS staff (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    department VARCHAR(50),
    hire_date DATE
);

-- Detailed profile for each staff member (1 staff = 1 details row)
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

-- Migrate existing flat staff columns into staff_details (safe to re-run)
INSERT INTO staff_details (
    staff_id, gender, age, phone_number, address, place_of_birth,
    position, employee_type, working_hours, basic_salary, overtime_hours, bonus
)
SELECT
    s.staff_id,
    s.gender,
    s.age,
    s.phone_number,
    s.address,
    s.place_of_birth,
    COALESCE(NULLIF(s.position, ''), s.department),
    COALESCE(NULLIF(s.employee_type, ''), 'Full-time'),
    COALESCE(s.working_hours, 40),
    COALESCE(s.salary, 0),
    COALESCE(s.overtime_hours, 0),
    COALESCE(s.bonus, 0)
FROM staff s
WHERE NOT EXISTS (
    SELECT 1 FROM staff_details d WHERE d.staff_id = s.staff_id
)
AND EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'employees_java_swing'
      AND TABLE_NAME = 'staff'
      AND COLUMN_NAME = 'salary'
);

-- Fill missing details for every staff record
INSERT INTO staff_details (staff_id, position, employee_type, working_hours, basic_salary)
SELECT s.staff_id, s.department, 'Full-time', 40, 0
FROM staff s
WHERE NOT EXISTS (SELECT 1 FROM staff_details d WHERE d.staff_id = s.staff_id);

-- Load realistic small shop employees: run database/seed_small_shop.sql

-- Optional cleanup: remove old detail columns from staff after migration
-- Uncomment only after confirming staff_details looks correct in phpMyAdmin
-- ALTER TABLE staff
--     DROP COLUMN gender,
--     DROP COLUMN age,
--     DROP COLUMN phone_number,
--     DROP COLUMN address,
--     DROP COLUMN place_of_birth,
--     DROP COLUMN position,
--     DROP COLUMN employee_type,
--     DROP COLUMN working_hours,
--     DROP COLUMN salary,
--     DROP COLUMN overtime_hours,
--     DROP COLUMN bonus;