package com.foodshare.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/foodshare?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "password";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = firstNonBlank(System.getenv("DB_URL"), System.getProperty("db.url"), DEFAULT_URL);
        String user = firstNonBlank(System.getenv("DB_USER"), System.getProperty("db.user"), DEFAULT_USER);
        String password = firstNonBlank(System.getenv("DB_PASSWORD"), System.getProperty("db.password"), DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }
}

