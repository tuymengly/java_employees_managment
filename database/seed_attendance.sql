-- Sample attendance for every staff member (last 7 days)
USE employees_java_swing;

DELETE FROM attendance WHERE attendance_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY);

INSERT INTO attendance (staff_id, attendance_date, status, check_in, check_out, notes)
SELECT
    s.staff_id,
    d.att_date,
    CASE
        WHEN s.staff_id IN (6, 8, 9) AND DAYOFWEEK(d.att_date) IN (1, 7) THEN 'Absent'
        WHEN s.staff_id = 6 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN 'Absent'
        WHEN s.staff_id = 8 AND DAYOFWEEK(d.att_date) IN (3, 5, 7) THEN 'Absent'
        WHEN s.staff_id = 9 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN 'Leave'
        WHEN MOD(s.staff_id + DAYOFWEEK(d.att_date), 9) = 0 THEN 'Late'
        WHEN s.staff_id = 2 AND DAYOFWEEK(d.att_date) = 6 THEN 'Half-day'
        ELSE 'Present'
    END AS status,
    CASE
        WHEN s.staff_id IN (6, 8, 9) AND DAYOFWEEK(d.att_date) IN (1, 7) THEN NULL
        WHEN s.staff_id = 6 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN NULL
        WHEN s.staff_id = 8 AND DAYOFWEEK(d.att_date) IN (3, 5, 7) THEN NULL
        WHEN s.staff_id = 9 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN NULL
        WHEN MOD(s.staff_id + DAYOFWEEK(d.att_date), 9) = 0 THEN '08:35:00'
        ELSE '08:00:00'
    END AS check_in,
    CASE
        WHEN s.staff_id IN (6, 8, 9) AND DAYOFWEEK(d.att_date) IN (1, 7) THEN NULL
        WHEN s.staff_id = 6 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN NULL
        WHEN s.staff_id = 8 AND DAYOFWEEK(d.att_date) IN (3, 5, 7) THEN NULL
        WHEN s.staff_id = 9 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN NULL
        WHEN s.staff_id = 2 AND DAYOFWEEK(d.att_date) = 6 THEN '12:00:00'
        ELSE '17:00:00'
    END AS check_out,
    CASE
        WHEN MOD(s.staff_id + DAYOFWEEK(d.att_date), 9) = 0 THEN 'Traffic delay'
        WHEN s.staff_id = 9 AND DAYOFWEEK(d.att_date) IN (2, 4, 6) THEN 'Scheduled off'
        ELSE NULL
    END AS notes
FROM staff s
CROSS JOIN (
    SELECT DATE_SUB(CURDATE(), INTERVAL 0 DAY) AS att_date
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 1 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 2 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 3 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 4 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 5 DAY)
    UNION ALL SELECT DATE_SUB(CURDATE(), INTERVAL 6 DAY)
) d;