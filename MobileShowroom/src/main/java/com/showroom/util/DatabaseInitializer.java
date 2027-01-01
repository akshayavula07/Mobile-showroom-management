package com.showroom.util;

import com.showroom.security.Passwords;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;

@WebListener
public class DatabaseInitializer implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        try (Connection c = DBConnection.getConnection()) {
            if (DBConnection.isDemo()) {
                executeResource(c, "/schema.sql");
                if (count(c, "mobiles") == 0 && count(c, "accessories") == 0) executeResource(c, "/demo-data.sql");
            }
            // Production schema must be installed/migrated by the operator; never rewrite it on startup.
            if (count(c, "users") == 0) {
                String password = System.getenv("SHOWROOM_ADMIN_PASSWORD");
                if (password == null && DBConnection.isDemo()) password = "DemoOnly-2027!";
                if (password == null) throw new IllegalStateException("Set SHOWROOM_ADMIN_PASSWORD for initial admin.");
                try (PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password) VALUES (?,?)")) {
                    p.setString(1, "admin"); p.setString(2, Passwords.hash(password)); p.executeUpdate();
                }
            }
        } catch (Exception e) { throw new IllegalStateException("Showroom database initialization failed; check schema and configuration.", e); }
    }
    @Override public void contextDestroyed(ServletContextEvent event) {}
    public static void executeResource(Connection c, String name) throws Exception {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(name)) {
            if (in == null) throw new IOException("Missing " + name);
            ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) != -1;) out.write(buffer, 0, n);
            try (Statement s = c.createStatement()) {
                for (String statement : new String(out.toByteArray(), StandardCharsets.UTF_8).split(";"))
                    if (!statement.trim().isEmpty()) s.execute(statement);
            }
        }
    }
    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            r.next(); return r.getInt(1);
        }
    }
}
