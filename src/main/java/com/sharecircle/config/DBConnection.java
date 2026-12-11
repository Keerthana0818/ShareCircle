package com.sharecircle.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC connection factory reading configuration from db.properties
 * with optional environment variable overrides.
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static String driverClass;
    private static String jdbcUrl;
    private static String dbUser;
    private static String dbPassword;

    static {
        loadConfig();
    }

    private DBConnection() {}

    private static void loadConfig() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load " + PROPERTIES_FILE + ": " + e.getMessage());
        }

        driverClass = getEnvOrProp("SHARECIRCLE_DB_DRIVER", props, "db.driver", "com.mysql.cj.jdbc.Driver");
        jdbcUrl = getEnvOrProp("SHARECIRCLE_DB_URL", props, "db.url",
                "jdbc:mysql://localhost:3306/sharecircle?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8");
        dbUser = getEnvOrProp("SHARECIRCLE_DB_USER", props, "db.user", "root");
        dbPassword = getEnvOrProp("SHARECIRCLE_DB_PASSWORD", props, "db.password", "");

        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private static String getEnvOrProp(String envKey, Properties props, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isEmpty()) {
            return envVal;
        }
        String sysVal = System.getProperty(envKey);
        if (sysVal != null && !sysVal.isEmpty()) {
            return sysVal;
        }
        String propVal = props.getProperty(propKey);
        return propVal != null ? propVal.trim() : fallback;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
