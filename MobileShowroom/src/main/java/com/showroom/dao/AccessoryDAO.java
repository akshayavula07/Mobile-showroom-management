package com.showroom.dao;

import com.showroom.model.Accessory;
import com.showroom.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccessoryDAO {

    public List<Accessory> getAllAccessories() {
        List<Accessory> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM accessories");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                list.add(extractFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addAccessory(Accessory accessory) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO accessories (name, brand, type, watts, compatible_model, price, stock) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            pst.setString(1, accessory.getName());
            pst.setString(2, accessory.getBrand());
            pst.setString(3, accessory.getType());
            if (accessory.getWatts() != null) {
                pst.setInt(4, accessory.getWatts());
            } else {
                pst.setNull(4, Types.INTEGER);
            }
            pst.setString(5, accessory.getModel());
            pst.setDouble(6, accessory.getPrice());
            pst.setInt(7, accessory.getStock());
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public boolean updateStock(int id, int quantityToSubtract) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "UPDATE accessories SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
            pst.setInt(1, quantityToSubtract);
            pst.setInt(2, id);
            pst.setInt(3, quantityToSubtract);
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public boolean linkAccessoryToBill(int billId, int accessoryId, double price) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO bill_accessories (bill_id, accessory_id, price) VALUES (?, ?, ?)")) {
            pst.setInt(1, billId);
            pst.setInt(2, accessoryId);
            pst.setDouble(3, price);
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public List<Accessory> getAccessoriesByBillId(int billId) {
        List<Accessory> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "SELECT a.*, ba.price AS billed_price FROM accessories a " +
                "JOIN bill_accessories ba ON a.id = ba.accessory_id " +
                "WHERE ba.bill_id = ?")) {
            pst.setInt(1, billId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Accessory acc = extractFromResultSet(rs);
                acc.setPrice(rs.getDouble("billed_price"));
                list.add(acc);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Accessory getAccessoryById(int id) {
        Accessory accessory = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM accessories WHERE id = ?")) {
             pst.setInt(1, id);
             ResultSet rs = pst.executeQuery();
             if (rs.next()) {
                 accessory = extractFromResultSet(rs);
             }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return accessory;
    }

    public List<Accessory> getAccessoriesByModel(String model) {
        List<Accessory> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM accessories WHERE compatible_model = ? AND stock > 0")) {
            pst.setString(1, model);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                list.add(extractFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean setStock(int id, int stock) {
        if (stock < 0) return false;
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE accessories SET stock=? WHERE id=?")) {
            p.setInt(1,stock);p.setInt(2,id);return p.executeUpdate()==1;
        } catch (SQLException e) { return false; }
    }
    private Accessory extractFromResultSet(ResultSet rs) throws SQLException {
        Integer watts = rs.getInt("watts");
        if (rs.wasNull()) {
            watts = null;
        }
        return new Accessory(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("brand"),
            rs.getString("type"),
            watts,
            rs.getString("compatible_model"),
            rs.getDouble("price"),
            rs.getInt("stock")
        );
    }
}
