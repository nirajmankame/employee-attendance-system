package com.attendance.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to MySQL using environment variables or config/db.properties.
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/employee_attendance?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String CONFIG_PATH = "config/db.properties";

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();

        String url = getSetting("DB_URL", props.getProperty("db.url", DEFAULT_URL));
        String user = getSetting("DB_USER", props.getProperty("db.user", DEFAULT_USER));
        String password = getSetting("DB_PASSWORD", props.getProperty("db.password", ""));

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC driver not found. Place mysql-connector-j-*.jar inside the lib/ directory.", e
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
        } catch (IOException ignored) {
            // Falls back to environment variables / defaults if config/db.properties is not present
        }
        return props;
    }

    private static String getSetting(String envKey, String fallback) {
        String value = System.getenv(envKey);
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
