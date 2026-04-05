package com.showroom.dao;

import com.showroom.model.Bill;
import com.showroom.model.Customer;
import com.showroom.model.Mobile;
import com.showroom.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    public int addBillAndGetId(Bill bill) {
        int billId = -1;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO bills (customer_id, mobile_id, quantity, total_amount, gst_percentage) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, bill.getCustomerId());
            pst.setInt(2, bill.getMobileId());
            pst.setInt(3, bill.getQuantity());
            pst.setDouble(4, bill.getTotalAmount());
            pst.setDouble(5, bill.getGstPercentage());
            pst.executeUpdate();

            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                billId = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return billId;
    }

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
                
                Customer c = new Customer();
                c.setName(rs.getString("name"));
                c.setMobileNumber(rs.getString("mobile_number"));
                bill.setCustomer(c);
                
                Mobile m = new Mobile();
                m.setBrand(rs.getString("brand"));
                m.setModel(rs.getString("model"));
                m.setPrice(rs.getDouble("price"));
                bill.setMobile(m);
                
                bills.add(bill);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bills;
    }

    public boolean deleteBill(int id) {
        boolean rowDeleted = false;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM bills WHERE id = ?")) {
            pst.setInt(1, id);
            rowDeleted = pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rowDeleted;
    }

    public boolean updateBillAndCustomer(int billId, String newCustomerName, int quantity, double totalAmount) {
        boolean rowUpdated = false;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // 1. Get customer ID
            int customerId = -1;
            try (PreparedStatement getCst = conn.prepareStatement("SELECT customer_id FROM bills WHERE id = ?")) {
                getCst.setInt(1, billId);
                ResultSet rs = getCst.executeQuery();
                if (rs.next()) {
                    customerId = rs.getInt("customer_id");
                }
            }
            
            // 2. Update Bill
            try (PreparedStatement pstBill = conn.prepareStatement("UPDATE bills SET quantity = ?, total_amount = ? WHERE id = ?")) {
                pstBill.setInt(1, quantity);
                pstBill.setDouble(2, totalAmount);
                pstBill.setInt(3, billId);
                pstBill.executeUpdate();
            }
            
            // 3. Update Customer Name
            if (customerId != -1) {
                try (PreparedStatement pstCust = conn.prepareStatement("UPDATE customers SET name = ? WHERE id = ?")) {
                    pstCust.setString(1, newCustomerName);
                    pstCust.setInt(2, customerId);
                    rowUpdated = pstCust.executeUpdate() > 0;
                }
            }
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rowUpdated;
    }
}
