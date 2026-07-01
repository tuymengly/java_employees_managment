package com.employeemgmt.database;

import com.employeemgmt.model.Employee;
import com.employeemgmt.model.User;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseManager {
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
            connection = DriverManager.getConnection(
                    config.getDatabaseUrl(), config.getUser(), config.getPassword());
            verifyTableExists();
            ensureUsersTable();
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to connect to MySQL. Make sure XAMPP MySQL is running and check config/database.properties.\n"
                            + "Database: " + config.getDatabaseName() + ", Table: " + tableName + "\n"
                            + "Details: " + e.getMessage(), e);
        }
    }

    private void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add lib/mysql-connector-j.jar to classpath.", e);
        }
    }

    private void verifyTableExists() throws SQLException {
        String sql = "SELECT 1 FROM `" + tableName + "` LIMIT 1";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeQuery(sql);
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

        String countSql = "SELECT COUNT(*) FROM users";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO users (username, password, full_name) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertSql)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, "admin123");
                    pstmt.setString(3, "Administrator");
                    pstmt.executeUpdate();
                }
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
        String sql = "SELECT * FROM `" + tableName + "` ORDER BY last_name, first_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(mapResultSet(rs));
            }
        }
        return employees;
    }

    public List<Employee> searchEmployees(String query) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = """
            SELECT * FROM `%s`
            WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR department LIKE ?
            ORDER BY last_name, first_name
            """.formatted(tableName);

        String pattern = "%" + query + "%";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                pstmt.setString(i, pattern);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapResultSet(rs));
                }
            }
        }
        return employees;
    }

    public Employee getEmployeeById(int id) throws SQLException {
        String sql = "SELECT * FROM `" + tableName + "` WHERE staff_id = ?";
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
        String sql = """
            INSERT INTO `%s` (first_name, last_name, email, department, salary, hire_date)
            VALUES (?, ?, ?, ?, ?, ?)
            """.formatted(tableName);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getDepartment());
            pstmt.setDouble(5, employee.getSalary());
            pstmt.setDate(6, Date.valueOf(employee.getHireDate()));
            pstmt.executeUpdate();
        }
    }

    public void updateEmployee(Employee employee) throws SQLException {
        String sql = """
            UPDATE `%s` SET first_name = ?, last_name = ?, email = ?, department = ?, salary = ?, hire_date = ?
            WHERE staff_id = ?
            """.formatted(tableName);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getDepartment());
            pstmt.setDouble(5, employee.getSalary());
            pstmt.setDate(6, Date.valueOf(employee.getHireDate()));
            pstmt.setInt(7, employee.getId());
            pstmt.executeUpdate();
        }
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
        String sql = "SELECT AVG(salary) FROM `" + tableName + "`";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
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
        Date hireDate = rs.getDate("hire_date");
        return new Employee(
                rs.getInt("staff_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getDouble("salary"),
                hireDate != null ? hireDate.toLocalDate() : LocalDate.now()
        );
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