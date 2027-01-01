package com.showroom.dao;

import com.showroom.model.Bill;
import com.showroom.model.Customer;
import com.showroom.model.Mobile;
import com.showroom.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    public Bill getBillById(int id) {
        Bill bill = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM bills WHERE id = ?")) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                bill = new Bill(
                    rs.getInt("id"), rs.getInt("customer_id"), rs.getInt("mobile_id"),
                    rs.getInt("quantity"), rs.getDouble("total_amount"), rs.getDouble("gst_percentage"), rs.getTimestamp("bill_date")
                );
                bill.setUnitPrice(rs.getDouble("unit_price"));
                bill.setStatus(rs.getString("status"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bill;
    }

    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "SELECT b.*, c.name, c.mobile_number, m.brand, m.model, m.price " +
                "FROM bills b " +
                "JOIN customers c ON b.customer_id = c.id " +
                "JOIN mobiles m ON b.mobile_id = m.id " +
                "ORDER BY b.bill_date DESC");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Bill bill = new Bill(
                    rs.getInt("id"), rs.getInt("customer_id"), rs.getInt("mobile_id"),
                    rs.getInt("quantity"), rs.getDouble("total_amount"), rs.getDouble("gst_percentage"), rs.getTimestamp("bill_date")
                );
                
                bill.setUnitPrice(rs.getDouble("unit_price"));
                bill.setStatus(rs.getString("status"));
                Customer c = new Customer();
                c.setName(rs.getString("name"));
                c.setMobileNumber(rs.getString("mobile_number"));
                bill.setCustomer(c);
                
                Mobile m = new Mobile();
                m.setBrand(rs.getString("brand"));
                m.setModel(rs.getString("model"));
                m.setPrice(bill.getUnitPrice());
                bill.setMobile(m);
                
                bills.add(bill);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bills;
    }

}
