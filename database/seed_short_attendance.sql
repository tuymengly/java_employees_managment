-- Short attendance sample (last 3 days for all staff)
USE employees_java_swing;

DELETE FROM attendance WHERE attendance_date >= DATE_SUB(CURDATE(), INTERVAL 2 DAY);

INSERT INTO attendance (staff_id, attendance_date, status, check_in, check_out, notes)
SELECT
    s.staff_id,
    d.att_date,
    CASE
        WHEN s.staff_id = 4 AND DAYOFWEEK(d.att_date) IN (1, 7) THEN 'Absent'
        WHEN s.staff_id = 2 AND DAYOFWEEK(d.att_date) = 3 THEN 'Late'
        ELSE 'Present'
    END AS status,
    CASE
        WHEN s.staff_id = 4 AND DAYOFWEEK(d.att_date) IN (1, 7) THEN NULL
        WHEN s.staff_id = 2 AND DAYOFWEEK(d.att_date) = 3 THEN '08:25:00'
        ELSE '08:00:00'
    END AS check_in,
    CASE
        WHEN s.staff_id = 4 AND DAYOFWEEK(d.att_date) IN (1, 7) THEN NULL
        ELSE '17:00:00'
    END AS check_out,
    CASE
        WHEN s.staff_id = 2 AND DAYOFWEEK(d.att_date) = 3 THEN 'Late bus'
        ELSE NULL
    END AS notes
FROM staff s
CROSS JOIN (
    SELECT DATE_SUB(CURDATE(), INTERVAL 0 DAY) AS att_date
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 1 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 2 DAY)
) d;