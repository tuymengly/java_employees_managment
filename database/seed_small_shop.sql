-- Realistic employee data for a small retail shop
-- Run in phpMyAdmin: employees_java_swing database

USE employees_java_swing;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE staff_details;
TRUNCATE TABLE staff;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO staff (first_name, last_name, email, department, hire_date) VALUES
('Mengly', 'Tuy', 'mengly.tuy@smallshop.local', 'Management', '2019-03-15'),
('Srey Pich', 'Chea', 'sreypich.chea@smallshop.local', 'Management', '2021-06-01'),
('Dara', 'Meas', 'dara.meas@smallshop.local', 'Sales', '2022-01-10'),
('Kim', 'Saing', 'kim.saing@smallshop.local', 'Sales', '2022-08-22'),
('Chiva', 'Seng', 'chiva.seng@smallshop.local', 'Sales', '2023-02-14'),
('Liza', 'Kim', 'liza.kim@smallshop.local', 'Sales', '2024-05-06'),
('Phak', 'Rith', 'phak.rith@smallshop.local', 'Inventory', '2022-11-03'),
('Vuthy', 'Oum', 'vuthy.oum@smallshop.local', 'Operations', '2023-09-18'),
('Sothearak', 'Keo', 'sothearak.keo@smallshop.local', 'Operations', '2024-01-08'),
('Navy', 'Heng', 'navy.heng@smallshop.local', 'Customer Service', '2023-07-25');

INSERT INTO staff_details (
    staff_id, gender, age, phone_number, address, place_of_birth,
    position, employee_type, working_hours, basic_salary, overtime_hours, bonus
) VALUES
(1, 'Male', 38, '+855 12 345 678', 'Street 271, Toul Kork, Phnom Penh', 'Phnom Penh',
 'Shop Owner', 'Full-time', 48, 900.00, 4, 120.00),
(2, 'Female', 32, '+855 17 234 567', 'Street 105, Boeung Keng Kang, Phnom Penh', 'Kampong Cham',
 'Store Manager', 'Full-time', 48, 650.00, 6, 80.00),
(3, 'Male', 28, '+855 92 111 223', 'Street 63, Daun Penh, Phnom Penh', 'Battambang',
 'Head Cashier', 'Full-time', 48, 480.00, 8, 45.00),
(4, 'Male', 24, '+855 70 998 877', 'Street 2004, Sen Sok, Phnom Penh', 'Siem Reap',
 'Cashier', 'Full-time', 48, 380.00, 5, 30.00),
(5, 'Female', 22, '+855 15 667 788', 'Street 337, Russey Keo, Phnom Penh', 'Takeo',
 'Sales Assistant', 'Full-time', 48, 360.00, 4, 25.00),
(6, 'Female', 20, '+855 86 554 321', 'Street 598, Toul Kork, Phnom Penh', 'Phnom Penh',
 'Sales Assistant', 'Part-time', 24, 220.00, 0, 15.00),
(7, 'Male', 26, '+855 11 443 221', 'Street 182, Chamkar Mon, Phnom Penh', 'Kampot',
 'Stock Clerk', 'Full-time', 48, 400.00, 6, 35.00),
(8, 'Male', 23, '+855 69 332 110', 'Street 217, Meanchey, Phnom Penh', 'Prey Veng',
 'Delivery Assistant', 'Part-time', 30, 250.00, 2, 20.00),
(9, 'Male', 45, '+855 97 221 009', 'Street 47, Daun Penh, Phnom Penh', 'Kandal',
 'Cleaner', 'Part-time', 20, 200.00, 0, 10.00),
(10, 'Female', 25, '+855 88 776 655', 'Street 310, Sen Sok, Phnom Penh', 'Phnom Penh',
 'Customer Service', 'Full-time', 48, 370.00, 3, 28.00);