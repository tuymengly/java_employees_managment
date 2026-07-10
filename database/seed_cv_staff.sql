-- CV applicants as small shop staff (from Telegram downloads 7/1/2026)
-- Run in phpMyAdmin: employees_java_swing database

USE employees_java_swing;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE attendance;
TRUNCATE TABLE staff_details;
TRUNCATE TABLE staff;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO staff (first_name, last_name, email, department, hire_date) VALUES
('Doek', 'Navy', 'doek.navy@smallshop.local', 'Customer Service', '2025-06-01'),
('Hoy', 'Dvid', 'hoy.dvid@smallshop.local', 'Sales', '2025-08-15'),
('Pach', 'Sreyleap', 'pach.sreyleap@smallshop.local', 'Sales', '2025-07-10'),
('Dy', 'Vuthy', 'dy.vuthy@smallshop.local', 'Sales', '2024-11-01'),
('Thy', 'Channt', 'thy.channt@smallshop.local', 'Sales', '2025-09-01'),
('Chon', 'Chiva', 'chon.chiva@smallshop.local', 'Sales', '2025-10-01'),
('Loeng', 'Navit', 'loeng.navit@smallshop.local', 'Operations', '2025-05-20'),
('Theng', 'Lita', 'theng.lita@smallshop.local', 'Customer Service', '2025-04-12'),
('Hok', 'Bunhak', 'hok.bunhak@smallshop.local', 'Inventory', '2025-03-18'),
('Senghong', 'Chanraksmey', 'senghong.chanraksmey@smallshop.local', 'Management', '2023-01-15'),
('Sem', 'Sambath', 'sem.sambath@smallshop.local', 'Sales', '2025-11-01'),
('Nul', 'Monirotanak', 'nul.monirotanak@smallshop.local', 'Inventory', '2025-02-14'),
('Phol', 'Malish', 'phol.malish@smallshop.local', 'Sales', '2025-12-01'),
('Kheng', 'Yousan', 'kheng.yousan@smallshop.local', 'Operations', '2024-06-01'),
('Non', 'Hort', 'non.hort@smallshop.local', 'Operations', '2025-08-01'),
('Now', 'Lenghour', 'now.lenghour@smallshop.local', 'Sales', '2025-07-20'),
('Pan', 'Kimsiang', 'pan.kimsiang@smallshop.local', 'Management', '2022-09-01'),
('Duong', 'Rathanak Vong', 'duong.rathanak@smallshop.local', 'Sales', '2025-01-10'),
('Nor', 'Chantheara', 'nor.chantheara@smallshop.local', 'Sales', '2025-06-15'),
('Soung', 'Kimleng', 'soung.kimleng@smallshop.local', 'Inventory', '2025-05-01'),
('Tang', 'Chhayleng', 'tang.chhayleng@smallshop.local', 'Customer Service', '2025-09-15'),
('Nelmony', 'Sathya', 'nelmony.sathya@smallshop.local', 'Sales', '2025-10-15'),
('Pen', 'Sopheadewin', 'pen.sopheadewin@smallshop.local', 'Management', '2024-03-01'),
('Ti', 'Lyhok', 'ti.lyhok@smallshop.local', 'Operations', '2025-11-15'),
('Sroeurn', 'Sakada', 'sroeurn.sakada@smallshop.local', 'Management', '2021-08-01');

INSERT INTO staff_details (
    staff_id, gender, age, phone_number, address, place_of_birth,
    position, employee_type, working_hours, basic_salary, overtime_hours, bonus
) VALUES
(1, 'Female', 20, '+855 88 838 272', 'Street 590, Toul Songke, Phnom Penh', 'Banteay Meanchey',
 'Customer Service Rep', 'Part-time', 30, 280.00, 2, 20.00),
(2, 'Male', 20, '+855 78 340 687', 'Street 324, Daun Penh, Phnom Penh', 'Prey Veng',
 'Sales Assistant', 'Part-time', 24, 220.00, 0, 15.00),
(3, 'Female', 19, '+855 96 929 171', 'Chak Angrae Leu, Mean Chey, Phnom Penh', 'Phnom Penh',
 'Sales Assistant', 'Part-time', 30, 250.00, 2, 18.00),
(4, 'Male', 21, '+855 71 285 538', 'Sen Sok, Phnom Penh', 'Phnom Penh',
 'Head Cashier', 'Full-time', 48, 420.00, 6, 35.00),
