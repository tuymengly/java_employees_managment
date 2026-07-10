package com.employeemgmt.database;

import com.employeemgmt.model.Attendance;
import com.employeemgmt.model.Employee;
import com.employeemgmt.model.User;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseManager {
    private static final String DETAILS_TABLE = "staff_details";
    private static final String ATTENDANCE_TABLE = "attendance";

    private static DatabaseManager instance;
    private final DatabaseConfig config;
    private final String tableName;
    private Connection connection;

    private DatabaseManager() {
        config = DatabaseConfig.load();
        tableName = config.getTableName();
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initializeDatabase() {
        try {
            loadDriver();
            ensureDatabaseExists();
            connection = DriverManager.getConnection(
                    config.getDatabaseUrl(), config.getUser(), config.getPassword());
            ensureStaffTable();
            ensureStaffDetailsTable();
            migrateLegacyStaffData();
            ensureAttendanceTable();
            ensureUsersTable();
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to connect to MySQL. Make sure XAMPP MySQL is running and check config/database.properties.\n"
                            + "Host: " + config.getHost() + ", Database: " + config.getDatabaseName()
                            + ", Table: " + tableName + "\n"
                            + "Details: " + e.getMessage(), e);
        }
    }

    private void ensureDatabaseExists() throws SQLException {
        try (Connection serverConnection = DriverManager.getConnection(
                config.getServerUrl(), config.getUser(), config.getPassword());
             Statement stmt = serverConnection.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + config.getDatabaseName() + "`");
        }
    }

    private void ensureStaffTable() throws SQLException {
        String createSql = """
            CREATE TABLE IF NOT EXISTS `%s` (
                staff_id INT AUTO_INCREMENT PRIMARY KEY,
                first_name VARCHAR(50) NOT NULL,
                last_name VARCHAR(50) NOT NULL,
                email VARCHAR(100) UNIQUE,
                department VARCHAR(50),
                hire_date DATE
            )
            """.formatted(tableName);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createSql);
        }
    }

    private void ensureStaffDetailsTable() throws SQLException {
        String createSql = """
            CREATE TABLE IF NOT EXISTS `%s` (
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
                    FOREIGN KEY (staff_id) REFERENCES `%s`(staff_id)
                    ON DELETE CASCADE ON UPDATE CASCADE
            )
            """.formatted(DETAILS_TABLE, tableName);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createSql);
        }
    }

    private void migrateLegacyStaffData() throws SQLException {
        if (!columnExists(tableName, "salary")) {
            ensureDetailsForAllStaff();
            return;
        }

        String migrateSql = """
            INSERT INTO `%s` (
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
            FROM `%s` s
            WHERE NOT EXISTS (
                SELECT 1 FROM `%s` d WHERE d.staff_id = s.staff_id
            )
            """.formatted(DETAILS_TABLE, tableName, DETAILS_TABLE);
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(migrateSql);
        }

        ensureDetailsForAllStaff();

        String[] legacyColumns = {
                "gender", "age", "phone_number", "address", "place_of_birth",
                "position", "employee_type", "working_hours", "salary",
                "overtime_hours", "bonus"
        };
        for (String column : legacyColumns) {
            if (columnExists(tableName, column)) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("ALTER TABLE `" + tableName + "` DROP COLUMN `" + column + "`");
                }
            }
        }
    }

    private void ensureDetailsForAllStaff() throws SQLException {
        String insertMissingSql = """
            INSERT INTO `%s` (staff_id, position, employee_type, working_hours, basic_salary)
            SELECT s.staff_id, s.department, 'Full-time', 40, 0
            FROM `%s` s
            WHERE NOT EXISTS (
                SELECT 1 FROM `%s` d WHERE d.staff_id = s.staff_id
            )
            """.formatted(DETAILS_TABLE, tableName, DETAILS_TABLE);
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(insertMissingSql);
        }
    }

    private boolean columnExists(String table, String column) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, table, column)) {
            return rs.next();
        }
    }

    private void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add lib/mysql-connector-j.jar to classpath.", e);
        }
    }

    private void ensureUsersTable() throws SQLException {
        String createSql = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(100) NOT NULL,
                full_name VARCHAR(100) NOT NULL
            )
            """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createSql);
        }

        String[][] defaultUsers = {
                {"mengly", "mengly123", "Mengly"},
                {"vuthy", "vuthy123", "Vuthy"},
                {"kimsaing", "kimsaing123", "Kim Saing"},
                {"phak", "phak123", "Phak"},
                {"chiva", "chiva123", "Chiva"},
                {"liza", "liza123", "Liza"},
                {"sothearak", "sothearak123", "Sothearak"}
        };
        String insertSql = """
            INSERT INTO users (username, password, full_name)
            SELECT ?, ?, ?
            WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = ?)
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(insertSql)) {
            for (String[] user : defaultUsers) {
                pstmt.setString(1, user[0]);
                pstmt.setString(2, user[1]);
                pstmt.setString(3, user[2]);
                pstmt.setString(4, user[0]);
                pstmt.executeUpdate();
            }
        }
    }

    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, full_name FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name")
                    );
                }
            }
        }
        return null;
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = employeeSelectSql() + " ORDER BY s.last_name, s.first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(mapResultSet(rs));
            }
        }
        return employees;
    }

    public List<Employee> searchEmployees(String query) throws SQLException {
        return searchEmployees(EmployeeSearchField.ALL, query);
    }

    public List<Employee> searchEmployees(EmployeeSearchField field, String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return getAllEmployees();
        }

        String trimmed = query.trim();
        SearchClause clause = buildSearchClause(field, trimmed);
        String sql = employeeSelectSql() + clause.whereSql() + " ORDER BY s.last_name, s.first_name";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            bindSearchParameters(pstmt, clause);
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Employee> employees = new ArrayList<>();
                while (rs.next()) {
                    employees.add(mapResultSet(rs));
                }
                return employees;
            }
        }
    }

    private SearchClause buildSearchClause(EmployeeSearchField field, String query) {
        String pattern = "%" + query + "%";

        return switch (field) {
            case ID -> {
                if (!query.matches("\\d+")) {
                    yield new SearchClause(" WHERE 1 = 0", List.of());
                }
                yield new SearchClause(" WHERE s.staff_id = ?", List.of(Integer.parseInt(query)));
            }
            case NAME -> new SearchClause(
                    " WHERE CONCAT(s.first_name, ' ', s.last_name) LIKE ?"
                            + " OR s.first_name LIKE ? OR s.last_name LIKE ?",
                    List.of(pattern, pattern, pattern));
            case GENDER -> new SearchClause(" WHERE d.gender LIKE ?", List.of(pattern));
            case DEPARTMENT -> new SearchClause(" WHERE s.department LIKE ?", List.of(pattern));
            case POSITION -> new SearchClause(" WHERE d.position LIKE ?", List.of(pattern));
            case EMPLOYEE_TYPE -> new SearchClause(" WHERE d.employee_type LIKE ?", List.of(pattern));
            case EMAIL -> new SearchClause(" WHERE s.email LIKE ?", List.of(pattern));
            case PHONE -> new SearchClause(" WHERE d.phone_number LIKE ?", List.of(pattern));
            case AGE -> {
                if (!query.matches("\\d+")) {
                    yield new SearchClause(" WHERE 1 = 0", List.of());
                }
                yield new SearchClause(" WHERE d.age = ?", List.of(Integer.parseInt(query)));
            }
            case SALARY -> buildSalaryClause(query);
            case ALL -> new SearchClause(
                    " WHERE s.first_name LIKE ? OR s.last_name LIKE ? OR s.email LIKE ? OR s.department LIKE ?"
                            + " OR d.position LIKE ? OR d.phone_number LIKE ? OR d.employee_type LIKE ?"
                            + " OR d.gender LIKE ? OR CAST(d.age AS CHAR) LIKE ?"
                            + " OR CAST(d.basic_salary AS CHAR) LIKE ?"
                            + (query.matches("\\d+") ? " OR s.staff_id = ?" : ""),
                    buildAllFieldParameters(pattern, query));
        };
    }

    private SearchClause buildSalaryClause(String query) {
        if (query.matches("\\d+(\\.\\d+)?")) {
            double value = Double.parseDouble(query);
            return new SearchClause(" WHERE d.basic_salary = ?", List.of(value));
        }
        if (query.matches("\\d+(\\.\\d+)?\\s*-\\s*\\d+(\\.\\d+)?")) {
            String[] parts = query.split("\\s*-\\s*");
            return new SearchClause(
                    " WHERE d.basic_salary BETWEEN ? AND ?",
                    List.of(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])));
        }
        if (query.matches(">=\\s*\\d+(\\.\\d+)?")) {
            return new SearchClause(
                    " WHERE d.basic_salary >= ?",
                    List.of(Double.parseDouble(query.replace(">=", "").trim())));
        }
        if (query.matches("<=\\s*\\d+(\\.\\d+)?")) {
            return new SearchClause(
                    " WHERE d.basic_salary <= ?",
                    List.of(Double.parseDouble(query.replace("<=", "").trim())));
        }
        if (query.matches(">\\s*\\d+(\\.\\d+)?")) {
            return new SearchClause(
                    " WHERE d.basic_salary > ?",
                    List.of(Double.parseDouble(query.replace(">", "").trim())));
        }
        if (query.matches("<\\s*\\d+(\\.\\d+)?")) {
            return new SearchClause(
                    " WHERE d.basic_salary < ?",
                    List.of(Double.parseDouble(query.replace("<", "").trim())));
        }
        return new SearchClause(" WHERE CAST(d.basic_salary AS CHAR) LIKE ?", List.of("%" + query + "%"));
    }

    private List<Object> buildAllFieldParameters(String pattern, String query) {
        List<Object> params = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            params.add(pattern);
        }
        if (query.matches("\\d+")) {
            params.add(Integer.parseInt(query));
        }
        return params;
    }

    private void bindSearchParameters(PreparedStatement pstmt, SearchClause clause) throws SQLException {
        int index = 1;
        for (Object value : clause.parameters()) {
            if (value instanceof Integer intValue) {
                pstmt.setInt(index++, intValue);
            } else if (value instanceof Double doubleValue) {
                pstmt.setDouble(index++, doubleValue);
            } else {
                pstmt.setString(index++, String.valueOf(value));
            }
        }
    }

    private record SearchClause(String whereSql, List<Object> parameters) {
    }

    public Employee getEmployeeById(int id) throws SQLException {
        String sql = employeeSelectSql() + " WHERE s.staff_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public void addEmployee(Employee employee) throws SQLException {
        String staffSql = """
            INSERT INTO `%s` (first_name, last_name, email, department, hire_date)
            VALUES (?, ?, ?, ?, ?)
            """.formatted(tableName);

        try (PreparedStatement pstmt = connection.prepareStatement(staffSql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getDepartment());
            pstmt.setDate(5, Date.valueOf(employee.getHireDate()));
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    employee.setId(keys.getInt(1));
                }
            }
        }

        insertOrUpdateDetails(employee);
    }

    public void updateEmployee(Employee employee) throws SQLException {
        String staffSql = """
            UPDATE `%s` SET first_name = ?, last_name = ?, email = ?, department = ?, hire_date = ?
            WHERE staff_id = ?
            """.formatted(tableName);

        try (PreparedStatement pstmt = connection.prepareStatement(staffSql)) {
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getDepartment());
            pstmt.setDate(5, Date.valueOf(employee.getHireDate()));
            pstmt.setInt(6, employee.getId());
            pstmt.executeUpdate();
        }

        insertOrUpdateDetails(employee);
    }

    private void insertOrUpdateDetails(Employee employee) throws SQLException {
        String detailsSql = """
            INSERT INTO `%s` (
                staff_id, gender, age, phone_number, address, place_of_birth,
                position, employee_type, working_hours, basic_salary, overtime_hours, bonus
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                gender = VALUES(gender),
                age = VALUES(age),
                phone_number = VALUES(phone_number),
                address = VALUES(address),
                place_of_birth = VALUES(place_of_birth),
                position = VALUES(position),
                employee_type = VALUES(employee_type),
                working_hours = VALUES(working_hours),
                basic_salary = VALUES(basic_salary),
                overtime_hours = VALUES(overtime_hours),
                bonus = VALUES(bonus)
            """.formatted(DETAILS_TABLE);

        try (PreparedStatement pstmt = connection.prepareStatement(detailsSql)) {
            bindDetails(pstmt, employee);
            pstmt.executeUpdate();
        }
    }

    private void bindDetails(PreparedStatement pstmt, Employee employee) throws SQLException {
        pstmt.setInt(1, employee.getId());
        pstmt.setString(2, employee.getGender());
        pstmt.setInt(3, employee.getAge());
        pstmt.setString(4, employee.getPhoneNumber());
        pstmt.setString(5, employee.getAddress());
        pstmt.setString(6, employee.getPlaceOfBirth());
        pstmt.setString(7, employee.getPosition());
        pstmt.setString(8, employee.getEmployeeType());
        pstmt.setDouble(9, employee.getWorkingHours());
        pstmt.setDouble(10, employee.getBasicSalary());
        pstmt.setDouble(11, employee.getOvertimeHours());
        pstmt.setDouble(12, employee.getBonus());
    }

    private String employeeSelectSql() {
        return """
            SELECT
                s.staff_id,
                s.first_name,
                s.last_name,
                s.email,
                s.department,
                s.hire_date,
                d.gender,
                d.age,
                d.phone_number,
                d.address,
                d.place_of_birth,
                d.position,
                d.employee_type,
                d.working_hours,
                d.basic_salary,
                d.overtime_hours,
                d.bonus
            FROM `%s` s
            LEFT JOIN `%s` d ON s.staff_id = d.staff_id
            """.formatted(tableName, DETAILS_TABLE);
    }

    public void deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM `" + tableName + "` WHERE staff_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public int getTotalEmployeeCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM `" + tableName + "`";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double getAverageSalary() throws SQLException {
        String sql = "SELECT AVG(d.basic_salary) FROM `" + tableName + "` s "
                + "JOIN `" + DETAILS_TABLE + "` d ON s.staff_id = d.staff_id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    private void ensureAttendanceTable() throws SQLException {
        String createSql = """
            CREATE TABLE IF NOT EXISTS `%s` (
                attendance_id INT AUTO_INCREMENT PRIMARY KEY,
                staff_id INT NOT NULL,
                attendance_date DATE NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'Present',
                check_in TIME,
                check_out TIME,
                notes VARCHAR(255),
                UNIQUE KEY uk_staff_attendance_date (staff_id, attendance_date),
                CONSTRAINT fk_attendance_staff
                    FOREIGN KEY (staff_id) REFERENCES `%s`(staff_id)
                    ON DELETE CASCADE ON UPDATE CASCADE
            )
            """.formatted(ATTENDANCE_TABLE, tableName);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createSql);
        }
    }

    public List<Attendance> getAttendanceForDate(LocalDate date) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = """
            SELECT
                s.staff_id,
                s.first_name,
                s.last_name,
                d.position,
                a.attendance_id,
                a.status,
                a.check_in,
                a.check_out,
                a.notes
            FROM `%s` s
            LEFT JOIN `%s` d ON s.staff_id = d.staff_id
            LEFT JOIN `%s` a ON s.staff_id = a.staff_id AND a.attendance_date = ?
            ORDER BY s.first_name, s.last_name
            """.formatted(tableName, DETAILS_TABLE, ATTENDANCE_TABLE);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Attendance attendance = new Attendance();
                    int attendanceId = rs.getInt("attendance_id");
                    attendance.setId(rs.wasNull() ? 0 : attendanceId);
                    attendance.setStaffId(rs.getInt("staff_id"));
                    attendance.setStaffName(rs.getString("first_name") + " " + rs.getString("last_name"));
                    attendance.setPosition(rs.getString("position"));
                    attendance.setDate(date);

                    String status = rs.getString("status");
                    attendance.setStatus(status != null ? status : "Present");

                    Time checkIn = rs.getTime("check_in");
                    Time checkOut = rs.getTime("check_out");
                    attendance.setCheckIn(checkIn != null ? checkIn.toLocalTime() : defaultCheckIn(status));
                    attendance.setCheckOut(checkOut != null ? checkOut.toLocalTime() : defaultCheckOut(status));
                    attendance.setNotes(rs.getString("notes"));
                    records.add(attendance);
                }
            }
        }
        return records;
    }

    public void saveAttendance(Attendance attendance) throws SQLException {
        String sql = """
            INSERT INTO `%s` (staff_id, attendance_date, status, check_in, check_out, notes)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                status = VALUES(status),
                check_in = VALUES(check_in),
                check_out = VALUES(check_out),
                notes = VALUES(notes)
            """.formatted(ATTENDANCE_TABLE);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, attendance.getStaffId());
            pstmt.setDate(2, Date.valueOf(attendance.getDate()));
            pstmt.setString(3, attendance.getStatus());
            setTimeOrNull(pstmt, 4, attendance.getCheckIn());
            setTimeOrNull(pstmt, 5, attendance.getCheckOut());
            pstmt.setString(6, attendance.getNotes());
            pstmt.executeUpdate();
        }
    }

    public int getPresentCountForDate(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `" + ATTENDANCE_TABLE
                + "` WHERE attendance_date = ? AND status IN ('Present', 'Late', 'Half-day')";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void setTimeOrNull(PreparedStatement pstmt, int index, LocalTime time) throws SQLException {
        if (time != null) {
            pstmt.setTime(index, Time.valueOf(time));
        } else {
            pstmt.setNull(index, Types.TIME);
        }
    }

    private LocalTime defaultCheckIn(String status) {
        if (status == null || "Present".equals(status)) {
            return LocalTime.of(8, 0);
        }
        if ("Late".equals(status)) {
            return LocalTime.of(8, 30);
        }
        if ("Half-day".equals(status)) {
            return LocalTime.of(8, 0);
        }
        return null;
    }

    private LocalTime defaultCheckOut(String status) {
        if (status == null || "Present".equals(status) || "Late".equals(status)) {
            return LocalTime.of(17, 0);
        }
        if ("Half-day".equals(status)) {
            return LocalTime.of(12, 0);
        }
        return null;
    }

    public List<Attendance> getAttendanceRecords(String staffName, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Attendance> records = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT
                a.attendance_date as date,
                s.staff_id,
                CONCAT(s.first_name, ' ', s.last_name) as staff_name,
                d.position,
                a.status,
                a.check_in,
                a.check_out,
                a.notes
            FROM `%s` a
            JOIN `%s` s ON a.staff_id = s.staff_id
            LEFT JOIN `%s` d ON s.staff_id = d.staff_id
            WHERE a.attendance_date BETWEEN ? AND ?
            """.formatted(ATTENDANCE_TABLE, tableName, DETAILS_TABLE));

        if (staffName != null && !staffName.equals("All Staff")) {
            sql.append(" AND CONCAT(s.first_name, ' ', s.last_name) = ?");
        }

        sql.append(" ORDER BY a.attendance_date DESC, s.last_name, s.first_name");

        try (PreparedStatement pstmt = connection.prepareStatement(sql.toString())) {
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            if (staffName != null && !staffName.equals("All Staff")) {
                pstmt.setString(3, staffName);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Attendance attendance = new Attendance();
                    attendance.setDate(rs.getDate("date").toLocalDate());
                    attendance.setStaffId(rs.getInt("staff_id"));
                    attendance.setStaffName(rs.getString("staff_name"));
                    attendance.setPosition(rs.getString("position"));
                    attendance.setStatus(rs.getString("status") != null ? rs.getString("status") : "Present");
                    attendance.setCheckIn(rs.getTime("check_in") != null ? rs.getTime("check_in").toLocalTime() : null);
                    attendance.setCheckOut(rs.getTime("check_out") != null ? rs.getTime("check_out").toLocalTime() : null);
                    attendance.setNotes(rs.getString("notes"));
                    records.add(attendance);
                }
            }
        }
        return records;
    }

    public List<String> getAllStaffNames() throws SQLException {
        List<String> staffNames = new ArrayList<>();
        String sql = "SELECT CONCAT(first_name, ' ', last_name) as staff_name FROM `" + tableName
                + "` ORDER BY last_name, first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                staffNames.add(rs.getString("staff_name"));
            }
        }
        return staffNames;
    }

    public Map<String, Integer> getDepartmentCounts() throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        String sql = "SELECT department, COUNT(*) as count FROM `" + tableName + "` GROUP BY department";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String dept = rs.getString("department");
                if (dept != null) {
                    counts.put(dept, rs.getInt("count"));
                }
            }
        }
        return counts;
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    private Employee mapResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt("staff_id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setGender(rs.getString("gender"));
        employee.setAge(rs.getInt("age"));
        employee.setPhoneNumber(rs.getString("phone_number"));
        employee.setEmail(rs.getString("email"));
        employee.setAddress(rs.getString("address"));
        employee.setPlaceOfBirth(rs.getString("place_of_birth"));
        employee.setPosition(rs.getString("position"));
        employee.setEmployeeType(rs.getString("employee_type"));
        employee.setWorkingHours(rs.getDouble("working_hours"));
        employee.setBasicSalary(rs.getDouble("basic_salary"));
        employee.setOvertimeHours(rs.getDouble("overtime_hours"));
        employee.setBonus(rs.getDouble("bonus"));
        employee.setDepartment(rs.getString("department"));

        Date hireDate = rs.getDate("hire_date");
        employee.setHireDate(hireDate != null ? hireDate.toLocalDate() : LocalDate.now());
        return employee;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}