package com.showroom.dao;

import com.showroom.model.Customer;
import com.showroom.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class CustomerDAO {

    public int addCustomerAndGetId(Customer customer) {
        int customerId = -1;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO customers (name, mobile_number, email, aadhar_number, address) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, customer.getName());
            pst.setString(2, customer.getMobileNumber());
            pst.setString(3, customer.getEmail());
            pst.setString(4, customer.getAadharNumber());
            pst.setString(5, customer.getAddress());
            pst.executeUpdate();
            
            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                customerId = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customerId;
    }

    public Customer getCustomerById(int id) {
        Customer customer = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM customers WHERE id = ?")) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                customer = new Customer(
                    rs.getInt("id"), rs.getString("name"), rs.getString("mobile_number"),
                    rs.getString("email"), rs.getString("aadhar_number"), rs.getString("address")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
    }
}