(5, 'Female', 20, '+855 97 246 288', 'Tuek Thla, Sen Sok, Phnom Penh', 'Tbong Khmum',
 'Sales Assistant', 'Full-time', 40, 340.00, 4, 25.00),
(6, 'Female', 20, '+855 15 982 120', 'Sen Sok, Phnom Penh', 'Kampong Chhnang',
 'Sales Assistant', 'Part-time', 30, 260.00, 2, 20.00),
(7, 'Male', 19, '+855 12 871 365', 'Street 324, Daun Penh, Phnom Penh', 'Phnom Penh',
 'Delivery Assistant', 'Part-time', 30, 240.00, 3, 18.00),
(8, 'Female', 19, '+855 93 893 180', 'Street 324, Daun Penh, Phnom Penh', 'Kampong Cham',
 'Customer Service Rep', 'Full-time', 40, 350.00, 3, 22.00),
(9, 'Male', 19, '+855 12 871 365', 'Street 324, Daun Penh, Phnom Penh', 'Phnom Penh',
 'Stock Clerk', 'Full-time', 48, 380.00, 5, 30.00),
(10, 'Male', 28, '+855 12 871 365', 'Phnom Penh', 'Phnom Penh',
 'Assistant Store Manager', 'Full-time', 48, 580.00, 8, 70.00),
(11, 'Female', 20, '+855 71 701 933', 'Stung Meanchey, Phnom Penh', 'Kampot',
 'Sales Assistant', 'Part-time', 24, 230.00, 0, 15.00),
(12, 'Male', 21, '+855 89 688 537', 'Street 265, Toul Kork, Phnom Penh', 'Kratie',
 'Stock Clerk', 'Full-time', 48, 390.00, 6, 32.00),
(13, 'Male', 19, '+855 71 865 339', 'Beung Trabek, Chamkar Mon, Phnom Penh', 'Phnom Penh',
 'Sales Assistant', 'Part-time', 30, 255.00, 2, 18.00),
(14, 'Male', 20, '+855 97 566 928', 'Street 271, Toul Kork, Phnom Penh', 'Kratie',
 'Shop Floor Assistant', 'Part-time', 30, 270.00, 4, 22.00),
(15, 'Male', 19, '+855 97 238 087', 'Street 1920, Sen Sok, Phnom Penh', 'Kampong Thom',
 'Shop Assistant', 'Part-time', 24, 225.00, 0, 15.00),
(16, 'Male', 20, '+855 97 738 926', 'Toul Kork, Phnom Penh', 'Kampong Speu',
 'Sales Assistant', 'Full-time', 40, 330.00, 4, 24.00),
(17, 'Female', 19, '+855 71 846 266', 'Teuk Thla, Sen Sok, Phnom Penh', 'Phnom Penh',
 'Store Supervisor', 'Full-time', 48, 520.00, 5, 55.00),
(18, 'Male', 20, '+855 95 998 845', 'Prek Somrong, Takhmau, Kandal', 'Kandal',
 'Sales Assistant', 'Part-time', 30, 265.00, 3, 20.00),
(19, 'Male', 22, '+855 17 778 481', 'Pou Senchey, Phnom Penh', 'Kampong Cham',
 'Cashier', 'Full-time', 40, 360.00, 4, 28.00),
(20, 'Male', 21, '+855 90 987 695', 'Meanchey, Phnom Penh', 'Phnom Penh',
 'Stock Clerk', 'Full-time', 48, 400.00, 5, 30.00),
(21, 'Female', 20, '+855 96 000 000', 'Chbar Ampov, Phnom Penh', 'Phnom Penh',
 'Customer Service Rep', 'Part-time', 30, 275.00, 2, 18.00),
(22, 'Male', 20, '+855 76 408 408', 'Por Sen Chey, Phnom Penh', 'Kampot',
 'Sales Assistant', 'Part-time', 30, 250.00, 2, 18.00),
(23, 'Male', 19, '+855 12 658 758', 'Street 2004, Pou Senchey, Phnom Penh', 'Phnom Penh',
 'Accounting Assistant', 'Part-time', 30, 300.00, 2, 25.00),
(24, 'Male', 19, '+855 88 207 191', 'Svay Chrum, Ksach Kandal, Kandal', 'Kandal',
 'Shop Assistant', 'Part-time', 24, 220.00, 0, 15.00),
(25, 'Male', 20, '+855 96 439 672', 'Street 324, Pou Senchey, Phnom Penh', 'Kampong Cham',
 'IT & Systems Support', 'Full-time', 48, 550.00, 6, 60.00);