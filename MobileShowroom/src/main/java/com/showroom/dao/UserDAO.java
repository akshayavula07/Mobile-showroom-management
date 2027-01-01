package com.showroom.dao;
import com.showroom.model.User;
import com.showroom.security.Passwords;
import com.showroom.util.DBConnection;
import java.sql.*;

public class UserDAO {
    public boolean validate(User user) {
        if (user.getUsername() == null || user.getUsername().length() > 50) return false;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT password FROM users WHERE username = ?")) {
            p.setString(1, user.getUsername());
            try (ResultSet r = p.executeQuery()) { return r.next() && Passwords.verify(user.getPassword(), r.getString(1)); }
        } catch (SQLException e) { return false; }
    }
}
