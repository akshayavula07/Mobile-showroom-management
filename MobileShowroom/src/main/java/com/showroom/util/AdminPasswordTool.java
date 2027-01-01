package com.showroom.util;

import com.showroom.security.Passwords;
import java.sql.Connection;
import java.sql.PreparedStatement;

/** Explicit one-account reset for an operator migrating a legacy database. */
public final class AdminPasswordTool {
    private AdminPasswordTool() {}
    public static void main(String[] args) throws Exception {
        if (DBConnection.isDemo() || args.length != 1)
            throw new IllegalArgumentException("Specify one existing username and an explicit MySQL connection.");
        String username = Inputs.text(args[0], 50, "username");
        String hash = Passwords.hash(System.getenv("SHOWROOM_ADMIN_PASSWORD"));
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE users SET password=? WHERE username=?")) {
            p.setString(1, hash);
            p.setString(2, username);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("Existing username not found.");
        }
        System.out.println("Password reset completed for the specified account.");
    }
}
