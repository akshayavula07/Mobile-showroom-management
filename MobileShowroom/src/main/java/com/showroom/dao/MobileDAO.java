package com.showroom.dao;

import com.showroom.model.Mobile;
import com.showroom.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MobileDAO {

    public List<Mobile> getAllMobiles() {
        List<Mobile> mobiles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM mobiles");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                mobiles.add(new Mobile(
                    rs.getInt("id"), rs.getString("brand"), rs.getString("model"),
                    rs.getDouble("price"), rs.getInt("quantity"), rs.getString("image_url")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mobiles;
    }

    public List<String> getAllBrands() {
        List<String> brands = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT DISTINCT brand FROM mobiles");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                brands.add(rs.getString("brand"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return brands;
    }

    public List<Mobile> getMobilesByBrand(String brand) {
        List<Mobile> mobiles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM mobiles WHERE brand = ?")) {
            pst.setString(1, brand);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                mobiles.add(new Mobile(
                    rs.getInt("id"), rs.getString("brand"), rs.getString("model"),
                    rs.getDouble("price"), rs.getInt("quantity"), rs.getString("image_url")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mobiles;
    }

    public Mobile getMobileById(int id) {
        Mobile mobile = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM mobiles WHERE id = ?")) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                mobile = new Mobile(
                    rs.getInt("id"), rs.getString("brand"), rs.getString("model"),
                    rs.getDouble("price"), rs.getInt("quantity"), rs.getString("image_url")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mobile;
    }

    public boolean addMobile(Mobile mobile) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("INSERT INTO mobiles (brand, model, price, quantity, image_url) VALUES (?, ?, ?, ?, ?)")) {
            pst.setString(1, mobile.getBrand());
            pst.setString(2, mobile.getModel());
            pst.setDouble(3, mobile.getPrice());
            pst.setInt(4, mobile.getQuantity());
            pst.setString(5, mobile.getImageUrl());
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public boolean updateMobile(Mobile mobile) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("UPDATE mobiles SET brand=?, model=?, price=?, quantity=?, image_url=? WHERE id=?")) {
            pst.setString(1, mobile.getBrand());
            pst.setString(2, mobile.getModel());
            pst.setDouble(3, mobile.getPrice());
            pst.setInt(4, mobile.getQuantity());
            pst.setString(5, mobile.getImageUrl());
            pst.setInt(6, mobile.getId());
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public boolean updateStock(int id, int quantityToSubtract) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("UPDATE mobiles SET quantity = quantity - ? WHERE id = ? AND quantity >= ?")) {
            pst.setInt(1, quantityToSubtract);
            pst.setInt(2, id);
            pst.setInt(3, quantityToSubtract);
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public boolean deleteMobile(int id) {
        boolean status = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM mobiles WHERE id=? AND NOT EXISTS (SELECT 1 FROM bills WHERE mobile_id=mobiles.id)")) {
            pst.setInt(1, id);
            status = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }
}
