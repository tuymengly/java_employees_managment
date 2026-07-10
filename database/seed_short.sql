-- Short sample data (4 employees) for quick testing
-- Run in phpMyAdmin: employees_java_swing database

USE employees_java_swing;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE attendance;
TRUNCATE TABLE staff_details;
TRUNCATE TABLE staff;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO staff (first_name, last_name, email, department, hire_date) VALUES
('Mengly', 'Tuy', 'mengly@shop.local', 'Management', '2020-01-15'),
('Dara', 'Meas', 'dara@shop.local', 'Sales', '2022-06-01'),
('Kim', 'Saing', 'kim@shop.local', 'Sales', '2023-03-10'),
('Phak', 'Rith', 'phak@shop.local', 'Inventory', '2023-11-20');

INSERT INTO staff_details (
    staff_id, gender, age, phone_number, address, place_of_birth,
    position, employee_type, working_hours, basic_salary, overtime_hours, bonus
) VALUES
(1, 'Male', 35, '+855 12 345 678', 'Phnom Penh', 'Phnom Penh',
 'Owner', 'Full-time', 48, 800.00, 2, 100.00),
(2, 'Male', 26, '+855 92 111 223', 'Phnom Penh', 'Battambang',
 'Cashier', 'Full-time', 48, 400.00, 4, 30.00),
(3, 'Male', 24, '+855 70 998 877', 'Phnom Penh', 'Siem Reap',
 'Sales Assistant', 'Full-time', 40, 350.00, 2, 20.00),
(4, 'Male', 25, '+855 11 443 221', 'Phnom Penh', 'Kampot',
 'Stock Clerk', 'Part-time', 30, 280.00, 0, 15.00);