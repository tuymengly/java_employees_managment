package com.employeemgmt.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private final String host;
    private final int port;
    private final String databaseName;
    private final String tableName;
    private final String user;
    private final String password;

    public DatabaseConfig(String host, int port, String databaseName, String tableName,
                          String user, String password) {
        this.host = host;
        this.port = port;
        this.databaseName = databaseName;
        this.tableName = tableName;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig load() {
        Properties props = new Properties();

        try (InputStream in = openConfigStream()) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read config/database.properties, using defaults.");
        }

        String host = props.getProperty("db.host", "localhost");
        int port = Integer.parseInt(props.getProperty("db.port", "3306"));
        String databaseName = props.getProperty("db.name", "employees_java_swing");
        String tableName = props.getProperty("db.table", "staff");
        String user = props.getProperty("db.user", "root");
        String password = props.getProperty("db.password", "");

        return new DatabaseConfig(host, port, databaseName, tableName, user, password);
    }

    private static InputStream openConfigStream() throws IOException {
        if (new java.io.File("config/database.properties").exists()) {
            return new FileInputStream("config/database.properties");
        }
        InputStream classpath = DatabaseConfig.class.getResourceAsStream("/database.properties");
        if (classpath != null) {
            return classpath;
        }
        return null;
    }

    public String getServerUrl() {
        return String.format(
                "jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port
        );
    }

    public String getDatabaseUrl() {
        return String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port, databaseName
        );
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public String getTableName() {
        return tableName;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}