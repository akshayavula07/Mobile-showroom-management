package com.showroom.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Modify credentials depending on XAMPP MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/mobile_showroom?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        Connection conn = null;

        // Fetch Environment Variables for Cloud Deployment (Render/Railway)
        String cloudUrl = System.getenv("MYSQL_URL");
        String cloudUser = System.getenv("MYSQL_USER");
        String cloudPass = System.getenv("MYSQL_PASSWORD");

        // Fallback to local XAMPP config if cloud vars are missing
        String finalUrl = (cloudUrl != null && !cloudUrl.trim().isEmpty()) ? cloudUrl : "jdbc:mysql://localhost:3306/mobile_showroom?useSSL=false&serverTimezone=UTC";
        String finalUser = (cloudUser != null && !cloudUser.trim().isEmpty()) ? cloudUser : "root";
        String finalPass = (cloudPass != null) ? cloudPass : "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(finalUrl, finalUser, finalPass);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database Connection Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return conn;
    }
}
