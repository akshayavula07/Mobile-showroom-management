package com.showroom.model;

import java.sql.Timestamp;

public class Bill {
    private int id;
    private int customerId;
    private int mobileId;
    private int quantity;
    private double totalAmount;
    private double gstPercentage;
    private Timestamp billDate;
    
    // For joining views
    private Customer customer;
    private Mobile mobile;

    public Bill() {}

    public Bill(int id, int customerId, int mobileId, int quantity, double totalAmount, double gstPercentage, Timestamp billDate) {
        this.id = id;
        this.customerId = customerId;
        this.mobileId = mobileId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.gstPercentage = gstPercentage;
        this.billDate = billDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getMobileId() { return mobileId; }
    public void setMobileId(int mobileId) { this.mobileId = mobileId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getGstPercentage() { return gstPercentage; }
    public void setGstPercentage(double gstPercentage) { this.gstPercentage = gstPercentage; }
    public Timestamp getBillDate() { return billDate; }
    public void setBillDate(Timestamp billDate) { this.billDate = billDate; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Mobile getMobile() { return mobile; }
    public void setMobile(Mobile mobile) { this.mobile = mobile; }
}
