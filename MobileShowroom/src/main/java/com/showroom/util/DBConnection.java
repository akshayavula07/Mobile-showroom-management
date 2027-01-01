package com.showroom.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Production requires explicit MySQL settings; demo mode uses a local H2 file. */
public final class DBConnection {
    private DBConnection() {}
    public static boolean isDemo() {
        return "true".equalsIgnoreCase(System.getProperty("showroom.demo", System.getenv("SHOWROOM_DEMO")));
    }
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("MYSQL_URL");
        try {
            if (isDemo()) {
                Class.forName("org.h2.Driver");
                String demoUrl = System.getProperty("showroom.demo.url",
                    "jdbc:h2:./showroom-demo;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
                return DriverManager.getConnection(demoUrl, "sa", "");
            }
            if (url == null || !url.startsWith("jdbc:mysql:") || System.getenv("MYSQL_USER") == null)
                throw new SQLException("Configure MYSQL_URL and MYSQL_USER, or explicitly enable local demo mode.");
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver unavailable.", e);
        }
    }
}
